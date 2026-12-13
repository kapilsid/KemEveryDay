package uk.edbetter.kemdaily.ui

import org.jetbrains.compose.resources.StringResource
import uk.edbetter.kemdaily.resources.*
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import uk.edbetter.kemdaily.ui.theme.Coral
import uk.edbetter.kemdaily.ui.theme.Gold
import uk.edbetter.kemdaily.ui.theme.Green
import uk.edbetter.kemdaily.ui.theme.Navy
import kotlin.random.Random

/**
 * Game-feel for Science Uncovered: letter tiles that pop in, a shake on a wrong letter, hearts that
 * burst when lost, rolling numbers, a combo chip and a lab assistant who cracks jokes.
 * Everything honours the Reduced motion setting.
 */

/** The answer as letter tiles. Newly revealed letters pop in, one after another. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnswerTiles(answer: String, guessed: Set<Char>, complete: Boolean, solved: Boolean, reducedMotion: Boolean) {
    val words = remember(answer) { answer.uppercase().trim().split(Regex("\\s+")) }
    val longest = words.maxOf { word -> word.count(Char::isLetter) }.coerceAtLeast(1)
    // Letters showing when the screen opened appear without a pop (a restored game).
    val shownAtStart = remember(answer) { guessed.toSet() + if (complete) answer.uppercase().toSet() else emptySet() }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = 4.dp
        val tile = min(30.dp, (maxWidth - gap * (longest - 1)) / longest)
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tile * .6f, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            var letterIndex = 0
            words.forEach { word ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    word.filter(Char::isLetter).forEach { letter ->
                        val known = letter in guessed
                        val showing = known || complete
                        val colour = when {
                            !showing -> Color.White
                            known || solved -> Green
                            else -> Coral // revealed by a skip or the last life
                        }
                        LetterTile(
                            letter = letter,
                            showing = showing,
                            colour = colour,
                            size = tile,
                            pop = showing && letter !in shownAtStart && !reducedMotion,
                            delayMillis = (letterIndex * 45L).coerceAtMost(600L),
                        )
                        letterIndex++
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterTile(letter: Char, showing: Boolean, colour: Color, size: androidx.compose.ui.unit.Dp, pop: Boolean, delayMillis: Long) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(showing, pop) {
        if (showing && pop) {
            scale.snapTo(.2f)
            delay(delayMillis)
            scale.animateTo(1f, spring(dampingRatio = .35f, stiffness = Spring.StiffnessMedium))
        }
    }
    val background by androidx.compose.animation.animateColorAsState(colour, tween(220), label = "tile")
    Box(
        Modifier.width(size).height(size * 1.25f)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .background(background, RoundedCornerShape(7.dp))
            .border(1.5.dp, if (showing) background else Navy.copy(alpha = .18f), RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (showing) Text(letter.toString(), color = Color.White, fontWeight = FontWeight.Black, fontSize = (size.value * .6f).sp)
    }
}

/** Shakes sideways each time [trigger] changes (after the first value). */
fun Modifier.shake(trigger: Int, reducedMotion: Boolean): Modifier = composed {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0 && !reducedMotion) {
            offset.animateTo(
                0f,
                keyframes {
                    durationMillis = 420
                    -18f at 50; 16f at 110; -12f at 170; 9f at 230; -5f at 290; 2f at 350
                },
            )
        }
    }
    graphicsLayer { translationX = offset.value * density }
}

/** Five hearts; a lost heart shrinks and fades instead of vanishing. */
@Composable
fun HeartsRow(lives: Int, max: Int, reducedMotion: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(max) { index ->
            val alive = index < lives
            val scale by animateFloatAsState(
                if (alive) 1f else .55f,
                if (reducedMotion) tween(0) else spring(dampingRatio = .3f, stiffness = Spring.StiffnessLow),
                label = "heart",
            )
            Text(
                if (alive) "❤️" else "🤍",
                fontSize = 20.sp,
                modifier = Modifier.scale(scale).alpha(if (alive) 1f else .45f),
            )
        }
    }
}

/** A number that rolls to its new value. */
@Composable
fun rollingNumber(value: Int, reducedMotion: Boolean): Int {
    val shown by animateIntAsState(value, if (reducedMotion) tween(0) else tween(650), label = "number")
    return shown
}

