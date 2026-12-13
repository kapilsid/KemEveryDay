package uk.edbetter.kemdaily.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import uk.edbetter.kemdaily.core.game.ChallengeCode
import uk.edbetter.kemdaily.core.game.GameState
import uk.edbetter.kemdaily.platform.PlatformUi
import uk.edbetter.kemdaily.platform.formatLocalized
import uk.edbetter.kemdaily.platform.textNow
import uk.edbetter.kemdaily.resources.*

private const val CARD_WIDTH = 1080
private const val CARD_HEIGHT = 1350
private val THEME_BG = Color(0xFFE8FAFF)
private val NAVY = Color(0xFF082153)
private val GREEN = Color(0xFF09AE67)
private val GOLD = Color(0xFFF2B200)
private val CORAL = Color(0xFFF33D6B)
private val REPEAT = Color(0xFF4FA3F7)
private val UNUSED = Color(0xFFE3EBF1)

/**
 * Shares the finished board as a spoiler-free image: the usual emoji grid becomes a colour grid
 * (green new, blue repeat, grey unused) so friends can see the result without seeing a formula.
 * The message also carries the plain-text summary and the challenge link for apps without images.
 */
fun shareResultCard(
    platform: PlatformUi,
    measurer: TextMeasurer,
    game: GameState,
    sq: SqState?,
    date: LocalDate?,
    code: ChallengeCode,
    viewModel: MainViewModel,
) {
    val text = buildString {
        append(shareSummary(game, sq, date))
        append("\n\n")
        append(textNow(Res.string.share_card_call_to_action))
        append(' ')
        append(code.url)
    }
    val image = renderResultCard(measurer, game, sq, date)
    if (platform.shareImage(image, "kemistri-${code.code}.png", text, textNow(Res.string.share_card_chooser))) {
        viewModel.challengeShared(code)
    }
}

private fun renderResultCard(measurer: TextMeasurer, game: GameState, sq: SqState?, date: LocalDate?): ImageBitmap {
    val image = ImageBitmap(CARD_WIDTH, CARD_HEIGHT)
    CanvasDrawScope().draw(
        // One sp is one pixel, so the card looks the same whatever the phone's text size.
        Density(1f, 1f), LayoutDirection.Ltr, Canvas(image), Size(CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat()),
    ) { drawCard(measurer, game, sq, date) }
    return image
}

private fun DrawScope.drawCard(measurer: TextMeasurer, game: GameState, sq: SqState?, date: LocalDate?) {
    drawRect(THEME_BG)
    // A soft shadow, as a few widening translucent outlines.
    for (spread in 36 downTo 4 step 4) {
        val edge = spread.toFloat()
        drawRoundRect(
            Color(0xFF082153).copy(alpha = .012f), Offset(56f - edge, 78f - edge),
            Size(CARD_WIDTH - 112f + 2 * edge, CARD_HEIGHT - 112f + 2 * edge), CornerRadius(56f + edge),
        )
    }
    drawRoundRect(Color.White, Offset(56f, 56f), Size(CARD_WIDTH - 112f, CARD_HEIGHT - 112f), CornerRadius(56f))

    val left = 132f
    val right = CARD_WIDTH - 132f

    /** Draws one line with its baseline at [baseline], shrunk to fit [maxWidth]; returns its width. */
    fun line(
        text: String, x: Float, baseline: Float, size: Float, color: Color,
        weight: FontWeight = FontWeight.Bold, alpha: Float = 1f, spacing: Float = 0f, maxWidth: Float = right - x,
    ): Float {
        fun measure(pixels: Float) = measurer.measure(
            text, TextStyle(fontSize = pixels.sp, fontWeight = weight, letterSpacing = spacing.em),
            softWrap = false, maxLines = 1, constraints = Constraints(), layoutDirection = LayoutDirection.Ltr, density = this,
        )
        var layout = measure(size)
        if (layout.size.width > maxWidth) layout = measure(size * maxWidth / layout.size.width)
        drawText(layout, color, Offset(x, baseline - layout.firstBaseline), alpha)
        return layout.size.width.toFloat()
    }

    // Brand line, then the date and today's theme (if any).
    line("KEMISTRI EVERYDAY", left, 186f, 40f, GREEN, FontWeight.Black, spacing = .08f)
    val plan = game.plan
    val subtitle = buildString {
        if (plan != null) append(plan.theme.emoji).append(' ').append(textNow(plan.theme.titleRes)).append("  ·  ")
        append(date?.formatLocalized("d MMMM yyyy") ?: "")
    }
    line(subtitle, left, 240f, 34f, NAVY, FontWeight.Normal, alpha = .67f)

    // Score, with the "pts" label placed just after the measured number.
    val scoreWidth = line(game.score.toString(), left, 470f, 210f, NAVY, FontWeight.Black, maxWidth = right - left - 220f)
    line(textNow(Res.string.share_card_points), left + scoreWidth + 20f, 470f, 44f, GREEN)
    line(textNow(Res.string.share_found, game.uniqueDiscoveries.size, game.missionTarget), left, 530f, 38f, NAVY, alpha = .78f)

    // Spoiler-free move grid: one square per move used, then grey for moves left.
    val cells = buildList {
        val seen = mutableSetOf<String>()
        game.discoveryHistory.forEach { add(if (seen.add(it)) GREEN else REPEAT) }
        repeat(game.movesRemaining.coerceAtLeast(0)) { add(UNUSED) }
    }
    val size = 78f
    val gap = 16f
    val columns = 5
    val gridLeft = (CARD_WIDTH - (columns * size + (columns - 1) * gap)) / 2f
    cells.forEachIndexed { index, color ->
        val at = Offset(gridLeft + index % columns * (size + gap), 650f + index / columns * (size + gap))
        drawRoundRect(color, at, Size(size, size), CornerRadius(18f))
    }

    // Rank, when available.
    sq?.let {
        line("${it.rank.emoji} ${textNow(it.rank.titleRes)}", left, 1080f, 40f, GOLD, FontWeight.Black)
        line(textNow(Res.string.sq_short, it.sq), left, 1122f, 34f, NAVY, alpha = .63f)
    }

    // Challenge call to action.
    line(textNow(Res.string.share_card_beat_me), left, 1208f, 40f, CORAL, FontWeight.Black)
    line(ChallengeCode.WEB_URL.trimEnd('?', 'c', '='), left, 1254f, 32f, NAVY, alpha = .59f)
}
