package uk.edbetter.kemdaily.ui

import android.speech.tts.TextToSpeech
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Locale
import uk.edbetter.kemdaily.R
import uk.edbetter.kemdaily.ui.theme.Green
import uk.edbetter.kemdaily.ui.theme.Navy

/** Kemistri's caption colours: gold speaker name, cream words on a dark navy band. */
private val CaptionNavy = Color(0xE6071526)
private val CaptionGold = Color(0xFFF6C446)
private val CaptionCream = Color(0xFFF3EEE4)

/** Mendeleev's poses, copied from Kemistri. Between lines he stands idle (neutral). */
/** [scale] evens out the art: the confident pose (Kemistri's home art) is drawn larger than the rest. */
enum class MendeleevPose(@DrawableRes val res: Int, val scale: Float = 1f) {
    NEUTRAL(R.drawable.mendeleev_neutral),
    WINK(R.drawable.mendeleev_wink),
    CHEER(R.drawable.mendeleev_cheer),
    PRESENT(R.drawable.mendeleev_present),
    PANIC(R.drawable.mendeleev_panic),
    POINT_UP(R.drawable.mendeleev_point_up),
    THINK(R.drawable.mendeleev_think),
    CONFIDENT(R.drawable.mendeleev_confident, scale = .74f),
}

private enum class Speaker { MENDELEEV, AGENT_M }

/** One caption line, Kemistri style: when it shows, who says it, and Mendeleev's pose meanwhile. */
private data class Cue(val start: Float, val end: Float, val who: Speaker, @StringRes val line: Int, val pose: MendeleevPose)

/**
 * The intro's timeline in seconds: five scenes, about 41 s, skippable. Actions (the biscuit theft,
 * Agent M behind the books, the cards, the peek, the burst, the glowing cards) are timed against it.
 */
private object IntroScript {
    const val TITLE_END = 2.2f
    // Scene 1: a perfectly ordinary day.
    const val SNATCH_START = 4.2f
    const val SNATCH_END = 5.6f
    // Scene 2: the secret agent, peeking out from behind the books.
    const val BOOKS_START = 7.4f
    const val BOOKS_END = 15.8f
    // Scene 3: the mission arrives.
    const val CARDS_AT = 16.0f
    const val LENS_AT = 18.0f
    const val PEEK_START = 19.8f
    const val PEEK_END = 22.4f
    // Scene 4: the detective's challenge. Agent M stands on the desk from here on.
    const val ON_DESK_AT = 24.4f
    const val EYE_ROLL_AT = 31.0f
    const val BURST_AT = 30.6f
    // Scene 5: the daily adventure; the cards glow, then become the menu.
    const val GLOW_AT = 32.6f
    const val END = 41.0f