/** "+125" that rises and fades over the score each time [key] changes. */
@Composable
fun ScorePop(points: Int, key: Int, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    if (key == 0 || points <= 0 || reducedMotion) return
    val t = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { t.animateTo(1f, tween(1100)) }
    Text(
        "+$points",
        modifier.graphicsLayer {
            translationY = -60f * t.value * density
            alpha = (1f - t.value * t.value).coerceIn(0f, 1f)
            val s = 1f + .4f * (1f - t.value)
            scaleX = s; scaleY = s
        },
        color = Gold, fontWeight = FontWeight.Black, fontSize = 26.sp,
    )
}

/** "Combo ×3 🔥" for letters found in a row. Float it over other content so it never moves the keyboard. */
@Composable
fun ComboChip(combo: Int, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    AnimatedContent(
        combo,
        modifier = modifier,
        transitionSpec = {
            if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            else (scaleIn(spring(dampingRatio = .4f)) + fadeIn()) togetherWith fadeOut(tween(120))
        },
        label = "combo",
    ) { value ->
        if (value >= 2) {
            Text(
                org.jetbrains.compose.resources.stringResource(Res.string.fun_combo, value),
                Modifier.background(Gold, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp),
                color = Navy, fontWeight = FontWeight.Black, fontSize = 13.sp,
            )
        }
    }
}

/**
 * The lab assistant's comment, popping in each time it changes. It always takes [QUIP_HEIGHT], with or
 * without a line, so a joke appearing never pushes the keyboard away from the player's finger.
 */
