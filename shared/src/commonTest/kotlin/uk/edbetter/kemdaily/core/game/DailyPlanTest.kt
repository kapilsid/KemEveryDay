package uk.edbetter.kemdaily.core.game

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog

class DailyPlanTest {
    private val launch = DailyPlans.LAUNCH_DATE
    private val themedDates = (0L until 70L).map { launch.plusDays(it) }

    private fun themedEngine(date: LocalDate) =
        GameEngine(DailySeed.forDate(date.toString()), GameMode.DAILY, DailyPlans.forDate(date))

    /** Boards captured from the app before themes existed; past Daily boards and challenges must not change. */
    @Test fun classicBoardsAreUnchangedBeforeLaunch() {
        val snapshots = mapOf(
            "2026-11-10" to Triple("Mg,O,F,C,N,H,H,H,H,N,O,Na,F,N,H,O,Cl,H,N,H,O,H,O,S,H", "H,H,F,C,N,Mg,O,H,H,N,O,Na,F,N,H,O,Cl,H,N,H,O,H,O,S,H", 20),
            "2026-11-11" to Triple("H,O,Ca,Mg,O,C,O,H,Ca,Li,H,O,C,H,H,H,O,Mg,S,H,H,O,Cl,H,H", "H,O,O,H,O,C,O,Ca,Mg,Li,H,O,C,Ca,H,H,O,Mg,S,H,H,O,Cl,H,H", 20),
            "2026-01-01" to Triple("C,H,N,H,Na,C,F,H,H,H,Mg,Mg,S,N,N,K,H,H,O,C,O,H,O,K,N", "C,O,O,H,Na,C,F,N,H,H,Mg,Mg,S,N,N,K,H,H,O,C,O,H,O,K,N", 20),
        )
        snapshots.forEach { (date, expected) ->
            val plan = DailyPlans.forDate(LocalDate.parse(date))
            assertNull(plan)
            val engine = GameEngine(DailySeed.forDate(date), GameMode.DAILY, plan)
            assertEquals(expected.first, engine.state.board.joinToString(",") { it.symbol })
            PathFinder.firstKnownPath(engine.state.board)!!.forEach { engine.select(it) }
            engine.submit()
            assertEquals(expected.second, engine.state.board.joinToString(",") { it.symbol })
            assertEquals(expected.third, engine.state.score)
            assertTrue(engine.state.board.all { it.special == null })
        }
    }

    @Test fun everyPlanUsesRealPlayableSubstances() {
        DayTheme.entries.forEach { theme ->
            theme.featuredPool.forEach { assertTrue(SubstanceCatalog.byId(it)!!.isPlayable, it) }
            theme.reactionIds.forEach { id ->
                val reaction = Reactions.byId(id)
                assertTrue(reaction.first.isPlayable && reaction.second.isPlayable, id)
            }
        }
        Reactions.all.forEach { assertNotNull(it.first); assertNotNull(it.second) }
    }