    val cues = listOf(
        Cue(2.4f, 5.0f, Speaker.MENDELEEV, R.string.intro_s1_ordinary, MendeleevPose.NEUTRAL),
        Cue(5.2f, 7.2f, Speaker.MENDELEEV, R.string.intro_s1_biscuit, MendeleevPose.PANIC),
        Cue(7.6f, 9.4f, Speaker.MENDELEEV, R.string.intro_s2_identify, MendeleevPose.POINT_UP),
        Cue(9.6f, 11.2f, Speaker.AGENT_M, R.string.intro_s2_name, MendeleevPose.THINK),
        Cue(11.4f, 12.4f, Speaker.MENDELEEV, R.string.intro_s2_and_biscuit, MendeleevPose.THINK),
        Cue(12.6f, 13.4f, Speaker.AGENT_M, R.string.intro_s2_classified, MendeleevPose.THINK),
        Cue(13.6f, 15.8f, Speaker.MENDELEEV, R.string.intro_s2_troublemaker, MendeleevPose.CONFIDENT),
        Cue(16.0f, 17.8f, Speaker.MENDELEEV, R.string.intro_s3_just_the_agent, MendeleevPose.PRESENT),
        Cue(18.0f, 20.0f, Speaker.MENDELEEV, R.string.intro_s3_mission, MendeleevPose.PRESENT),
        Cue(20.2f, 22.0f, Speaker.AGENT_M, R.string.intro_s3_crumbs, MendeleevPose.PRESENT),
        Cue(22.2f, 24.2f, Speaker.MENDELEEV, R.string.intro_s3_crack, MendeleevPose.PRESENT),
        Cue(24.4f, 26.6f, Speaker.MENDELEEV, R.string.intro_s4_three, MendeleevPose.WINK),
        Cue(26.8f, 27.6f, Speaker.AGENT_M, R.string.intro_s4_and_me, MendeleevPose.WINK),
        Cue(27.8f, 29.2f, Speaker.MENDELEEV, R.string.intro_s4_suspect, MendeleevPose.CONFIDENT),
        Cue(29.4f, 30.4f, Speaker.AGENT_M, R.string.intro_s4_lawyer, MendeleevPose.CONFIDENT),
        Cue(30.6f, 32.4f, Speaker.MENDELEEV, R.string.intro_s4_elementary, MendeleevPose.CHEER),
        Cue(32.6f, 33.8f, Speaker.AGENT_M, R.string.intro_s5_weekends, MendeleevPose.THINK),
        Cue(34.0f, 35.8f, Speaker.MENDELEEV, R.string.intro_s5_no_weekends, MendeleevPose.POINT_UP),
        Cue(36.0f, 37.4f, Speaker.MENDELEEV, R.string.intro_s5_tomorrow, MendeleevPose.WINK),
        Cue(37.6f, 38.8f, Speaker.AGENT_M, R.string.intro_s5_biscuits, MendeleevPose.WINK),
        Cue(39.0f, 40.8f, Speaker.MENDELEEV, R.string.intro_s5_choose, MendeleevPose.CHEER),
    )

    fun cueAt(t: Float): Cue? = cues.firstOrNull { t >= it.start && t < it.end }

    /** The pose is held a moment past the last word, so a raised hand never drops mid-sentence. */
    fun poseAt(t: Float): MendeleevPose = cues.firstOrNull { t >= it.start && t < it.end + .5f }?.pose ?: MendeleevPose.NEUTRAL
}

/** The three daily games, as the cards on Mendeleev's desk and on the final menu. */
enum class IntroCard(val emoji: String, @StringRes val title: Int, @StringRes val tagline: Int, val colour: Color) {
    BOARD("🔍", R.string.intro_card_board, R.string.intro_card_board_tag, Color(0xFFFFD45C)),
    SCIENCE("🧪", R.string.intro_card_science, R.string.intro_card_science_tag, Color(0xFFC79BFF)),
    ELEMENT("⚛️", R.string.intro_card_element, R.string.intro_card_element_tag, Color(0xFF8EE39A)),
}

/**
 * The first-launch intro: Mendeleev, the mission director, recruits the player as today's chemistry
 * detective. Captions and voice-over follow Kemistri's Periodic Hotel: a timed script, poses on
 * cue, and the phone's own text-to-speech (English only; other languages get captions).
 */
