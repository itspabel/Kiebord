package com.codepotro.borno.feature.ime.ui.buddy

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * The Typing Buddy cat, drawn with Compose Canvas (original artwork, no
 * image assets), rebuilt from frame-by-frame study of the reference
 * video and side-by-side zoom comparison:
 *
 * - Sits in the toolbar strip above the "o" key, paw tips dangling
 *   over its top edge, no letter hidden.
 * - One smooth squat silhouette drawn as a single bezier path (ears,
 *   head, cheeks and body flow into each other, no joined shapes),
 *   with a soft vertical gradient so it does not read as flat cut-out.
 * - Almond eyes with upper eyelids; pupils track the tapped key, and
 *   when idle the cat looks around on its own (pupils wander, head
 *   tilts a little toward the look direction, ears twitch now and
 *   then). Blinking is a quick eyelid close, not an eye swap.
 * - Expressions: happy closed eyes on space/enter, narrowed eyes and
 *   sweat drops when typing very fast or reaching far, sleepy closed
 *   eyes after long idle, startled wide eyes on wake.
 * - Clicking is one straight arm from the left paw (drawn by the
 *   overlay), springing out smoothly and retracting to the dangling
 *   idle paw. The body itself never hops or leans.
 *
 * Decorative only: no pointer input, touches pass through to keys.
 */
