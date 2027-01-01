package com.codepotro.borno.feature.ime.ui.buddy

/**
 * Typing Buddy: a small cat that lives on the keyboard and reacts to how
 * fast the user types.
 *
 * This file is pure Kotlin (no Android / Compose types) so the mood logic
 * can be unit tested on the JVM. The drawing lives in TypingBuddyView.kt.
 *
 * Mood ladder, driven by taps inside a sliding window plus idle time:
 *  - HELPING:  normal typing, the cat taps along and points at the key.
 *  - ANNOYED:  fast typing, the cat gets mad ("SLOW DOWN!!").
 *  - CRYING:   very fast typing, the cat cannot keep up ("my tiny arms...").
 *  - IDLE:     no typing for a few seconds, the cat just watches.
 *  - SLEEPING: no typing for a long while, the cat falls asleep ("Zzz").
 */
enum class BuddyMood {
    SLEEPING,
    IDLE,
    HELPING,
    ANNOYED,
    CRYING
}

object TypingBuddySpeech {
    fun lineFor(mood: BuddyMood): String? = when (mood) {
        BuddyMood.SLEEPING -> "Zzz"
        BuddyMood.IDLE -> null
        BuddyMood.HELPING -> null
        BuddyMood.ANNOYED -> "SLOW DOWN!!"
        BuddyMood.CRYING -> "my tiny arms..."
    }

    /** Occasional happy chatter while helping, so the cat feels alive. */
    fun helpingLine(tapCount: Int): String? = when {
        tapCount <= 0 -> null
        tapCount % 25 == 0 -> "mew!"
        tapCount % 25 == 12 -> "purr..."
        else -> null
    }
}

/**
 * One-shot cute reactions to specific keys, on top of the mood ladder.
 * Keyed by the tapped key so the cat answers what the user just did.
 */
enum class BuddyReaction {
    NONE,

    /** Space bar: a happy little jump with a heart. */
    HEART,

    /** Delete: dizzy X eyes, the cat feels every erase. */
    DIZZY,

    /** Enter / action: celebration hearts. */
    CELEBRATE,

    /** First tap after sleeping: startled awake. */
    STARTLED
}

object TypingBuddyReactions {
    /**
     * [keyTypeName] is the KeyType name (CHARACTER, SPACE, DELETE, ACTION,
     * ...) passed as a string so this file stays free of Android types.
     */
    fun reactionFor(keyTypeName: String, wasSleeping: Boolean): BuddyReaction = when {
        wasSleeping -> BuddyReaction.STARTLED
        keyTypeName == "SPACE" -> BuddyReaction.HEART
        keyTypeName == "DELETE" -> BuddyReaction.DIZZY
        keyTypeName == "ACTION" -> BuddyReaction.CELEBRATE
        else -> BuddyReaction.NONE
    }

    fun lineFor(reaction: BuddyReaction): String? = when (reaction) {
        BuddyReaction.STARTLED -> "!"
        BuddyReaction.DIZZY -> "ow!"
        BuddyReaction.HEART -> null
        BuddyReaction.CELEBRATE -> "yay!"
        BuddyReaction.NONE -> null
    }
}

/**
 * Tracks key tap timestamps and derives the buddy's mood.
 *
 * Thresholds are taps per [WINDOW_MS]. At a 3 second window:
 *  - 11+ taps (~3.7 taps/sec) reads as fast typing.
 *  - 18+ taps (6 taps/sec) reads as too fast for tiny arms.
 * Ordinary phone typing sits well below the annoyed line, so the cat
 * mostly helps, and only complains during a real burst.
 */
class TypingBuddyTracker(
    private val windowMs: Long = WINDOW_MS,
    private val annoyedTapsInWindow: Int = ANNOYED_TAPS,
    private val cryingTapsInWindow: Int = CRYING_TAPS,
    private val idleAfterMs: Long = IDLE_AFTER_MS,
    private val sleepAfterMs: Long = SLEEP_AFTER_MS
) {
    private val tapTimesMs = ArrayDeque<Long>()
    private var lastTapMs: Long? = null

    /** Records one key tap at [nowMs] and returns the mood right after it. */
    fun onKeyTap(nowMs: Long): BuddyMood {
        tapTimesMs.addLast(nowMs)
        lastTapMs = nowMs
        prune(nowMs)
        return moodAt(nowMs)
    }

    /** Mood at [nowMs] without recording a tap (for idle / sleep timers). */
    fun moodAt(nowMs: Long): BuddyMood {
        val last = lastTapMs ?: return BuddyMood.IDLE
        val idleForMs = nowMs - last
        if (idleForMs >= sleepAfterMs) return BuddyMood.SLEEPING
        if (idleForMs >= idleAfterMs) return BuddyMood.IDLE
        prune(nowMs)
        return when {
            tapTimesMs.size >= cryingTapsInWindow -> BuddyMood.CRYING
            tapTimesMs.size >= annoyedTapsInWindow -> BuddyMood.ANNOYED
            else -> BuddyMood.HELPING
        }
    }

    /** Taps still inside the sliding window at [nowMs]. Exposed for tests. */
    fun tapsInWindow(nowMs: Long): Int {
        prune(nowMs)
        return tapTimesMs.size
    }

    fun reset() {
        tapTimesMs.clear()
        lastTapMs = null
    }

    private fun prune(nowMs: Long) {
        val cutoff = nowMs - windowMs
        while (tapTimesMs.isNotEmpty() && tapTimesMs.first() < cutoff) {
            tapTimesMs.removeFirst()
        }
    }

    companion object {
        const val WINDOW_MS = 3_000L
        const val ANNOYED_TAPS = 11
        const val CRYING_TAPS = 18
        const val IDLE_AFTER_MS = 3_500L
        const val SLEEP_AFTER_MS = 9_000L
    }
}