@Composable
fun IntroComic(
    soundOn: Boolean,
    englishVoice: Boolean,
    reducedMotion: Boolean,
    onChoose: (IntroCard) -> Unit,
    onDone: () -> Unit,
) {
    var time by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(true) }
    var sound by remember { mutableStateOf(soundOn) }
    val finished = time >= IntroScript.END

    // The story clock.
    LaunchedEffect(playing, finished) {
        if (!playing || finished) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (time < IntroScript.END) {
            val now = withFrameNanos { it }
            time = (time + (now - last) / 1_000_000_000f).coerceAtMost(IntroScript.END)
            last = now
        }
    }

    val cue = IntroScript.cueAt(time)
    val voice = rememberIntroVoice(enabled = sound && englishVoice)
    LaunchedEffect(cue, sound, playing) {
        if (cue != null && sound && playing) voice.say(cue)
        if (!playing || !sound) voice.stop()
    }

    Dialog(onDismissRequest = onDone, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF2B1D14), Color(0xFF4A3220), Color(0xFF6B4A2E))))) {
            Study()
            if (finished) {
                MissionMenu(onChoose, onDone)
            } else {
                Scene(time, reducedMotion)
                // Captions and controls, bottom, like Kemistri.
                if (time >= IntroScript.TITLE_END) {
                    Row(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(12.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Box(Modifier.weight(1f)) { cue?.let { Caption(it) } }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ControlButton(if (sound) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff, stringResource(R.string.intro_sound)) { sound = !sound }
                            ControlButton(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, stringResource(R.string.intro_pause)) { playing = !playing }
                            ControlButton(Icons.Default.Replay, stringResource(R.string.intro_replay)) { time = 0f; playing = true }
                            ControlButton(Icons.Default.SkipNext, stringResource(R.string.intro_skip)) { voice.stop(); time = IntroScript.END }
                        }
                    }
                } else {
                    Text(
                        stringResource(R.string.intro_skip),
                        Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp).clip(CircleShape)
                            .background(CaptionNavy).clickable { time = IntroScript.END }.padding(horizontal = 14.dp, vertical = 6.dp),
                        color = CaptionCream, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick, Modifier.padding(2.dp).size(40.dp).clip(CircleShape).background(CaptionNavy)) {
        Icon(icon, label, tint = CaptionCream)
    }
}

@Composable
private fun Caption(cue: Cue) {
    AnimatedContent(cue, transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) }, label = "caption") { line ->
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CaptionNavy).padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(if (line.who == Speaker.MENDELEEV) R.string.intro_speaker_mendeleev else R.string.intro_speaker_agent),
                color = CaptionGold, fontWeight = FontWeight.Bold, fontSize = 12.sp,
            )
            Text(stringResource(line.line), color = CaptionCream, fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 19.sp, textAlign = TextAlign.Center, maxLines = 3)
        }
    }
}

/** A warm study: a glowing window, bookshelves and a desk, drawn in code. */
@Composable
private fun Study() {
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(Brush.radialGradient(listOf(Color(0x66FFD27A), Color.Transparent), center = Offset(size.width * .82f, size.height * .16f), radius = size.width * .55f))
        // Window panes.
        val window = Offset(size.width * .66f, size.height * .07f)
        drawRoundRect(Color(0x335A8FD0), window, Size(size.width * .3f, size.height * .2f), CornerRadius(8f))
        drawLine(Color(0x55241810), Offset(window.x + size.width * .15f, window.y), Offset(window.x + size.width * .15f, window.y + size.height * .2f), 6f)
        // Shelves of books on the left.
        repeat(3) { shelf ->
            val y = size.height * (.12f + shelf * .1f)
            drawRect(Color(0x55180F0A), Offset(0f, y + 34f), Size(size.width * .42f, 8f))
            repeat(9) { book ->
                val colours = listOf(0xFF8C3B2E, 0xFF3E6B4F, 0xFF5B4B8A, 0xFFB8862E, 0xFF2F5C7A)
                val h = 30f + (book * 7 % 4) * 4f
                drawRect(Color(colours[(book + shelf) % colours.size]).copy(alpha = .6f), Offset(12f + book * size.width * .045f, y + 34f - h), Size(size.width * .036f, h))
            }
        }
        // The desk.
        drawRoundRect(Color(0xFF7A4E2D), Offset(-20f, size.height * .66f), Size(size.width + 40f, size.height * .4f), CornerRadius(30f))
        drawRect(Color(0x22000000), Offset(0f, size.height * .66f), Size(size.width, 14f))
    }
}

