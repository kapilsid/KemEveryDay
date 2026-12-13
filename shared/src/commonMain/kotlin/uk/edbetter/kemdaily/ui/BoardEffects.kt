package uk.edbetter.kemdaily.ui

import org.jetbrains.compose.resources.StringResource
import uk.edbetter.kemdaily.platform.textNow
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import uk.edbetter.kemdaily.resources.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin
import uk.edbetter.kemdaily.core.game.BOARD_SIZE
import uk.edbetter.kemdaily.core.game.BurstEffect
import uk.edbetter.kemdaily.core.game.COMBUSTION_BONUS
import uk.edbetter.kemdaily.core.game.Cell
import uk.edbetter.kemdaily.core.game.GameState

/**
 * Flame-test colours: metals burst in the colour they really give a flame (sodium yellow-orange,
 * potassium lilac, lithium crimson, calcium orange-red, magnesium a white flash). Non-metals use
 * their tile colour.
 */
val flameColours = mapOf(
    "Na" to Color(0xFFFFB000), "K" to Color(0xFFC08CFF), "Li" to Color(0xFFE0115F),
    "Ca" to Color(0xFFFF5A1F), "Mg" to Color(0xFFBFD9FF),
    "H" to Color(0xFF6DBEFF), "O" to Color(0xFFFF6B88), "C" to Color(0xFF6B6B6B), "N" to Color(0xFF9C8CFF),
    "Cl" to Color(0xFF9BD45A), "S" to Color(0xFFE8C400), "F" to Color(0xFF4FCFC0),
)

@Stable
class BoardEffects {
    var progress by mutableFloatStateOf(1f)
    var shake by mutableFloatStateOf(0f)
    var pulse by mutableFloatStateOf(0f)
    var bursts by mutableStateOf<List<BurstEffect>>(emptyList())
    var points by mutableStateOf<String?>(null)
    /** A big word of praise for a great move, popping up in the middle of the board. */
    var praise by mutableStateOf<String?>(null)
    var praiseColour by mutableStateOf(Color(0xFFFFB51B))
}

@Composable
fun rememberBoardEffects(game: GameState, reducedMotion: Boolean): BoardEffects {
    val effects = remember { BoardEffects() }
    val latest = game.bursts.maxOfOrNull { it.sequence }
    LaunchedEffect(latest) {
        if (latest == null || reducedMotion) return@LaunchedEffect
        effects.bursts = game.bursts
        val discovery = game.lastDiscovery
        effects.points = when {
            game.bursts.any { it.kind == BurstEffect.Kind.FIRE } -> "+$COMBUSTION_BONUS 🔥"
            discovery != null -> "+${discovery.score.awarded}"
            else -> null
        }
        val kinds = game.bursts.map { it.kind }.toSet()
        // Praise for the best moves, biggest first.
        val praise: Pair<StringResource, Color>? = when {
            BurstEffect.Kind.FIRE in kinds -> Res.string.praise_combustion to Color(0xFFFF7A1A)
            discovery?.completedReaction != null -> Res.string.praise_reaction to Color(0xFFFF7A1A)
            BurstEffect.Kind.CHAIN in kinds -> Res.string.praise_chain to Color(0xFF2E9BEA)
            discovery?.score?.golden == true -> Res.string.praise_golden to Color(0xFFE2A400)
            (discovery?.score?.featured ?: 0) > 0 -> Res.string.praise_case to Color(0xFF7B3FE4)
            (discovery?.score?.atoms ?: 0) >= 6 -> Res.string.praise_explosive to Color(0xFFF33D6B)
            discovery?.isFirst == true && game.consecutiveUnique >= 4 -> Res.string.praise_elementary to Color(0xFF7B3FE4)
            discovery?.isFirst == true && game.consecutiveUnique == 3 -> Res.string.praise_brilliant to Color(0xFF09AE67)
            discovery?.isFirst == true && game.consecutiveUnique == 2 -> Res.string.praise_nice to Color(0xFF2E9BEA)
            else -> null
        }
        effects.praise = praise?.let { textNow(it.first) }
        effects.praiseColour = praise?.second ?: Color(0xFFFFB51B)
        val progress = Animatable(0f)
        // A shake for big molecules (six or more atoms), fires and chain reactions.
        val big = (discovery?.score?.atoms ?: 0) >= 6 || BurstEffect.Kind.FIRE in kinds || BurstEffect.Kind.CHAIN in kinds
        progress.animateTo(1f, tween(1000, easing = LinearEasing)) {
            effects.progress = value
            effects.shake = if (big && value < .3f) sin(value * 70f) * 14f * (1f - value / .3f) else 0f
        }
        effects.shake = 0f
        effects.bursts = emptyList()
        effects.points = null
        effects.praise = null
    }
    // The bond lines of the current selection glow gently.
    LaunchedEffect(game.selection.isNotEmpty(), reducedMotion) {
        if (game.selection.isEmpty() || reducedMotion) { effects.pulse = 0f; return@LaunchedEffect }
        val pulse = Animatable(0f)
        while (true) {
            pulse.animateTo(1f, tween(700)) { effects.pulse = value }
            pulse.animateTo(0f, tween(700)) { effects.pulse = value }
        }
    }
    return effects
}

