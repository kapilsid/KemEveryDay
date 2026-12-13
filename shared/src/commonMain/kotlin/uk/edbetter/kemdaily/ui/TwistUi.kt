package uk.edbetter.kemdaily.ui

import org.jetbrains.compose.resources.StringResource
import uk.edbetter.kemdaily.platform.textNow
import uk.edbetter.kemdaily.resources.*
import uk.edbetter.kemdaily.core.time.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCategory
import uk.edbetter.kemdaily.core.game.DailyPlan
import uk.edbetter.kemdaily.core.game.DayTheme
import uk.edbetter.kemdaily.core.game.DiscoveryBook
import uk.edbetter.kemdaily.core.game.FEATURED_BONUS
import uk.edbetter.kemdaily.core.game.GameState
import uk.edbetter.kemdaily.core.game.REACTION_BONUS
import uk.edbetter.kemdaily.core.game.Reaction
import uk.edbetter.kemdaily.core.game.TileSpecial
import uk.edbetter.kemdaily.core.game.WeeklyGoal
import uk.edbetter.kemdaily.core.game.ScienceQuotient
import uk.edbetter.kemdaily.core.game.ScienceRank
import uk.edbetter.kemdaily.core.game.Riddles
import uk.edbetter.kemdaily.core.game.ElementClues
import uk.edbetter.kemdaily.core.game.AtomTile
import uk.edbetter.kemdaily.ui.theme.Coral
import uk.edbetter.kemdaily.ui.theme.Gold
import uk.edbetter.kemdaily.ui.theme.Green
import uk.edbetter.kemdaily.ui.theme.Navy

internal val MysteryPurple = Color(0xFF7B3FE4)
internal val CatalystOrange = Color(0xFFFF7A1A)
internal val LockGrey = Color(0xFF8A94A6)

val DayTheme.emoji: String
    get() = when (this) {
        DayTheme.AIR_AND_WATER -> "💨"
        DayTheme.SALT -> "🧂"
        DayTheme.ACID -> "🍋"
        DayTheme.BASE -> "🧼"
        DayTheme.ORGANIC -> "🌿"
        DayTheme.MIXED -> "🎲"
        DayTheme.RARE_SUNDAY -> "🏆"
    }

val DayTheme.accent: Color
    get() = when (this) {
        DayTheme.AIR_AND_WATER -> Color(0xFF2E9BEA)
        DayTheme.SALT -> Color(0xFF5A6FE0)
        DayTheme.ACID -> Color(0xFFE0A100)
        DayTheme.BASE -> Color(0xFF2BB3A3)
        DayTheme.ORGANIC -> Green
        DayTheme.MIXED -> MysteryPurple
        DayTheme.RARE_SUNDAY -> Coral
    }

@Composable
fun DayTheme.title(): String = stringResource(titleRes)

val DayTheme.titleRes: StringResource
    get() = when (this) {
        DayTheme.AIR_AND_WATER -> Res.string.theme_air_water
        DayTheme.SALT -> Res.string.theme_salt
        DayTheme.ACID -> Res.string.theme_acid
        DayTheme.BASE -> Res.string.theme_base
        DayTheme.ORGANIC -> Res.string.theme_organic
        DayTheme.MIXED -> Res.string.theme_mixed
        DayTheme.RARE_SUNDAY -> Res.string.theme_rare_sunday
    }

@Composable
fun DayTheme.blurb(): String = stringResource(
    when (this) {
        DayTheme.AIR_AND_WATER -> Res.string.theme_air_water_blurb
        DayTheme.SALT -> Res.string.theme_salt_blurb
        DayTheme.ACID -> Res.string.theme_acid_blurb
        DayTheme.BASE -> Res.string.theme_base_blurb
        DayTheme.ORGANIC -> Res.string.theme_organic_blurb
        DayTheme.MIXED -> Res.string.theme_mixed_blurb
        DayTheme.RARE_SUNDAY -> Res.string.theme_rare_sunday_blurb
    },
)

val TileSpecial.emoji: String
    get() = when (this) {
        TileSpecial.MYSTERY -> "❓"
        TileSpecial.GOLDEN -> "⭐"
        TileSpecial.CATALYST -> "⚡"
        TileSpecial.LOCKED -> "🔒"
        TileSpecial.CHAIN -> "💥"
        TileSpecial.NOBLE -> "🎈"
    }

