package uk.edbetter.kemdaily.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import uk.edbetter.kemdaily.R
import uk.edbetter.kemdaily.core.game.ChallengeCode
import uk.edbetter.kemdaily.core.game.GameState
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val CARD_WIDTH = 1080
private const val CARD_HEIGHT = 1350
private const val THEME_BG = 0xFFE8FAFF.toInt()
private const val NAVY = 0xFF082153.toInt()
private const val GREEN = 0xFF09AE67.toInt()
private const val GOLD = 0xFFF2B200.toInt()
private const val CORAL = 0xFFF33D6B.toInt()
private const val REPEAT = 0xFF4FA3F7.toInt()
private const val UNUSED = 0xFFE3EBF1.toInt()

/**
 * Shares the finished board as a spoiler-free image: the usual emoji grid becomes a colour grid
 * (green new, blue repeat, grey unused) so friends can see the result without seeing a formula.
 * The message also carries the plain-text summary and the challenge link for apps without images.
 */
fun shareResultCard(
    context: Context,
    game: GameState,
    sq: SqState?,
    date: LocalDate?,
    code: ChallengeCode,
    viewModel: MainViewModel,
) {
    val bitmap = renderResultCard(context, game, sq, date)
    val directory = File(context.cacheDir, "share").apply { mkdirs() }
    directory.listFiles()?.forEach { it.delete() }
    val file = File(directory, "kemistri-${code.code}.png")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val text = buildString {
        append(shareSummary(context, game, sq, date))
        append("\n\n")
        append(context.getString(R.string.share_card_call_to_action))
        append(' ')
        append(code.url)
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, text)
        clipData = ClipData.newRawUri("result", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching {
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_card_chooser)))
        viewModel.challengeShared(code)
    }
}

private fun renderResultCard(context: Context, game: GameState, sq: SqState?, date: LocalDate?): Bitmap {
    val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    canvas.drawColor(THEME_BG)
    val card = RectF(56f, 56f, CARD_WIDTH - 56f, CARD_HEIGHT - 56f)
    paint.color = Color.WHITE
    paint.setShadowLayer(48f, 0f, 22f, 0x33082153)
    canvas.drawRoundRect(card, 56f, 56f, paint)
    paint.clearShadowLayer()

    val left = 132f
    val right = CARD_WIDTH - 132f

    // Brand line.
    paint.color = GREEN
    paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
    paint.textSize = 40f
    paint.letterSpacing = 0.08f
    canvas.drawText("KEMISTRI EVERYDAY", left, 186f, paint)
    paint.letterSpacing = 0f

    // Date and today's theme (if any).
    paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    paint.color = NAVY
    paint.alpha = 170
    paint.textSize = 34f
    val plan = game.plan
    val subtitle = buildString {
        if (plan != null) {
            append(plan.theme.emoji).append(' ').append(context.getString(plan.theme.titleRes)).append("  ·  ")
        }
        append(date?.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault())) ?: "")
    }
    canvas.drawText(subtitle, left, 240f, paint)
    paint.alpha = 255

    // Score, with the "pts" label placed just after the measured number.
    val scoreText = game.score.toString()
    paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
    paint.color = NAVY
    paint.textSize = 210f
    val maxScoreWidth = right - left - 220f
    if (paint.measureText(scoreText) > maxScoreWidth) {
        paint.textSize = 210f * maxScoreWidth / paint.measureText(scoreText)
    }
    val scoreWidth = paint.measureText(scoreText)
    canvas.drawText(scoreText, left, 470f, paint)
    paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    paint.textSize = 44f
    paint.color = GREEN
    canvas.drawText(context.getString(R.string.share_card_points), left + scoreWidth + 20f, 470f, paint)

    paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    paint.textSize = 38f
    paint.color = NAVY
    paint.alpha = 200
    canvas.drawText(
        context.getString(R.string.share_found, game.uniqueDiscoveries.size, game.missionTarget),
        left, 530f, paint,
    )
    paint.alpha = 255

    // Spoiler-free move grid: one square per move used, then grey for moves left.
    val cells = buildList {
        val seen = mutableSetOf<String>()
        game.discoveryHistory.forEach { add(if (seen.add(it)) GREEN else REPEAT) }
        repeat(game.movesRemaining.coerceAtLeast(0)) { add(UNUSED) }
    }
    val size = 78f
    val gap = 16f
    val columns = 5
    val gridWidth = columns * size + (columns - 1) * gap
    var x = (CARD_WIDTH - gridWidth) / 2f
    var y = 650f
    cells.forEachIndexed { index, color ->
        if (index > 0 && index % columns == 0) {
            y += size + gap
            x = (CARD_WIDTH - gridWidth) / 2f
        }
        paint.color = color
        canvas.drawRoundRect(RectF(x, y, x + size, y + size), 18f, 18f, paint)
        x += size + gap
    }

    // Rank, when available.
    sq?.let {
        paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        paint.textSize = 40f
        paint.color = GOLD
        canvas.drawText("${it.rank.emoji} ${context.getString(it.rank.titleRes)}", left, 1080f, paint)
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        paint.textSize = 34f
        paint.color = NAVY
        paint.alpha = 160
        canvas.drawText(context.getString(R.string.sq_short, it.sq), left, 1122f, paint)
        paint.alpha = 255
    }

    // Challenge call to action.
    paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
    paint.textSize = 40f
    paint.color = CORAL
    canvas.drawText(context.getString(R.string.share_card_beat_me), left, 1208f, paint)
    paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    paint.textSize = 32f
    paint.color = NAVY
    paint.alpha = 150
    canvas.drawText(ChallengeCode.WEB_URL.trimEnd('?', 'c', '='), left, 1254f, paint)
    paint.alpha = 255

    return bitmap
}