@Composable
fun TypingBuddyView(
    mood: BuddyMood,
    modifier: Modifier = Modifier,
    reaction: BuddyReaction = BuddyReaction.NONE,
    pupilDirection: Offset = Offset.Zero,
    showSweat: Boolean = false,
    isReaching: Boolean = false
) {
    // Natural blink: eyelid closes and opens quickly every few seconds.
    var blinkPhase by remember { mutableStateOf(0f) }
    LaunchedEffect(mood) {
        while (true) {
            delay(Random.nextLong(2_200L, 4_200L))
            if (mood != BuddyMood.SLEEPING) {
                blinkPhase = 1f
                delay(90L)
                blinkPhase = 0f
            }
        }
    }

    // Idle look-around: when not reaching for a key, the cat glances
    // here and there on its own, like the reference.
    var idleLook by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(isReaching, mood) {
        if (!isReaching && mood != BuddyMood.SLEEPING) {
            while (true) {
                delay(Random.nextLong(1_400L, 3_000L))
                idleLook = Offset(
                    Random.nextFloat() * 2f - 1f,
                    Random.nextFloat() * 0.9f - 0.25f
                )
                delay(Random.nextLong(700L, 1_400L))
                idleLook = Offset.Zero
            }
        } else {
            idleLook = Offset.Zero
        }
    }

    // Occasional ear twitch.
    var earTwitch by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(3_500L, 7_000L))
            earTwitch = 1f
            delay(110L)
            earTwitch = 0f
            delay(110L)
            earTwitch = 0.6f
            delay(110L)
            earTwitch = 0f
        }
    }

    val happyEyes = reaction == BuddyReaction.HEART ||
        reaction == BuddyReaction.CELEBRATE
    val narrowedEyes = mood == BuddyMood.ANNOYED || mood == BuddyMood.CRYING
    val sweat = showSweat || narrowedEyes || reaction == BuddyReaction.DIZZY

    val lookTarget = if (isReaching) pupilDirection else idleLook
    val lookX by animateFloatAsState(
        targetValue = lookTarget.x.coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "buddyLookX"
    )
    val lookY by animateFloatAsState(
        targetValue = lookTarget.y.coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "buddyLookY"
    )
    val eyelid by animateFloatAsState(
        targetValue = when {
            mood == BuddyMood.SLEEPING || happyEyes -> 1f
            blinkPhase > 0f -> 1f
            narrowedEyes -> 0.45f
            mood == BuddyMood.IDLE -> 0.22f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 110),
        label = "buddyEyelid"
    )
    val headTilt by animateFloatAsState(
        targetValue = lookX * 4.5f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 160f),
        label = "buddyHeadTilt"
    )

    Box(modifier = modifier.size(width = 46.dp, height = 44.dp)) {
        Canvas(modifier = Modifier.size(width = 46.dp, height = 44.dp)) {
            val w = size.width
            val h = size.height
            val catBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF26262E), Color(0xFF101014))
            )
            val cat = Color(0xFF17171C)

            rotate(degrees = headTilt, pivot = Offset(w * 0.5f, h * 0.85f)) {
                // One smooth silhouette: ear, head, cheek, body and the
                // other side flow in a single bezier path.
                val twitch = earTwitch * h * 0.03f
                val body = Path().apply {
                    moveTo(w * 0.16f, h * 0.30f)
                    // Left ear up and down into the crown.
                    cubicTo(
                        w * 0.15f, h * 0.16f,
                        w * 0.17f, h * (0.05f + twitch / h),
                        w * 0.22f, h * 0.04f
                    )
                    cubicTo(
                        w * 0.28f, h * 0.10f,
                        w * 0.34f, h * 0.15f,
                        w * 0.42f, h * 0.17f
                    )
                    // Crown across to the right ear.
                    cubicTo(
                        w * 0.48f, h * 0.15f,
                        w * 0.54f, h * 0.15f,
                        w * 0.60f, h * 0.17f
                    )
                    cubicTo(
                        w * 0.68f, h * 0.15f,
                        w * 0.74f, h * 0.10f,
                        w * 0.80f, h * 0.04f
                    )
                    cubicTo(
                        w * 0.85f, h * 0.05f,
                        w * 0.87f, h * 0.16f,
                        w * 0.86f, h * 0.30f
                    )
                    // Right cheek and body side, gently bulging.
                    cubicTo(
                        w * 0.95f, h * 0.44f,
                        w * 0.96f, h * 0.66f,
                        w * 0.88f, h * 0.82f
                    )
                    // Bottom, slightly flattened where it sits.
                    cubicTo(
                        w * 0.78f, h * 0.94f,
                        w * 0.64f, h * 0.97f,
                        w * 0.50f, h * 0.97f
                    )
                    cubicTo(
                        w * 0.36f, h * 0.97f,
                        w * 0.22f, h * 0.94f,
                        w * 0.13f, h * 0.82f
                    )
                    // Left cheek back up to the ear.
                    cubicTo(
                        w * 0.05f, h * 0.66f,
                        w * 0.07f, h * 0.44f,
                        w * 0.16f, h * 0.30f
                    )
                    close()
                }
                drawPath(body, catBrush)

                // Inner ears, soft dark grey.
                val innerEar = Color(0xFF3A3A44)
                drawPath(
                    Path().apply {
                        moveTo(w * 0.20f, h * 0.24f)
                        cubicTo(w * 0.21f, h * 0.16f, w * 0.22f, h * 0.11f, w * 0.24f, h * 0.10f)
                        cubicTo(w * 0.28f, h * 0.14f, w * 0.32f, h * 0.17f, w * 0.35f, h * 0.19f)
                        cubicTo(w * 0.30f, h * 0.22f, w * 0.24f, h * 0.24f, w * 0.20f, h * 0.24f)
                        close()
                    },
                    innerEar
                )
                drawPath(
                    Path().apply {
                        moveTo(w * 0.82f, h * 0.24f)
                        cubicTo(w * 0.81f, h * 0.16f, w * 0.80f, h * 0.11f, w * 0.78f, h * 0.10f)
                        cubicTo(w * 0.74f, h * 0.14f, w * 0.70f, h * 0.17f, w * 0.67f, h * 0.19f)
                        cubicTo(w * 0.72f, h * 0.22f, w * 0.78f, h * 0.24f, w * 0.82f, h * 0.24f)
                        close()
                    },
                    innerEar
                )

                // Dangling paw tips, rounded, below the body.
                drawOval(
                    color = cat,
                    topLeft = Offset(w * 0.20f, h * 0.90f),
                    size = Size(w * 0.17f, h * 0.13f)
                )
                drawOval(
                    color = cat,
                    topLeft = Offset(w * 0.63f, h * 0.90f),
                    size = Size(w * 0.17f, h * 0.13f)
                )

                // Almond eyes with eyelids. The lid is the cat colour
                // sweeping down over the eye white.
                val eyeY = h * 0.50f
                val eyeDx = w * 0.195f
                val eyeW = w * 0.21f
                val eyeH = h * 0.27f
                for (side in listOf(-1f, 1f)) {
                    val ex = w * 0.50f + side * eyeDx
                    if (happyEyes || mood == BuddyMood.SLEEPING) {
                        // Happy/sleeping closed curve.
                        drawArc(
                            color = Color.White.copy(alpha = 0.92f),
                            startAngle = 15f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(ex - eyeW / 2f, eyeY - eyeH * 0.32f),
                            size = Size(eyeW, eyeH * 0.64f),
                            style = Stroke(width = w * 0.038f, cap = StrokeCap.Round)
                        )
                    } else {
                        drawOval(
                            color = Color.White,
                            topLeft = Offset(ex - eyeW / 2f, eyeY - eyeH / 2f),
                            size = Size(eyeW, eyeH)
                        )
                        // Vertical oval pupil with a tiny highlight.
                        val pupilCx = ex + lookX * w * 0.04f
                        val pupilCy = eyeY + lookY * h * 0.045f
                        drawOval(
                            color = cat,
                            topLeft = Offset(pupilCx - w * 0.036f, pupilCy - h * 0.085f),
                            size = Size(w * 0.072f, h * 0.17f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = w * 0.016f,
                            center = Offset(pupilCx + w * 0.02f, pupilCy - h * 0.04f)
                        )
                        // Upper eyelid sweeping down, clipped to the
                        // eye shape so it reads as a lid, not a blob.
                        if (eyelid > 0.01f) {
                            val lidH = eyeH * eyelid
                            val eyeClip = Path().apply {
                                addOval(
                                    androidx.compose.ui.geometry.Rect(
                                        ex - eyeW / 2f, eyeY - eyeH / 2f,
                                        ex + eyeW / 2f, eyeY + eyeH / 2f
                                    )
                                )
                            }
                            withTransform({ clipPath(eyeClip) }) {
                                drawRect(
                                    color = cat,
                                    topLeft = Offset(ex - eyeW / 2f, eyeY - eyeH / 2f),
                                    size = Size(eyeW, lidH)
                                )
                            }
                            drawLine(
                                color = Color.White.copy(alpha = 0.7f),
                                start = Offset(ex - eyeW * 0.42f, eyeY - eyeH / 2f + lidH),
                                end = Offset(ex + eyeW * 0.42f, eyeY - eyeH / 2f + lidH),
                                strokeWidth = w * 0.028f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Tiny nose and mouth, barely-there like the reference.
                drawOval(
                    color = Color(0xFF4A3540),
                    topLeft = Offset(w * 0.475f, h * 0.625f),
                    size = Size(w * 0.05f, h * 0.035f)
                )
                if (reaction == BuddyReaction.STARTLED) {
                    drawOval(
                        color = Color.White.copy(alpha = 0.9f),
                        topLeft = Offset(w * 0.475f, h * 0.68f),
                        size = Size(w * 0.05f, h * 0.06f)
                    )
                }

                // Short grey whiskers inside the cheeks.
                val whisker = Color.White.copy(alpha = 0.38f)
                for (side in listOf(-1f, 1f)) {
                    for (row in 0..2) {
                        val wy = h * (0.66f + row * 0.065f)
                        drawLine(
                            whisker,
                            Offset(w * 0.50f + side * w * 0.27f, wy),
                            Offset(w * 0.50f + side * w * 0.42f, wy + h * 0.018f),
                            strokeWidth = w * 0.02f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Blue sweat drops beside the ears.
                if (sweat) {
                    val drop = Color(0xFF7EC8F7)
                    for (side in listOf(-1f, 1f)) {
                        val cx = w * 0.50f + side * w * 0.53f
                        val cy = h * 0.14f
                        drawCircle(drop, w * 0.062f, Offset(cx, cy + h * 0.045f))
                        drawPath(
                            Path().apply {
                                moveTo(cx - w * 0.062f, cy + h * 0.045f)
                                lineTo(cx, cy - h * 0.075f)
                                lineTo(cx + w * 0.062f, cy + h * 0.045f)
                                close()
                            },
                            drop
                        )
                    }
                }
            }
        }
    }
}