@Composable
fun TileSpecial.title(): String = stringResource(
    when (this) {
        TileSpecial.MYSTERY -> Res.string.twist_mystery
        TileSpecial.GOLDEN -> Res.string.twist_golden
        TileSpecial.CATALYST -> Res.string.twist_catalyst
        TileSpecial.LOCKED -> Res.string.twist_locked
        TileSpecial.CHAIN -> Res.string.twist_chain
        TileSpecial.NOBLE -> Res.string.twist_noble
    },
)

@Composable
fun TileSpecial.rule(): String = if (this == TileSpecial.CHAIN) stringResource(Res.string.twist_chain_rule, uk.edbetter.kemdaily.core.game.CHAIN_PAIR_BONUS) else stringResource(
    when (this) {
        TileSpecial.MYSTERY -> Res.string.twist_mystery_rule
        TileSpecial.GOLDEN -> Res.string.twist_golden_rule
        TileSpecial.CATALYST -> Res.string.twist_catalyst_rule
        TileSpecial.LOCKED -> Res.string.twist_locked_rule
        TileSpecial.CHAIN -> Res.string.twist_chain_rule
        TileSpecial.NOBLE -> Res.string.twist_noble_rule
    },
)

@Composable
fun WeeklyGoal.label(): String = stringResource(
    when (this) {
        WeeklyGoal.ACIDS -> Res.string.weekly_acids
        WeeklyGoal.BASES -> Res.string.weekly_bases
        WeeklyGoal.SALTS -> Res.string.weekly_salts
        WeeklyGoal.ORGANIC -> Res.string.weekly_organic
        WeeklyGoal.OXIDES -> Res.string.weekly_oxides
    },
)

/** Compact strip above the board: today's theme, the featured molecule, the reaction pair and the weekly goal. */
@Composable
fun TodayStrip(game: GameState, weekly: WeeklyProgress?, onClick: () -> Unit) {
    val plan = game.plan ?: return
    Card(
        Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(Res.string.today_tap_for_details), onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = plan.theme.accent.copy(alpha = .12f)),
        shape = RoundedCornerShape(13.dp),
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${plan.theme.emoji} ${plan.theme.title()}", color = Navy, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(plan.specials.keys.joinToString(" ") { it.emoji }, fontSize = 13.sp)
            }
            Row(Modifier.fillMaxWidth().padding(top = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveChip(
                    if (game.featuredFound) "🕵️ " + plan.featured.formula.withSubscripts() else "🕵️ " + stringResource(Res.string.today_case),
                    "+$FEATURED_BONUS",
                    game.featuredFound,
                    Modifier.weight(1f),
                )
                val reaction = plan.reaction
                val found = listOf(reaction.first, reaction.second).count { it.composition.key in game.foundKeys }
                ObjectiveChip(
                    "⚗️ ${reaction.first.formula.withSubscripts()} + ${reaction.second.formula.withSubscripts()}",
                    if (game.reactionComplete) "+$REACTION_BONUS" else "$found/2",
                    game.reactionComplete,
                    Modifier.weight(1.4f),
                )
                if (weekly != null) {
                    ObjectiveChip(
                        "📅 " + weekly.goal.label(),
                        stringResource(Res.string.weekly_count, weekly.found.coerceAtMost(weekly.goal.target), weekly.goal.target),
                        weekly.complete,
                        Modifier.weight(1.2f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ObjectiveChip(label: String, value: String, done: Boolean, modifier: Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(8.dp)).background(if (done) Green.copy(alpha = .18f) else Color.White)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 10.sp, color = Navy, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(4.dp))
        Text(if (done) "✓" else value, fontSize = 10.sp, color = if (done) Green else Coral, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

/** Explains today's theme and twists: shown once per Daily board and whenever the strip is tapped. */
@Composable
fun TwistIntroDialog(plan: DailyPlan, weekly: WeeklyProgress?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(plan.theme.emoji, fontSize = 40.sp) },
        title = { Text(plan.theme.title(), fontWeight = FontWeight.Black, textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(plan.theme.blurb(), color = Navy)
                Text(stringResource(Res.string.today_twists), fontWeight = FontWeight.Black, color = Navy)
                plan.specials.keys.forEach { special ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(special.emoji, fontSize = 18.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(special.title(), fontWeight = FontWeight.Bold, color = Navy, fontSize = 14.sp)
                            Text(special.rule(), color = Navy.copy(alpha = .75f), fontSize = 12.sp)
                        }
                    }
                }
                IntroLine("🕵️", stringResource(Res.string.today_featured),
                    "“" + (Riddles.of(plan.featured) ?: plan.featured.displayName) + "”\n" + stringResource(Res.string.today_featured_rule, FEATURED_BONUS))
                IntroLine("⚗️", stringResource(Res.string.today_reaction),
                    "${plan.reaction.first.formula.withSubscripts()} + ${plan.reaction.second.formula.withSubscripts()}\n" +
                        stringResource(Res.string.today_reaction_rule, REACTION_BONUS))
                if (weekly != null) {
                    IntroLine("📅", stringResource(Res.string.weekly_title),
                        stringResource(Res.string.weekly_progress, weekly.goal.target, weekly.goal.label()) +
                            " (" + stringResource(Res.string.weekly_count, weekly.found.coerceAtMost(weekly.goal.target), weekly.goal.target) + ")")
                }
            }
        },
        confirmButton = {
            Button(onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text(stringResource(Res.string.today_lets_go)) }
        },
    )
}

@Composable
private fun IntroLine(emoji: String, title: String, body: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, color = Navy, fontSize = 14.sp)
            Text(body, color = Navy.copy(alpha = .75f), fontSize = 12.sp)
        }
    }
}

