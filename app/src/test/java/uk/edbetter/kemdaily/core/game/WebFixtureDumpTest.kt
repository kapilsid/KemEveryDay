package uk.edbetter.kemdaily.core.game

import org.junit.Test
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog
import java.io.File
import kotlinx.datetime.LocalDate
import uk.edbetter.kemdaily.core.time.*

/**
 * Generator for the browser challenge page's reference data (not a gameplay assertion).
 * Writes the playable catalogue and reference daily boards to build/web-fixtures/. After
 * changing the board rules or the catalogue, run this test, then copy boards.json to
 * web/edbetter.uk/everyday/challenge/engine.fixtures.json and regenerate catalog.js, so that
 * `node web/edbetter.uk/everyday/challenge/engine.test.mjs` keeps passing.
 */
class WebFixtureDumpTest {
    @Test
    fun dump() {
        val out = File("build/web-fixtures").apply { mkdirs() }

        val catalog = SubstanceCatalog.all.map {
            mapOf(
                "id" to it.id,
                "name" to it.displayName,
                "formula" to it.formula,
                "atoms" to it.composition.atoms,
                "playable" to it.isPlayable,
                "ambiguous" to it.isAmbiguous,
            )
        }
        out.resolve("catalog.json").writeText(toJson(catalog))

        val dates = generateSequence(LocalDate.of(2026, 11, 20)) { it.plusDays(1) }
            .takeWhile { !it.isAfter(LocalDate.of(2026, 12, 3)) }
            .map { it.toString() }
            .toList()
        val boards = dates.map { iso ->
            val date = LocalDate.parse(iso)
            val seed = DailySeed.forDate(iso)
            val plan = DailyPlans.forDate(date)
            val engine = GameEngine(seed, GameMode.DAILY, plan)
            val tiles = engine.state.board.map {
                mapOf("symbol" to it.symbol, "special" to it.special?.name, "unlockBy" to it.unlockBy)
            }
            mapOf(
                "date" to iso,
                "seed" to seed.toString(),
                "missionTarget" to engine.state.missionTarget,
                "theme" to plan?.theme?.name,
                "specials" to plan?.specials?.mapKeys { it.key.name },
                "featured" to plan?.featured?.id,
                "reaction" to plan?.reaction?.id,
                "reactionKeys" to plan?.reaction?.keys?.toList(),
                "tiles" to tiles,
            )
        }
        out.resolve("boards.json").writeText(toJson(boards))
        println("Wrote fixtures to ${out.absolutePath}")
    }

    private fun toJson(value: Any?): String = when (value) {
        null -> "null"
        is String -> "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
        is Boolean, is Int, is Long -> value.toString()
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") { toJson(it.key.toString()) + ":" + toJson(it.value) }
        is Iterable<*> -> value.joinToString(",", "[", "]") { toJson(it) }
        else -> toJson(value.toString())
    }
}