@Composable
private fun Scene(time: Float, reducedMotion: Boolean) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        // Title card.
        AnimatedVisibility(time < IntroScript.TITLE_END, Modifier.align(Alignment.Center), enter = fadeIn() + scaleIn(spring(dampingRatio = .5f)), exit = fadeOut()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⚛️", fontSize = 44.sp)
                Text(stringResource(R.string.app_name), color = CaptionGold, fontSize = 38.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Text(
                    stringResource(R.string.intro_tagline),
                    Modifier.padding(top = 10.dp).graphicsLayer { rotationZ = -3f }.clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF3E6C8)).padding(horizontal = 18.dp, vertical = 8.dp),
                    color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                )
            }
        }
        if (time < IntroScript.TITLE_END) return@BoxWithConstraints

        // Mendeleev, standing behind the desk, with a gentle idle sway.
        val sway by rememberInfiniteTransition(label = "idle").animateFloat(
            -1f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway",
        )
        val pose = IntroScript.poseAt(time)
        Box(
            Modifier.align(Alignment.BottomStart).offset(x = w * .02f, y = -h * .17f).height(h * .5f).width(w * .56f)
                .graphicsLayer { if (!reducedMotion) { rotationZ = sway * 1.2f; translationY = sway * 3f } },
        ) {
            AnimatedContent(pose, transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(140)) }, label = "pose") { p ->
                Image(
                    painterResource(p.res), null,
                    Modifier.fillMaxSize().graphicsLayer {
                        scaleX = p.scale; scaleY = p.scale
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 1f)
                    },
                )
            }
            // Until the detective pose is painted, a magnifying glass appears in his hand.
            if (time >= IntroScript.LENS_AT && time < IntroScript.BURST_AT) {
                // Held up in his raised right hand (the presenting pose).
                Text("🔍", fontSize = 40.sp, modifier = Modifier.align(Alignment.TopEnd).offset(x = (-2).dp, y = h * .16f).graphicsLayer { rotationZ = -20f })
            }
        }

        // The biscuit on its plate, until Agent M snatches it.
        if (time < IntroScript.SNATCH_START + .4f) {
            Text("🍪", fontSize = 30.sp, modifier = Modifier.align(Alignment.TopStart).offset(x = w * .55f, y = h * .62f))
        }
        Box(Modifier.align(Alignment.TopStart).offset(x = w * .52f, y = h * .66f).size(width = 56.dp, height = 10.dp).clip(CircleShape).background(Color(0xFFEDE6DA)))

        // Scene 1: Agent M snatches the biscuit and races away.
        if (time in IntroScript.SNATCH_START..IntroScript.SNATCH_END) {
            val p = (time - IntroScript.SNATCH_START) / (IntroScript.SNATCH_END - IntroScript.SNATCH_START)
            val hop = kotlin.math.abs(kotlin.math.sin(p * 18f)) * 14f
            Box(Modifier.align(Alignment.TopStart).offset(x = w * (1.05f - 1.4f * p), y = h * .58f - hop.dp)) {
                AgentM(Modifier.size(70.dp))
                if (p > .3f) Text("🍪", fontSize = 24.sp, modifier = Modifier.align(Alignment.BottomEnd))
            }
        }

        // Scene 2: a stack of books on the right of the desk, with Agent M peeking out, biscuit in hand.
        if (time >= IntroScript.BOOKS_START && time < IntroScript.CARDS_AT) {
            Box(Modifier.align(Alignment.TopEnd).offset(x = (-70).dp, y = h * .5f).size(width = 92.dp, height = 110.dp)) {
                val peek = ((time - IntroScript.BOOKS_START) * 2.5f).coerceIn(0f, 1f)
                // He straightens his sunglasses as he introduces himself.
                val adjust = if (time in 9.6f..10.4f) kotlin.math.sin((time - 9.6f) * 24f) * 6f else 0f
                Box(Modifier.align(Alignment.TopCenter).offset(x = (28 * peek).dp, y = 6.dp).graphicsLayer { rotationZ = adjust }) {
                    AgentM(Modifier.size(58.dp))
                    Text("🍪", fontSize = 18.sp, modifier = Modifier.align(Alignment.BottomEnd))
                }
                Books(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(70.dp))
            }
        }

        // Scene 3 onwards: three mission cards drop onto the desk with a thump, and later glow.
        if (time >= IntroScript.CARDS_AT) {
            val glow by rememberInfiniteTransition(label = "glow").animateFloat(
                .4f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "glow pulse",
            )
            Row(
                // Clear of the caption controls on the right.
                Modifier.align(Alignment.BottomEnd).offset(y = -h * .2f).padding(end = 62.dp).width(w * .44f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IntroCard.entries.forEachIndexed { index, card ->
                    val landed = time >= IntroScript.CARDS_AT + index * .25f
                    val drop by animateFloatAsState(
                        if (landed) 0f else -1f,
                        if (reducedMotion) tween(0) else spring(dampingRatio = .45f, stiffness = 240f),
                        label = "card drop",
                    )
                    val glowing = time >= IntroScript.GLOW_AT && !reducedMotion
                    Box(
                        Modifier.weight(1f).graphicsLayer {
                            translationY = drop * h.toPx(); rotationZ = (index - 1) * 5f
                            if (glowing) { scaleX = 1f + .06f * glow; scaleY = 1f + .06f * glow }
                        },
                    ) {
                        // A halo a little larger than the card (scaled, since padding cannot be negative).
                        if (glowing) Box(
                            Modifier.matchParentSize().graphicsLayer { scaleX = 1.14f; scaleY = 1.1f }
                                .clip(RoundedCornerShape(14.dp)).background(CaptionGold.copy(alpha = .45f * glow)),
                        )
                        DeskCard(card)
                        // Agent M peers nervously around the middle card.
                        if (index == 1 && time in IntroScript.PEEK_START..IntroScript.PEEK_END) {
                            val peek = ((time - IntroScript.PEEK_START) * 3f).coerceAtMost(1f)
                            AgentM(Modifier.align(Alignment.TopCenter).offset(y = (-34 * peek).dp).size(46.dp))
                        }
                    }
                }
            }
        }

        // Scene 4 onwards: Agent M stands on the desk by the cards, rolling his eyes (a spin) at "Elementary".
        if (time >= IntroScript.ON_DESK_AT) {
            val roll = if (time in IntroScript.EYE_ROLL_AT..IntroScript.EYE_ROLL_AT + .6f) (time - IntroScript.EYE_ROLL_AT) / .6f * 360f else 0f
            val bob by rememberInfiniteTransition(label = "bob").animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "bob")
            AgentM(
                Modifier.align(Alignment.TopEnd).offset(x = (-66).dp, y = h * .44f - (if (reducedMotion) 0f else bob * 6f).dp).size(56.dp)
                    .graphicsLayer { rotationZ = roll },
            )
        }

        if (time >= IntroScript.BURST_AT && time < IntroScript.BURST_AT + 1.2f && !reducedMotion) Burst(CaptionGold, Modifier.fillMaxSize(), sparks = 40)
    }
}