/** The payoff when both reaction substances have been found: the balanced equation and what happens. */
@Composable
fun ReactionCompleteCard(reaction: Reaction, reducedMotion: Boolean = false) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E0)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⚗️ " + stringResource(Res.string.discovery_reaction, REACTION_BONUS), color = CatalystOrange, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            ReactionAnimation(reaction, reducedMotion)
            Spacer(Modifier.height(8.dp))
            Text(reaction.equation, color = Navy, fontWeight = FontWeight.Black, fontSize = 18.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(reaction.explanation, color = Navy, fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
        }
    }
}

/** Home screen card: today's theme, this week's goal and the Discovery Book. */
@Composable
fun HomeTodayCard(plan: DailyPlan?, weekly: WeeklyProgress, bookFilled: Int, onPlay: () -> Unit, onBook: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (plan != null) {
                Row(Modifier.fillMaxWidth().clickable(onClick = onPlay), verticalAlignment = Alignment.CenterVertically) {
                    Text(plan.theme.emoji, fontSize = 30.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(plan.theme.title(), color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        Text(plan.specials.keys.map { "${it.emoji} " }.joinToString("") + plan.theme.blurb(), color = Navy.copy(alpha = .7f), fontSize = 12.sp)
                    }
                }
            }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📅 " + stringResource(Res.string.weekly_title), color = Navy, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (weekly.complete) stringResource(Res.string.weekly_done)
                        else stringResource(Res.string.weekly_count, weekly.found, weekly.goal.target),
                        color = if (weekly.complete) Green else Coral, fontWeight = FontWeight.Black, fontSize = 13.sp,
                    )
                }
                Text(stringResource(Res.string.weekly_progress, weekly.goal.target, weekly.goal.label()), color = Navy.copy(alpha = .7f), fontSize = 12.sp)
                Spacer(Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { (weekly.found / weekly.goal.target.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = Green, trackColor = Color(0xFFDDE9EC),
                )
                if (weekly.weeksCompleted > 0) {
                    Text(stringResource(Res.string.weekly_streak, weekly.weeksCompleted), color = Navy.copy(alpha = .6f), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFF1ECFF)).clickable(onClick = onBook).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("📖", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.book_title), color = Navy, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(stringResource(Res.string.book_progress, bookFilled, DiscoveryBook.entries.size), color = MysteryPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

/** Every substance that can be made on the board, grouped by category; unfound pages stay hidden. */
@Composable
fun DiscoveryBookScreen(nav: NavHostController, viewModel: MainViewModel) {
    val book by viewModel.book.collectAsStateWithLifecycle()
    val filled = DiscoveryBook.filledKeys(book)
    val groups = DiscoveryBook.entries.groupBy { it.category }.toSortedMap(compareBy(SubstanceCategory::ordinal))
    Scaffold(
        topBar = { AppBar(stringResource(Res.string.book_title), back = { nav.popBackStack() }) },
        containerColor = Color(0xFFF4FCFF),
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                val cards by viewModel.elementCards.collectAsStateWithLifecycle()
                val count = DiscoveryBook.entries.count { it.composition.key in filled }
                Text(stringResource(Res.string.book_progress, count, DiscoveryBook.entries.size), color = Navy, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { count / DiscoveryBook.entries.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = MysteryPurple, trackColor = Color(0xFFE4DDF7),
                )
                ElementCardsSection(cards)
                val museum by viewModel.museum.collectAsStateWithLifecycle()
                ScienceMuseumSection(museum)
            }
            groups.forEach { (category, substances) ->
                item {
                    val found = substances.count { it.composition.key in filled }
                    Text("${category.label} · $found/${substances.size}", color = Navy.copy(alpha = .7f), fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                }
                items(substances, key = { it.id }) { substance -> BookPage(substance, substance.composition.key in filled) }
            }
        }
    }
}

@Composable
private fun BookPage(substance: Substance, found: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = if (found) Color.White else Color(0xFFEEF1F4)), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (found) substance.formula.withSubscripts() else "?",
                color = if (found) Navy else LockGrey, fontWeight = FontWeight.Black, fontSize = 18.sp,
                modifier = Modifier.width(96.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(if (found) substance.displayName else stringResource(Res.string.book_unknown), color = if (found) Navy else LockGrey, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                // A clue for unfound pages: how many atoms and which elements.
                Text(
                    stringResource(Res.string.book_atoms, substance.composition.atomCount, substance.composition.atoms.keys.sorted().joinToString(", ")),
                    color = Navy.copy(alpha = .55f), fontSize = 11.sp,
                )
            }
            if (found) Text("✓", color = Green, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun ScienceRank.title(): String = stringResource(titleRes)

val ScienceRank.titleRes: StringResource
    get() = when (this) {
        ScienceRank.CURIOUS_MIND -> Res.string.rank_curious_mind
        ScienceRank.LAB_ASSISTANT -> Res.string.rank_lab_assistant
        ScienceRank.JUNIOR_CHEMIST -> Res.string.rank_junior_chemist
        ScienceRank.CHEMIST -> Res.string.rank_chemist
        ScienceRank.SENIOR_CHEMIST -> Res.string.rank_senior_chemist
        ScienceRank.PROFESSOR -> Res.string.rank_professor
        ScienceRank.SCIENCE_GENIUS -> Res.string.rank_science_genius
        ScienceRank.NOBEL_LAUREATE -> Res.string.rank_nobel_laureate
    }

/**
 * Spoiler-free result for sharing: one square per move (🟩 new find, 🟦 repeat, ⬜ unused), the day's
 * objectives and the player's rank. No formulas, so friends can still play the same board.
 */
fun shareSummary(game: GameState, sq: SqState?, date: kotlinx.datetime.LocalDate?): String {
    val seen = mutableSetOf<String>()
    val squares = game.discoveryHistory.joinToString("") { if (seen.add(it)) "🟩" else "🟦" } +
        "⬜".repeat((game.movesRemaining).coerceAtLeast(0))
    val plan = game.plan
    val heading = buildString {
        append("🧪 ").append(textNow(Res.string.app_name))
        if (plan != null) append(" · ").append(plan.theme.emoji).append(' ').append(textNow(plan.theme.titleRes))
        else if (date != null) append(" · ").append(date)
    }
    val objectives = listOfNotNull(
        plan?.let { "🕵️" + if (game.featuredFound) "✓" else "✗" },
        plan?.let { "⚗️" + if (game.reactionComplete) "✓" else "✗" },
        textNow(Res.string.share_found, game.uniqueDiscoveries.size, game.missionTarget),
        textNow(Res.string.share_pts, game.score),
    ).joinToString(" · ")
    val rank = sq?.let { "${it.rank.emoji} ${textNow(it.rank.titleRes)} · " + textNow(Res.string.sq_short, it.sq) }
    return listOfNotNull(heading, squares.chunked(20).joinToString("\n"), objectives, rank).joinToString("\n")
}

/** Home: the player's rank, Science Quotient and how far to the next rank. */
@Composable
fun ScienceQuotientCard(state: SqState) {
    val next = state.rank.next
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2D6B)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(state.rank.emoji, fontSize = 34.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.sq_title), color = Color.White.copy(alpha = .7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(state.rank.title(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
                Text(stringResource(Res.string.sq_short, state.sq), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(10.dp))
            val progress = if (next == null) 1f
            else ((state.sq - state.rank.minSq) / (next.minSq - state.rank.minSq).toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = Gold, trackColor = Color.White.copy(alpha = .18f),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (next == null) stringResource(Res.string.sq_top)
                else stringResource(Res.string.sq_next, next.minSq - state.sq, next.title()),
                color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(Res.string.sq_how, ScienceQuotient.PER_PAGE, ScienceQuotient.PER_REACTION, ScienceQuotient.PER_WEEK, ScienceQuotient.PER_MYSTERY, ScienceQuotient.PER_ELEMENT),
                color = Color.White.copy(alpha = .65f), fontSize = 11.sp, lineHeight = 14.sp, modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** Celebration when the player's Science Quotient reaches a new rank. */
@Composable
fun RankUpDialog(rank: ScienceRank, sq: Int, reducedMotion: Boolean, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                if (!reducedMotion) Burst(Gold, Modifier.matchParentSize())
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(rank.emoji, fontSize = 64.sp)
                    Text(stringResource(Res.string.rank_up_title, rank.title()), color = Navy, fontWeight = FontWeight.Black, fontSize = 22.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(Res.string.rank_up_text, sq, (rank.next ?: rank).title()),
                        color = Navy.copy(alpha = .75f), fontSize = 14.sp, textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text(stringResource(Res.string.common_continue)) }
                }
            }
        }
    }
}

/** Sparks flying out from the centre: the gold burst for golden atoms, reactions and new ranks. */
@Composable
fun Burst(color: Color, modifier: Modifier = Modifier, sparks: Int = 26) {
    val progress = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        progress.animateTo(1f, androidx.compose.animation.core.tween(1100, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    val angles = androidx.compose.runtime.remember { List(sparks) { it * (360f / sparks) + (it % 3) * 7f } }
    androidx.compose.foundation.Canvas(modifier) {
        val t = progress.value
        val reach = size.minDimension * .55f
        angles.forEachIndexed { index, angle ->
            val radians = Math.toRadians(angle.toDouble())
            val distance = reach * t * (0.75f + (index % 4) * .1f)
            val centre = androidx.compose.ui.geometry.Offset(
                size.width / 2 + (kotlin.math.cos(radians) * distance).toFloat(),
                size.height / 2 + (kotlin.math.sin(radians) * distance).toFloat(),
            )
            drawCircle(color.copy(alpha = (1f - t).coerceIn(0f, 1f)), radius = 6f * (1f - t * .6f), center = centre)
        }
    }
}

/** Two substances slide together, then the balanced equation appears. */
@Composable
fun ReactionAnimation(reaction: Reaction, reducedMotion: Boolean) {
    val t = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(if (reducedMotion) 1f else 0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!reducedMotion) t.animateTo(1f, androidx.compose.animation.core.tween(900, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    val gap = (1f - t.value) * 60f
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
        Text(
            reaction.first.formula.withSubscripts(),
            Modifier.padding(end = gap.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFE0E6)).padding(horizontal = 10.dp, vertical = 4.dp),
            color = Navy, fontWeight = FontWeight.Black, fontSize = 16.sp,
        )
        Text(if (t.value > .95f) "💥" else "+", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 6.dp))
        Text(
            reaction.second.formula.withSubscripts(),
            Modifier.padding(start = gap.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFDDF0FF)).padding(horizontal = 10.dp, vertical = 4.dp),
            color = Navy, fontWeight = FontWeight.Black, fontSize = 16.sp,
        )
    }
}

/** Name the element on a mystery tile from a clue: right answers raise the Science Quotient. */
@Composable
fun MysteryQuizDialog(tile: AtomTile, onAnswer: (String) -> Boolean, onDone: () -> Unit) {
    val quiz = androidx.compose.runtime.remember(tile.id) { ElementClues.quizFor(tile) }
    var answered by androidx.compose.runtime.remember(tile.id) { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var correct by androidx.compose.runtime.remember(tile.id) { androidx.compose.runtime.mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = {},
        icon = { Text("❓", fontSize = 36.sp) },
        title = { Text(stringResource(Res.string.quiz_title), fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("“${quiz.clue}”", color = Navy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(stringResource(Res.string.quiz_question), color = Navy.copy(alpha = .7f), fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    quiz.options.forEach { symbol ->
                        val chosen = answered == symbol
                        val colour = when {
                            answered == null -> MysteryPurple
                            symbol == quiz.answer -> Green
                            chosen -> Coral
                            else -> LockGrey
                        }
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(colour)
                                .clickable(enabled = answered == null) { answered = symbol; correct = onAnswer(symbol) }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(symbol, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
                            Text(
                                uk.edbetter.kemdaily.core.chemistry.ElementCatalog.names[symbol] ?: symbol,
                                color = Color.White, fontSize = 10.sp, maxLines = 1,
                            )
                        }
                    }
                }
                answered?.let {
                    Text(
                        if (correct) stringResource(Res.string.quiz_right, ScienceQuotient.PER_ELEMENT)
                        else stringResource(Res.string.quiz_wrong, uk.edbetter.kemdaily.core.chemistry.ElementCatalog.names[quiz.answer] ?: quiz.answer),
                        color = if (correct) Green else Coral, fontWeight = FontWeight.Black,
                    )
                }
            }
        },
        confirmButton = {
            if (answered != null) Button(onDone, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text(stringResource(Res.string.common_continue)) }
        },
    )
}

/** Turns an engine coaching message ("coach:CH5|methane") into a teaching sentence. */
@Composable
fun coachMessage(message: String): String? {
    if (!message.startsWith(uk.edbetter.kemdaily.core.game.GameEngine.COACH_PREFIX)) return null
    val (tried, id) = message.removePrefix(uk.edbetter.kemdaily.core.game.GameEngine.COACH_PREFIX).split('|').let { it[0] to it.getOrElse(1) { "" } }
    val suggestion = uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog.byId(id) ?: return null
    val formula = suggestion.formula.withSubscripts()
    val names = uk.edbetter.kemdaily.core.chemistry.ElementCatalog.names
    return when (val rule = uk.edbetter.kemdaily.core.game.ValencyCoach.ruleFor(suggestion.composition)) {
        is uk.edbetter.kemdaily.core.game.ValencyCoach.Rule.Bonds ->
            stringResource(Res.string.coach_bonds, tried.withSubscripts(), formula, suggestion.displayName, names[rule.element] ?: rule.element, rule.bonds)
        is uk.edbetter.kemdaily.core.game.ValencyCoach.Rule.Ion ->
            stringResource(Res.string.coach_ion, tried.withSubscripts(), formula, suggestion.displayName, names[rule.element] ?: rule.element,
                rule.element + (if (rule.charge > 1) "${rule.charge}" else "").let { if (it.isEmpty()) "⁺" else superscript(it) + "⁺" })
        null -> stringResource(Res.string.coach_close, tried.withSubscripts(), formula, suggestion.displayName)
    }
}

private fun superscript(digits: String): String = digits.map { "⁰¹²³⁴⁵⁶⁷⁸⁹"[it - '0'] }.joinToString("")

/** The fire: which fuel burned, its balanced equation, and what combustion needs. */
@Composable
fun BurnDialog(burn: uk.edbetter.kemdaily.core.game.BurnResult, onDismiss: () -> Unit) {
    val fuel = uk.edbetter.kemdaily.core.game.Fuels.substance(burn.fuel)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text("🔥", fontSize = 44.sp) },
        title = { Text(stringResource(Res.string.burn_title, uk.edbetter.kemdaily.core.game.COMBUSTION_BONUS), fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(burn.fuel.equation, color = Navy, fontWeight = FontWeight.Black, fontSize = 18.sp, textAlign = TextAlign.Center)
                Text(
                    if (burn.fuel.substanceId == "hydrogen") stringResource(Res.string.burn_text_hydrogen)
                    else stringResource(Res.string.burn_text, fuel.displayName, burn.oxygenUsed),
                    color = Navy.copy(alpha = .8f), fontSize = 13.sp, textAlign = TextAlign.Center,
                )
            }
        },
        confirmButton = { Button(onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text(stringResource(Res.string.common_continue)) } },
    )
}

/** The element card won for completing today's mission. */
@Composable
fun ElementCardReveal(element: uk.edbetter.kemdaily.data.DailyElement) {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        Burst(MysteryPurple, Modifier.matchParentSize(), sparks = 30)
        Column(
            Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF1B2D6B)).padding(horizontal = 26.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🎴 " + stringResource(Res.string.card_new), color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Black)
            Text(element.atomicNumber.toString(), color = Color.White.copy(alpha = .7f), fontSize = 11.sp)
            Text(element.symbol, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text(element.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(element.family, color = Color.White.copy(alpha = .7f), fontSize = 10.sp)
        }
    }
}

/** The collected element cards as a grid of symbols, uncollected ones greyed out. */
@Composable
fun ElementCardsSection(collected: Set<String>) {
    val all = uk.edbetter.kemdaily.data.ElementOfDay.all
    Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Text("🎴 " + stringResource(Res.string.cards_title) + " · " + stringResource(Res.string.cards_progress, collected.size, all.size),
            color = Navy, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Spacer(Modifier.height(6.dp))
        all.chunked(10).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                row.forEach { element ->
                    val owned = element.symbol in collected
                    Text(
                        element.symbol,
                        Modifier.weight(1f).padding(vertical = 1.5.dp).clip(RoundedCornerShape(4.dp))
                            .background(if (owned) Color(0xFF1B2D6B) else Color(0xFFE6EAF0)).padding(vertical = 3.dp),
                        color = if (owned) Color.White else LockGrey, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    )
                }
                repeat(10 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Every Science Uncovered mystery the player has solved, newest knowledge first by category. */
@Composable
fun ScienceMuseumSection(solved: Set<String>) {
    val all = uk.edbetter.kemdaily.data.ScienceMysteries.expanded
    val exhibits = all.filter { it.id in solved }
    var open by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("🏛️ " + stringResource(Res.string.museum_title) + " · " + stringResource(Res.string.museum_progress, exhibits.size, all.size),
            color = Navy, fontWeight = FontWeight.Black, fontSize = 15.sp)
        exhibits.groupBy { it.category }.forEach { (category, items) ->
            Text(category.localizedLabel(), color = Navy.copy(alpha = .6f), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            items.forEach { mystery ->
                Card(
                    Modifier.fillMaxWidth().clickable { open = if (open == mystery.id) null else mystery.id },
                    colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(mystery.answer, color = Navy, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        if (open == mystery.id) Text(mystery.story, color = Navy.copy(alpha = .75f), fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PerfectInvestigationCard(count: Int) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4D6)), shape = RoundedCornerShape(18.dp)) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
            Burst(Gold, Modifier.matchParentSize(), sparks = 30)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                Text("🔬 " + stringResource(Res.string.perfect_investigation), color = Navy, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Text(stringResource(Res.string.perfect_investigation_count, count), color = Navy.copy(alpha = .6f), fontSize = 12.sp)
            }
        }
    }
}

/** Connection Friday's question, answered once; the link is explained either way. */
@Composable
fun ConnectionCard(date: kotlinx.datetime.LocalDate, connection: uk.edbetter.kemdaily.data.Connection, viewModel: MainViewModel) {
    // A question answered earlier shows its outcome again: the right answer, or a wrong one.
    var chosen by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(
            when {
                !viewModel.connectionAnswered(date) -> null
                viewModel.connectionCorrect(connection.id) -> connection.answer
                else -> connection.wrong.first()
            },
        )
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF4FF)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🔗 " + stringResource(Res.string.connection_title), color = MysteryPurple, fontWeight = FontWeight.Black, fontSize = 13.sp)
            Text(connection.mysteries.joinToString("  →  ") { it.answer }, color = Navy, fontWeight = FontWeight.Black)
            Text(stringResource(Res.string.connection_question), color = Navy, fontSize = 14.sp)
            connection.options.forEach { option ->
                val colour = when {
                    chosen == null -> Color.White
                    option == connection.answer -> Green.copy(alpha = .25f)
                    option == chosen -> Coral.copy(alpha = .2f)
                    else -> Color.White
                }
                Text(
                    option,
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colour)
                        .clickable(enabled = chosen == null) {
                            viewModel.answerConnection(date, connection, option)
                            chosen = option
                        }
                        .padding(12.dp),
                    color = Navy, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                )
            }
            chosen?.let { choice ->
                Text(
                    if (choice == connection.answer) stringResource(Res.string.connection_right, ScienceQuotient.PER_CONNECTION) else stringResource(Res.string.connection_wrong),
                    color = if (choice == connection.answer) Green else Coral, fontWeight = FontWeight.Black,
                )
                connection.equation?.let { Text(it, color = Navy, fontWeight = FontWeight.Black, fontSize = 18.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
                Text(connection.explanation, color = Navy.copy(alpha = .8f), fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

/** Secret Sunday: a relaxed bonus mystery with no lives or score. Each wrong letter shows another clue. */
@Composable
fun SecretMysteryCard(date: kotlinx.datetime.LocalDate, mystery: uk.edbetter.kemdaily.data.ScienceMystery, viewModel: MainViewModel) {
    var guessed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptySet<Char>()) }
    var clues by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(1) }
    var done by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(viewModel.secretSolved(date)) }
    var newExhibit by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val letters = mystery.normalizedAnswer.toSet()
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2D6B)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("🔓 " + stringResource(Res.string.secret_title), color = Gold, fontWeight = FontWeight.Black)
            Text(stringResource(Res.string.secret_intro), color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
            Text(mystery.category.localizedPrompt(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            mystery.clues.take(clues).forEach { Text("• $it", color = Color.White, fontSize = 13.sp) }
            Text(
                if (done) mystery.answer.uppercase()
                else mystery.answer.uppercase().map { if (!it.isLetter()) "  " else if (it in guessed) "$it " else "＿ " }.joinToString(""),
                color = if (done) Gold else Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
            if (done) {
                Text(stringResource(Res.string.secret_solved) + if (newExhibit) " +${ScienceQuotient.PER_MYSTERY} SQ" else "", color = Gold, fontWeight = FontWeight.Bold)
                Text(mystery.story, color = Color.White.copy(alpha = .85f), fontSize = 13.sp, lineHeight = 18.sp)
            } else {
                listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)) {
                        row.forEach { letter ->
                            val used = letter in guessed
                            Text(
                                letter.toString(),
                                Modifier.width(27.dp).clip(RoundedCornerShape(6.dp))
                                    .background(if (used) Color.White.copy(alpha = .15f) else Color.White)
                                    .clickable(enabled = !used) {
                                        guessed = guessed + letter
                                        if (letter !in letters) clues = (clues + 1).coerceAtMost(mystery.clues.size)
                                        if (letters.all { it in guessed }) {
                                            done = true
                                            newExhibit = viewModel.solveSecret(date, mystery.id)
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                color = Navy, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, fontSize = 13.sp,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (clues < mystery.clues.size) {
                        androidx.compose.material3.OutlinedButton({ clues++ }) { Text(stringResource(Res.string.secret_more_clues), color = Color.White) }
                    }
                    androidx.compose.material3.OutlinedButton({ done = true; viewModel.revealSecret(date) }) { Text(stringResource(Res.string.secret_reveal), color = Color.White) }
                }
            }
        }
    }
}

/** Home: Mendeleev's line for today, in Kemistri's caption style (gold name, cream words, navy band). */
@Composable
fun MendeleevQuip(plan: DailyPlan?) {
    val (pose, line) = when (plan?.theme) {
        DayTheme.AIR_AND_WATER -> MendeleevPose.POINT_UP to Res.string.quip_air_water
        DayTheme.SALT -> MendeleevPose.WINK to Res.string.quip_salt
        DayTheme.ACID -> MendeleevPose.PRESENT to Res.string.quip_acid
        DayTheme.BASE -> MendeleevPose.CONFIDENT to Res.string.quip_base
        DayTheme.ORGANIC -> MendeleevPose.CHEER to Res.string.quip_organic
        DayTheme.MIXED -> MendeleevPose.THINK to Res.string.quip_mixed
        DayTheme.RARE_SUNDAY -> MendeleevPose.CONFIDENT to Res.string.quip_rare_sunday
        null -> MendeleevPose.PRESENT to Res.string.quip_default
    }
    Row(verticalAlignment = Alignment.Bottom) {
        androidx.compose.foundation.Image(org.jetbrains.compose.resources.painterResource(pose.res), null, Modifier.height(92.dp).width(64.dp))
        Column(
            Modifier.weight(1f).padding(bottom = 8.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xE6071526))
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(stringResource(Res.string.intro_speaker_mendeleev), color = Color(0xFFF6C446), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(stringResource(line), color = Color(0xFFF3EEE4), fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
