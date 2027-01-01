package com.codepotro.borno.feature.ime.ui.buddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TypingBuddyTrackerTest {

    @Test
    fun noTypingYetIsIdle() {
        val tracker = TypingBuddyTracker()
        assertEquals(BuddyMood.IDLE, tracker.moodAt(1_000L))
    }

    @Test
    fun normalTypingIsHelping() {
        val tracker = TypingBuddyTracker()
        var mood = BuddyMood.IDLE
        // One tap every 400 ms: relaxed typing.
        for (i in 0 until 6) {
            mood = tracker.onKeyTap(i * 400L)
        }
        assertEquals(BuddyMood.HELPING, mood)
    }

    @Test
    fun fastBurstIsAnnoyed() {
        val tracker = TypingBuddyTracker()
        var mood = BuddyMood.IDLE
        // 11 taps inside the 3 second window.
        for (i in 0 until 11) {
            mood = tracker.onKeyTap(i * 200L)
        }
        assertEquals(BuddyMood.ANNOYED, mood)
        assertEquals("SLOW DOWN!!", TypingBuddySpeech.lineFor(mood))
    }

    @Test
    fun veryFastBurstIsCrying() {
        val tracker = TypingBuddyTracker()
        var mood = BuddyMood.IDLE
        // 18 taps inside the 3 second window.
        for (i in 0 until 18) {
            mood = tracker.onKeyTap(i * 120L)
        }
        assertEquals(BuddyMood.CRYING, mood)
        assertEquals("my tiny arms...", TypingBuddySpeech.lineFor(mood))
    }

    @Test
    fun moodCoolsDownAsWindowSlides() {
        val tracker = TypingBuddyTracker()
        for (i in 0 until 18) {
            tracker.onKeyTap(i * 120L)
        }
        // Last tap at 2040 ms. At 5100 ms the burst has left the window
        // but the idle threshold (3.5 s after the last tap) is not hit yet.
        assertEquals(BuddyMood.HELPING, tracker.moodAt(5_100L))
    }

    @Test
    fun idleThenSleeping() {
        val tracker = TypingBuddyTracker()
        tracker.onKeyTap(0L)
        assertEquals(BuddyMood.HELPING, tracker.moodAt(1_000L))
        assertEquals(BuddyMood.IDLE, tracker.moodAt(4_000L))
        assertEquals(BuddyMood.SLEEPING, tracker.moodAt(10_000L))
        assertEquals("Zzz", TypingBuddySpeech.lineFor(BuddyMood.SLEEPING))
        assertNull(TypingBuddySpeech.lineFor(BuddyMood.HELPING))
    }

    @Test
    fun cuteReactionsPerKey() {
        assertEquals(BuddyReaction.HEART, TypingBuddyReactions.reactionFor("SPACE", wasSleeping = false))
        assertEquals(BuddyReaction.DIZZY, TypingBuddyReactions.reactionFor("DELETE", wasSleeping = false))
        assertEquals(BuddyReaction.CELEBRATE, TypingBuddyReactions.reactionFor("ACTION", wasSleeping = false))
        assertEquals(BuddyReaction.NONE, TypingBuddyReactions.reactionFor("CHARACTER", wasSleeping = false))
        // Waking up startled wins over the key reaction.
        assertEquals(BuddyReaction.STARTLED, TypingBuddyReactions.reactionFor("SPACE", wasSleeping = true))
        assertEquals("ow!", TypingBuddyReactions.lineFor(BuddyReaction.DIZZY))
        assertEquals("yay!", TypingBuddyReactions.lineFor(BuddyReaction.CELEBRATE))
    }

    @Test
    fun helpingChatterIsOccasional() {
        assertNull(TypingBuddySpeech.helpingLine(1))
        assertEquals("mew!", TypingBuddySpeech.helpingLine(25))
        assertEquals("purr...", TypingBuddySpeech.helpingLine(37))
    }

    @Test
    fun tapWakesSleepingCat() {
        val tracker = TypingBuddyTracker()
        tracker.onKeyTap(0L)
        assertEquals(BuddyMood.SLEEPING, tracker.moodAt(20_000L))
        assertEquals(BuddyMood.HELPING, tracker.onKeyTap(20_100L))
    }
}