/** A small stack of books on the desk, for Agent M to hide behind. */
@Composable
private fun Books(modifier: Modifier) {
    Canvas(modifier) {
        val colours = listOf(Color(0xFF8C3B2E), Color(0xFF3E6B4F), Color(0xFF5B4B8A), Color(0xFFB8862E))
        val bookHeight = size.height / 4
        colours.forEachIndexed { i, colour ->
            val inset = (i % 2) * size.width * .06f
            drawRoundRect(colour, Offset(inset, size.height - bookHeight * (i + 1)), Size(size.width - inset * 2, bookHeight - 2f), CornerRadius(4f))
            drawLine(Color(0x66FFFFFF), Offset(inset + 8f, size.height - bookHeight * (i + 1) + bookHeight / 2), Offset(size.width - inset - 8f, size.height - bookHeight * (i + 1) + bookHeight / 2), 2f)
        }
    }
}

@Composable
private fun DeskCard(card: IntroCard) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(card.colour).padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(card.emoji, fontSize = 22.sp)
        // Small desk cards: words wrap between words, never inside one ("Uncovere-d").
        androidx.compose.foundation.text.BasicText(
            stringResource(card.title),
            style = androidx.compose.ui.text.TextStyle(color = Navy, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, lineHeight = 11.sp),
            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 10.sp),
            maxLines = 2,
        )
    }
}

/** The last scene: the cards become the real menu. */
@Composable
private fun MissionMenu(onChoose: (IntroCard) -> Unit, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Image(painterResource(MendeleevPose.PRESENT.res), null, Modifier.height(150.dp))
            AgentM(Modifier.size(52.dp))
        }
        Text(stringResource(R.string.app_name), color = CaptionGold, fontSize = 30.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))
        Text(
            stringResource(R.string.intro_final_tagline),
            Modifier.padding(vertical = 10.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF3E6C8)).padding(horizontal = 18.dp, vertical = 8.dp),
            color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Black,
        )
        IntroCard.entries.forEach { card ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(16.dp)).background(card.colour)
                    .clickable { onChoose(card) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(card.emoji, fontSize = 30.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(card.title), color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp)
                    Text(stringResource(card.tagline), color = Navy.copy(alpha = .75f), fontSize = 13.sp)
                }
            }
        }
        Button(onDone, Modifier.padding(top = 14.dp).fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) {
            Text(stringResource(R.string.intro_lets_go), fontWeight = FontWeight.Black, fontSize = 16.sp)
        }
    }
}