    @Test fun plansFollowTheWeekday() {
        themedDates.forEach { date ->
            val plan = DailyPlans.forDate(date)!!
            assertEquals(plan, DailyPlans.forDate(date))
            if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                assertEquals(DayTheme.RARE_SUNDAY, plan.theme)
                assertEquals(MISSION_TARGET + 2, plan.missionTarget)
            }
            if (date.dayOfWeek == DayOfWeek.FRIDAY) assertEquals(DayTheme.ORGANIC, plan.theme)
            assertTrue((plan.specials[TileSpecial.GOLDEN] ?: 0) <= MAX_GOLDEN_TILES)
            assertTrue(plan.specials.keys.size <= 3)
            assertTrue((plan.specials[TileSpecial.CHAIN] ?: 0) <= 1)
        }
    }

    @Test fun themedBoardsAreIdenticalForEveryone() {
        themedDates.take(14).forEach { date ->
            assertEquals(themedEngine(date).state.board, themedEngine(date).state.board)
        }
    }

    @Test fun featuredAndReactionMoleculesCanBeFoundOnTheStartingBoard() {
        themedDates.forEach { date ->
            val engine = themedEngine(date)
            val plan = engine.state.plan!!
            plan.targets.forEach { target ->
                assertNotNull(PathFinder.find(engine.state.board, target.composition), "$date ${target.id}")
            }
        }
    }

    @Test fun specialTilesArePlacedAndLocksCanBeOpened() {
        themedDates.forEach { date ->
            val engine = themedEngine(date)
            val board = engine.state.board
            val plan = engine.state.plan!!
            plan.specials.filterKeys { it != TileSpecial.LOCKED }.forEach { (special, count) ->
                assertEquals(count, board.count { it.special == special }, "$date $special")
            }
            board.filter { it.isLocked }.forEach { locked ->
                val needed = SubstanceCatalog.byId(locked.unlockBy!!)!!
                assertNotNull(PathFinder.find(board, needed.composition))
            }
            assertTrue(board.count { it.special != null } >= 1)
        }
    }

    @Test fun lockedTilesCannotBeSelectedAndOpenOnTheirSubstance() {
        val date = themedDates.first { d -> themedEngine(d).state.board.any { it.isLocked } }
        val engine = themedEngine(date)
        val lockedIndex = engine.state.board.indexOfFirst { it.isLocked }
        val needed = SubstanceCatalog.byId(engine.state.board[lockedIndex].unlockBy!!)!!
        engine.select(Cell.fromIndex(lockedIndex))
        assertTrue(engine.state.selection.isEmpty())
        assertTrue(engine.state.message!!.startsWith(GameEngine.LOCKED_PREFIX))
        PathFinder.find(engine.state.board, needed.composition)!!.forEach { engine.select(it) }
        engine.submit()
        assertTrue(engine.state.board.none { it.isLocked })
        assertEquals(1, engine.state.lastDiscovery!!.unlocked)
    }

    @Test fun mysteryTilesRevealWhenSelected() {
        val date = themedDates.first { it.dayOfWeek == DayOfWeek.MONDAY }
        val engine = themedEngine(date)
        val index = engine.state.board.indexOfFirst { it.special == TileSpecial.MYSTERY }
        val tile = engine.state.board[index]
        assertTrue(tile.isHiddenMystery)
        engine.select(Cell.fromIndex(index))
        // Selecting asks for the element first; the tile is not selected yet.
        assertEquals(Cell.fromIndex(index), engine.state.pendingMystery)
        assertTrue(engine.state.selection.isEmpty())
        assertTrue(engine.answerMystery(tile.symbol))
        assertFalse(engine.state.board[index].isHiddenMystery)
        engine.select(Cell.fromIndex(index))
        assertEquals(listOf(Cell.fromIndex(index)), engine.state.selection)
    }

    @Test fun goldenDoublesFirstFindsAndBonusesAreAdded() {
        val water = SubstanceCatalog.byId("water")!!
        val plain = GameEngine.score(water, first = true, previousStreak = 0)
        val golden = GameEngine.score(water, first = true, previousStreak = 0, golden = true, featuredBonus = FEATURED_BONUS, reactionBonus = REACTION_BONUS)
        assertEquals(plain.awarded * 2 + FEATURED_BONUS + REACTION_BONUS, golden.awarded)
        val repeat = GameEngine.score(water, first = false, previousStreak = 0, golden = true)
        assertEquals(GameEngine.score(water, first = false, previousStreak = 0).awarded, repeat.awarded)
        assertFalse(repeat.golden)
    }

    @Test fun findingBothReactionSubstancesCompletesThePair() {
        themedDates.take(14).forEach { date ->
            val engine = themedEngine(date)
            val reaction = engine.state.plan!!.reaction
            var completed: Reaction? = null
            var bonus = 0
            listOf(reaction.first, reaction.second).distinctBy { it.composition.key }.forEach { substance ->
                val path = PathFinder.find(engine.state.board, substance.composition) ?: return@forEach
                path.forEach { engine.select(it) }
                engine.submit()
                engine.state.lastDiscovery?.let { if (it.completedReaction != null) { completed = it.completedReaction; bonus = it.score.reaction } }
                engine.dismissDiscovery()
            }
            if (engine.state.reactionComplete) {
                assertEquals(reaction, completed)
                assertEquals(REACTION_BONUS, bonus)
            }
        }
    }

    @Test fun stuckPlayersGetAFreeHintAfterThreeMisses() {
        val engine = GameEngine(DailySeed.forDate("2026-11-10"), GameMode.DAILY)
        fun miss() {
            // Two neighbouring cells that make no known substance.
            val pair = (0 until BOARD_CELLS).map(Cell::fromIndex).flatMap { a ->
                (0 until BOARD_CELLS).map(Cell::fromIndex).filter { it.adjacentTo(a) }.map { a to it }
            }.first { (a, b) ->
                val symbols = listOf(engine.state.board[a.index].symbol, engine.state.board[b.index].symbol)
                SubstanceCatalog.recognize(symbols) is uk.edbetter.kemdaily.core.chemistry.Recognition.NotYetRecognized
            }
            engine.select(pair.first); engine.select(pair.second); engine.submit()
        }
        repeat(FREE_HINT_AFTER - 1) { miss() }
        assertTrue(engine.state.hintedCells.isEmpty())
        miss()
        assertTrue(engine.state.hintedCells.isNotEmpty())
        assertEquals(GameEngine.MSG_FREE_HINT, engine.state.message)
        assertEquals(0, engine.state.hintsUsed)
        assertEquals(STARTING_MOVES, engine.state.movesRemaining)
    }

    /** A board of lithium (which makes nothing on its own) with the given tiles placed by index. */
    private fun boardWith(vararg tiles: Pair<Int, AtomTile>): GameEngine {
        val engine = GameEngine(1L, GameMode.STANDARD, DailyPlans.forSeed(1L))
        val board = MutableList(BOARD_CELLS) { AtomTile(1000L + it, "Li") }
        tiles.forEach { (index, tile) -> board[index] = tile }
        engine.restore(engine.state.copy(board = board))
        return engine
    }

    @Test fun wednesdayHasTwoPlatinumCatalysts() {
        val date = themedDates.first { it.dayOfWeek == DayOfWeek.WEDNESDAY }
        val catalysts = themedEngine(date).state.board.filter { it.isCatalyst }
        assertEquals(2, catalysts.size)
        assertTrue(catalysts.all { it.symbol == CATALYST_SYMBOL })
    }

    @Test fun catalystsLinkAtomsAndAreNotUsedUp() {
        val catalyst = AtomTile(7L, CATALYST_SYMBOL, TileSpecial.CATALYST)
        val engine = boardWith(0 to AtomTile(1L, "H"), 1 to catalyst, 2 to AtomTile(2L, "Cl"))
        listOf(0, 1, 2).forEach { engine.select(Cell.fromIndex(it)) }
        val result = engine.submit()
        assertTrue(result is SubmitResult.Accepted)
        assertEquals("hydrogen_chloride", (result as SubmitResult.Accepted).discovery.substance.id)
        assertTrue(engine.state.board.any { it.id == 7L && it.isCatalyst })
        assertTrue(result.discovery.score.atoms == 2)
    }

    @Test fun aCatalystAloneWithOneAtomIsNotADiscovery() {
        val engine = boardWith(0 to AtomTile(1L, "H"), 1 to AtomTile(7L, CATALYST_SYMBOL, TileSpecial.CATALYST))
        listOf(0, 1).forEach { engine.select(Cell.fromIndex(it)) }
        assertTrue(engine.submit() is SubmitResult.TooShort)
    }

    @Test fun nearMissesGetCoaching() {
        // C and five H in a chain: CH₅ is one hydrogen too many for methane.
        val engine = boardWith(
            0 to AtomTile(1L, "C"), 1 to AtomTile(2L, "H"), 2 to AtomTile(3L, "H"),
            3 to AtomTile(4L, "H"), 4 to AtomTile(5L, "H"), 9 to AtomTile(6L, "H"),
        )
        listOf(0, 1, 2, 3, 4, 9).forEach { engine.select(Cell.fromIndex(it)) }
        engine.submit()
        assertEquals(GameEngine.COACH_PREFIX + "CH5|methane", engine.state.message)
    }

    @Test fun chainReactionPairsUpHydrogenInWaves() {
        val engine = boardWith(
            0 to AtomTile(1L, "H", TileSpecial.CHAIN), 1 to AtomTile(2L, "Cl"),
            10 to AtomTile(3L, "H"), 11 to AtomTile(4L, "H"), 20 to AtomTile(5L, "H"), 21 to AtomTile(6L, "H"),
        )
        engine.select(Cell.fromIndex(0)); engine.select(Cell.fromIndex(1))
        val discovery = (engine.submit() as SubmitResult.Accepted).discovery
        assertTrue(discovery.chainPairs in 2..CHAIN_MAX_PAIRS)
        assertEquals(discovery.chainPairs * CHAIN_PAIR_BONUS, discovery.score.chain)
        assertTrue(engine.state.message!!.startsWith(GameEngine.CHAIN_PREFIX))
        assertTrue(engine.state.bursts.any { it.kind == BurstEffect.Kind.CHAIN })
    }

    @Test fun fuelsBurnOnceWithEnoughOxygen() {
        val engine = boardWith(*(5..9).map { it to AtomTile(100L + it, "O") }.toTypedArray())
        engine.restore(engine.state.copy(uniqueDiscoveries = setOf("methane")))
        assertEquals("methane", engine.state.burnableFuel!!.substanceId)
        val before = engine.state.score
        engine.burn()
        assertEquals(before + COMBUSTION_BONUS, engine.state.score)
        assertEquals(4, engine.state.lastBurn!!.oxygenUsed)
        assertTrue(engine.state.burnUsed)
        assertNull(engine.state.burnableFuel)
        engine.burn()
        assertEquals(before + COMBUSTION_BONUS, engine.state.score)
    }

    @Test fun noFireWithoutEnoughOxygen() {
        val engine = boardWith(5 to AtomTile(100L, "O"))
        engine.restore(engine.state.copy(uniqueDiscoveries = setOf("methane")))
        assertNull(engine.state.burnableFuel)
    }

    @Test fun nobleGasesCannotBeSelectedAndDriftAwayFromUsedNeighbours() {
        val engine = boardWith(0 to AtomTile(1L, "H"), 1 to AtomTile(2L, "Cl"), 2 to AtomTile(3L, "Ne", TileSpecial.NOBLE))
        engine.select(Cell.fromIndex(2))
        assertEquals(GameEngine.NOBLE_PREFIX + "Ne", engine.state.message)
        assertTrue(engine.state.selection.isEmpty())
        engine.select(Cell.fromIndex(0)); engine.select(Cell.fromIndex(1))
        engine.submit()
        assertTrue(engine.state.board.none { it.id == 3L })
        assertTrue(engine.state.bursts.any { it.kind == BurstEffect.Kind.DRIFT })
    }

    @Test fun solidProductsPrecipitate() {
        assertTrue(Reactions.byId("limewater").precipitate)
        assertFalse(Reactions.byId("water_synthesis").precipitate)
    }

    @Test fun fuelEquationsUseRealFuels() {
        Fuels.all.forEach { assertTrue(Fuels.substance(it).isPlayable, it.substanceId) }
    }

    @Test fun practiceBoardsGetAThemeFromTheirSeed() {
        val plan = DailyPlans.forSeed(42L)
        assertEquals(plan, DailyPlans.forSeed(42L))
        val engine = GameEngine(42L, GameMode.STANDARD, plan)
        assertTrue(engine.state.board.any { it.special != null })
    }

    @Test fun weeklyGoalsRotateAndCountDistinctMatches() {
        val week = WeeklyGoal.weekStart(LocalDate.of(2026, 11, 26))
        assertEquals(DayOfWeek.MONDAY, week.dayOfWeek)
        assertEquals(WeeklyGoal.forWeek(week), WeeklyGoal.forWeek(week.plusDays(6)))
        assertEquals(WeeklyGoal.entries.toSet(), (0L until 5L).map { WeeklyGoal.forWeek(week.plusDays(7L * it)) }.toSet())
        assertEquals(2, WeeklyGoal.ACIDS.progress(listOf("nitric_acid", "sulfuric_acid", "water", "nitric_acid")))
        assertTrue(WeeklyGoal.BASES.matches(SubstanceCatalog.byId("ammonia")!!))
        assertTrue(WeeklyGoal.BASES.matches(SubstanceCatalog.byId("lithium_hydroxide")!!))
        listOf("hydrogen_chloride", "hydrogen_fluoride", "hydrogen_sulfide", "hydrogen_cyanide").forEach {
            assertTrue(WeeklyGoal.ACIDS.matches(SubstanceCatalog.byId(it)!!), it)
        }
        assertFalse(WeeklyGoal.OXIDES.matches(SubstanceCatalog.byId("sodium_hydroxide")!!))
        assertTrue(WeeklyGoal.OXIDES.matches(SubstanceCatalog.byId("carbon_dioxide")!!))
        WeeklyGoal.entries.forEach { goal ->
            val available = DiscoveryBook.entries.count(goal::matches)
            assertTrue(available >= goal.target + 2, "$goal has $available")
        }
    }
}