@Composable
fun QuipBubble(text: String?, reducedMotion: Boolean) {
    AnimatedContent(
        text,
        modifier = Modifier.fillMaxWidth().height(QUIP_HEIGHT),
        transitionSpec = {
            if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            else (scaleIn(spring(dampingRatio = .45f), initialScale = .7f) + fadeIn()) togetherWith fadeOut(tween(100))
        },
        label = "quip",
    ) { line ->
        if (line != null) {
            Box(
                Modifier.fillMaxWidth().height(QUIP_HEIGHT)
                    .background(Color(0xFFEDE7FF), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    line,
                    color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp,
                    textAlign = TextAlign.Center, maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }
    }
}

val QUIP_HEIGHT = 50.dp

/** The lab assistant's lines, picked at random without repeating the last one. */
enum class Quip(vararg val lines: StringResource) {
    CORRECT(Res.string.fun_correct_1, Res.string.fun_correct_2, Res.string.fun_correct_3, Res.string.fun_correct_4, Res.string.fun_correct_5),
    WRONG(Res.string.fun_wrong_1, Res.string.fun_wrong_2, Res.string.fun_wrong_3, Res.string.fun_wrong_4, Res.string.fun_wrong_5, Res.string.fun_wrong_6),
    LAST_LIFE(Res.string.fun_last_life),
    SOLVED(Res.string.fun_solved_1, Res.string.fun_solved_2, Res.string.fun_solved_3, Res.string.fun_solved_4, Res.string.fun_solved_5),
    PERFECT(Res.string.fun_perfect),
    CLUE(Res.string.fun_clue_1, Res.string.fun_clue_2),
    SKIP(Res.string.fun_skip_1, Res.string.fun_skip_2),
    RUN_OVER(Res.string.fun_run_over_1, Res.string.fun_run_over_2),

    // Molecule Board
    BOARD_NEW(Res.string.fun_board_new_1, Res.string.fun_board_new_2, Res.string.fun_board_new_3, Res.string.fun_board_new_4, Res.string.fun_board_new_5),
    BOARD_REPEAT(Res.string.fun_board_repeat_1, Res.string.fun_board_repeat_2, Res.string.fun_board_repeat_3),
    BOARD_MISS(Res.string.fun_board_miss_1, Res.string.fun_board_miss_2, Res.string.fun_board_miss_3, Res.string.fun_board_miss_4),
    BOARD_MISSION(Res.string.fun_board_mission_1, Res.string.fun_board_mission_2),
    BOARD_END_GREAT(Res.string.fun_board_end_great_1, Res.string.fun_board_end_great_2),
    BOARD_END(Res.string.fun_board_end_1, Res.string.fun_board_end_2);

    fun pick(previous: StringResource?): StringResource {
        val options = lines.filter { it != previous }.ifEmpty { lines.toList() }
        return options[Random.nextInt(options.size)]
    }
}

/** Rising chime pitch for each letter of a combo, capped so it stays pleasant. */
fun comboPitch(combo: Int): Double = 1.0 + .06 * (combo - 1).coerceIn(0, 8)

private val confettiColours = listOf(
    Color(0xFFFFB51B), Color(0xFF09AE67), Color(0xFF12BFEA), Color(0xFFF33D6B), Color(0xFF7B3FE4), Color(0xFFFF7A1A),
)

private class ConfettiPiece(
    val x: Float, val delay: Float, val speed: Float, val sway: Float, val phase: Float,
    val spin: Float, val colour: Color, val width: Float, val height: Float, val round: Boolean,
)

/**
 * Confetti falling from the top each time [trigger] changes (0 shows nothing). It only draws, so taps
 * pass straight through to whatever is underneath.
 */
@Composable
fun Confetti(trigger: Int, reducedMotion: Boolean, modifier: Modifier = Modifier, pieces: Int = 90) {
    if (trigger == 0 || reducedMotion) return
    val t = remember(trigger) { Animatable(0f) }
    val confetti = remember(trigger) {
        val random = Random(trigger * 7919 + 17)
        List(pieces) {
            ConfettiPiece(
                x = random.nextFloat(),
                delay = random.nextFloat() * .35f,
                speed = .75f + random.nextFloat() * .6f,
                sway = 10f + random.nextFloat() * 26f,
                phase = random.nextFloat() * 6.28f,
                spin = (random.nextFloat() - .5f) * 900f,
                colour = confettiColours[random.nextInt(confettiColours.size)],
                width = 5f + random.nextFloat() * 6f,
                height = 9f + random.nextFloat() * 9f,
                round = random.nextInt(4) == 0,
            )
        }
    }
    LaunchedEffect(trigger) { t.animateTo(1f, tween(2600, easing = androidx.compose.animation.core.LinearEasing)) }
    if (t.value >= 1f) return
    androidx.compose.foundation.Canvas(modifier) {
        val time = t.value
        confetti.forEach { piece ->
            val local = ((time - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (local <= 0f) return@forEach
            val y = -30f + local * piece.speed * (size.height + 60f)
            val x = piece.x * size.width + kotlin.math.sin(piece.phase + local * 9f) * piece.sway * density
            val fade = if (local > .8f) (1f - local) / .2f else 1f
            val w = piece.width * density
            val h = piece.height * density
            rotate(piece.spin * local, pivot = androidx.compose.ui.geometry.Offset(x, y)) {
                if (piece.round) {
                    drawCircle(piece.colour.copy(alpha = fade), radius = w * .7f, center = androidx.compose.ui.geometry.Offset(x, y))
                } else {
                    // Flipping like real paper: the width shrinks and grows as it tumbles.
                    val flip = kotlin.math.abs(kotlin.math.cos(piece.phase + local * 12f))
                    drawRect(
                        piece.colour.copy(alpha = fade),
                        topLeft = androidx.compose.ui.geometry.Offset(x - w * flip / 2, y - h / 2),
                        size = androidx.compose.ui.geometry.Size(w * flip.coerceAtLeast(.15f), h),
                    )
                }
            }
        }
    }
}

/**
 * A joke bubble floating over other content (it never moves the layout), popping in for a couple of
 * seconds each time [key] changes.
 */
@Composable
fun FloatingQuip(text: String?, key: Int, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    if (text == null || key == 0) return
    val shown = remember(key) { androidx.compose.runtime.mutableStateOf(true) }
    LaunchedEffect(key) {
        shown.value = true
        delay(2600)
        shown.value = false
    }
    androidx.compose.animation.AnimatedVisibility(
        shown.value,
        modifier,
        enter = if (reducedMotion) fadeIn(tween(0)) else scaleIn(spring(dampingRatio = .45f), initialScale = .6f) + fadeIn(),
        exit = fadeOut(tween(250)),
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 18.dp)
                .background(Color(0xFFEDE7FF), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF7B3FE4).copy(alpha = .25f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center,
        )
    }
}

/** Bounces (scale 1 → 1.25 → 1) whenever [value] changes after the first composition. */
fun Modifier.bumpOn(value: Any, reducedMotion: Boolean): Modifier = composed {
    val scale = remember { Animatable(1f) }
    val first = remember { androidx.compose.runtime.mutableStateOf(true) }
    LaunchedEffect(value) {
        if (first.value) { first.value = false; return@LaunchedEffect }
        if (reducedMotion) return@LaunchedEffect
        scale.snapTo(1.25f)
        scale.animateTo(1f, spring(dampingRatio = .35f, stiffness = Spring.StiffnessMedium))
    }
    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}