/**
 * Agent M: the round blue Kemistri Everyday molecule in secret-agent sunglasses, drawn in code so it
 * needs no image and stays sharp at any size. A painted version (docs/ASSET_PROMPTS.md) can replace it.
 */
@Composable
fun AgentM(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = size.minDimension
        val c = Offset(size.width / 2, size.height / 2)
        val atoms = listOf(Offset(-.34f, -.32f) to Color(0xFFFFA31A), Offset(.36f, -.12f) to Color(0xFFFF5C8A), Offset(-.36f, .22f) to Color(0xFF3CCB5A), Offset(.3f, .34f) to Color(0xFF9B5CFF))
        atoms.forEach { (o, colour) ->
            val p = c + Offset(o.x * r, o.y * r)
            drawLine(Color(0xFF9AA3AD), c, p, strokeWidth = r * .06f)
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = .6f), colour), center = p - Offset(r * .03f, r * .03f), radius = r * .14f), radius = r * .12f, center = p)
        }
        drawCircle(Brush.radialGradient(listOf(Color(0xFF7FD0FF), Color(0xFF1C7CE0)), center = c - Offset(r * .08f, r * .1f), radius = r * .4f), radius = r * .3f, center = c)
        // Sunglasses.
        val eyeY = c.y - r * .06f
        listOf(-1f, 1f).forEach { side ->
            drawRoundRect(Color(0xFF111111), Offset(c.x + side * r * .12f - r * .1f, eyeY - r * .055f), Size(r * .2f, r * .11f), CornerRadius(r * .04f))
            drawLine(Color.White.copy(alpha = .5f), Offset(c.x + side * r * .12f - r * .06f, eyeY - r * .03f), Offset(c.x + side * r * .12f - r * .02f, eyeY - r * .03f), strokeWidth = r * .015f, cap = StrokeCap.Round)
        }
        drawLine(Color(0xFF111111), Offset(c.x - r * .03f, eyeY), Offset(c.x + r * .03f, eyeY), strokeWidth = r * .025f)
        // A confident smile.
        drawArc(Color(0xFF0B2E5C), 20f, 140f, false, Offset(c.x - r * .1f, c.y + r * .02f), Size(r * .2f, r * .12f), style = Stroke(width = r * .03f, cap = StrokeCap.Round))
    }
}

/** Voice-over with the phone's text-to-speech, cast like Kemistri: Mendeleev warm and British, Agent M quick and high. */
private class IntroVoice(context: android.content.Context, private val enabled: Boolean) {
    private var ready = false
    private val tts: TextToSpeech? = if (!enabled) null else TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
    }
    private val resources = context.resources

    fun say(cue: Cue) {
        val engine = tts ?: return
        if (!ready) return
        val british = Locale.UK
        if (cue.who == Speaker.MENDELEEV) {
            engine.language = british
            engine.voices?.firstOrNull { it.locale == british && !it.isNetworkConnectionRequired && it.name.contains("gbd") }
                ?.let { engine.voice = it }
            engine.setPitch(.78f); engine.setSpeechRate(.93f)
        } else {
            engine.language = Locale.US
            engine.setPitch(1.35f); engine.setSpeechRate(1.12f)
        }
        engine.speak(resources.getString(cue.line), TextToSpeech.QUEUE_FLUSH, null, "intro_${cue.start}")
    }

    fun stop() { tts?.stop() }
    fun shutdown() { tts?.stop(); tts?.shutdown() }
}

@Composable
private fun rememberIntroVoice(enabled: Boolean): IntroVoice {
    val context = LocalContext.current
    val voice = remember(enabled) { IntroVoice(context, enabled) }
    DisposableEffect(voice) { onDispose { voice.shutdown() } }
    return voice
}