/** Draws over the 5 × 5 tiles; [gap] is the space between tiles. */
fun DrawScope.drawBoardEffects(game: GameState, effects: BoardEffects, gap: Float, measurer: TextMeasurer) {
    val cell = (size.width - gap * (BOARD_SIZE - 1)) / BOARD_SIZE
    fun centre(index: Int): Offset {
        val c = Cell.fromIndex(index)
        return Offset(c.column * (cell + gap) + cell / 2, c.row * (cell + gap) + cell / 2)
    }
    // Bonds between the selected atoms, like a molecular model.
    val path = game.selection.map { centre(it.index) }
    path.zipWithNext().forEach { (a, b) ->
        drawLine(Color(0xFF09AE67).copy(alpha = .25f + .2f * effects.pulse), a, b, strokeWidth = cell * .32f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = .9f), a, b, strokeWidth = cell * .08f, cap = StrokeCap.Round)
    }
    val t = effects.progress
    if (t >= 1f || effects.bursts.isEmpty()) return
    // The burst itself is quick (first 70%); praise and points linger a little longer.
    val b = (t / .7f).coerceIn(0f, 1f)
    effects.bursts.forEach { burst ->
        burst.cells.forEachIndexed { n, (index, symbol) ->
            val origin = centre(index)
            val colour = when (burst.kind) {
                BurstEffect.Kind.FIRE -> if (n % 2 == 0) Color(0xFFFF7A1A) else Color(0xFFFFC233)
                BurstEffect.Kind.PRECIPITATE -> Color(0xFFB8C2CE)
                BurstEffect.Kind.DRIFT -> Color(0xFFFF6F3C)
                BurstEffect.Kind.CHAIN -> Color(0xFF6DBEFF)
                BurstEffect.Kind.DISCOVERY -> flameColours[symbol] ?: Color(0xFFFFB51B)
            }
            if (b < 1f) {
                // A bright flash and a shock-wave ring where the tile was.
                drawCircle(Color.White.copy(alpha = (1f - b * 3f).coerceIn(0f, .9f)), radius = cell * .55f, center = origin)
                drawCircle(colour.copy(alpha = (1f - b * 1.6f).coerceIn(0f, .6f)), radius = cell * (.3f + .5f * b), center = origin)
                drawCircle(
                    colour.copy(alpha = (1f - b).coerceIn(0f, 1f)), radius = cell * (.35f + 1.1f * b), center = origin,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = cell * .09f * (1f - b)),
                )
                // Sparks fly out and fall (or rise, for gases and flames).
                repeat(16) { spark ->
                    val angle = (spark * 22.5 + index * 13 + n * 7) * (kotlin.math.PI / 180)
                    val speed = .7f + (spark % 4) * .25f
                    val reach = cell * (.25f + 1.25f * b * speed)
                    val fall = when (burst.kind) {
                        BurstEffect.Kind.DRIFT, BurstEffect.Kind.FIRE -> -cell * 1.3f * b
                        else -> cell * 1.1f * b * b
                    }
                    val point = origin + Offset((cos(angle) * reach).toFloat(), (sin(angle) * reach).toFloat() + fall)
                    val size = cell * (if (spark % 3 == 0) .11f else .07f) * (1f - b * .6f)
                    val alpha = (1f - b).coerceIn(0f, 1f)
                    if (spark % 3 == 0) {
                        // Every third spark is a little four-pointed star.
                        drawLine(colour.copy(alpha = alpha), point - Offset(size * 1.6f, 0f), point + Offset(size * 1.6f, 0f), strokeWidth = size * .7f, cap = StrokeCap.Round)
                        drawLine(colour.copy(alpha = alpha), point - Offset(0f, size * 1.6f), point + Offset(0f, size * 1.6f), strokeWidth = size * .7f, cap = StrokeCap.Round)
                    } else {
                        drawCircle(colour.copy(alpha = alpha), radius = size, center = point)
                    }
                }
            }
        }
    }
    val cells = effects.bursts.firstOrNull()?.cells.orEmpty()
    if (cells.isEmpty()) return
    val middle = cells.map { centre(it.first) }.let { list -> Offset(list.map { it.x }.average().toFloat(), list.map { it.y }.average().toFloat()) }
    // Points float up from the middle of the molecule.
    effects.points?.let { label ->
        val text = measurer.measure(label, boardText(cell * .62f, this))
        drawText(
            text, Color(0xFF082153), centredOn(text, middle.x, middle.y - cell * 1.2f * t),
            alpha = (1.3f - t).coerceIn(0f, 1f), shadow = Shadow(Color.White, Offset(0f, 2f), 10f),
        )
    }
    // Praise pops up big in the middle of the board, overshoots, settles, then fades.
    effects.praise?.let { word ->
        val pop = when {
            t < .18f -> .3f + (t / .18f) * 1.0f
            t < .3f -> 1.3f - ((t - .18f) / .12f) * .3f
            else -> 1f
        }
        val alpha = if (t < .75f) 1f else ((1f - t) / .25f).coerceIn(0f, 1f)
        val size = cell * .95f * pop
        val text = measurer.measure(word, boardText(size, this), softWrap = false, maxLines = 1)
        val at = centredOn(text, this.size.width / 2, this.size.height / 2 + size / 3 - cell * .25f * t)
        drawText(
            text, Color.White, at, alpha = alpha, shadow = Shadow(Color(0x66000000), Offset(0f, 4f), 14f),
            drawStyle = Stroke(width = size * .14f, join = StrokeJoin.Round),
        )
        drawText(text, effects.praiseColour, at, alpha = alpha, shadow = Shadow.None, drawStyle = Fill)
    }
}

private fun boardText(pixels: Float, density: Density) =
    TextStyle(fontSize = with(density) { pixels.toSp() }, fontWeight = FontWeight.Bold)

/** Top-left corner that centres [text] on [x] with its baseline at [baseline]. */
private fun centredOn(text: TextLayoutResult, x: Float, baseline: Float) =
    Offset(x - text.size.width / 2f, baseline - text.firstBaseline)
