package uk.edbetter.kemdaily.ui

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import uk.edbetter.kemdaily.platform.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import kotlinx.datetime.minusMonth
import kotlinx.datetime.plusMonth
import uk.edbetter.kemdaily.resources.*
import uk.edbetter.kemdaily.core.time.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.scaleOut
import androidx.compose.animation.SizeTransform
import uk.edbetter.kemdaily.AppLanguage
import uk.edbetter.kemdaily.core.chemistry.ElementCatalog
import uk.edbetter.kemdaily.core.chemistry.Composition
import uk.edbetter.kemdaily.core.chemistry.Recognition
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog
import uk.edbetter.kemdaily.core.game.BOARD_SIZE
import uk.edbetter.kemdaily.core.game.CalendarDay
import uk.edbetter.kemdaily.core.game.Cell
import uk.edbetter.kemdaily.core.game.ChallengeCode
import uk.edbetter.kemdaily.core.game.DailyHistory
import uk.edbetter.kemdaily.core.game.DailyRecord
import uk.edbetter.kemdaily.core.game.GameMode
import uk.edbetter.kemdaily.core.game.GamePhase
import uk.edbetter.kemdaily.core.game.GameState
import uk.edbetter.kemdaily.core.game.GameEngine
import uk.edbetter.kemdaily.core.game.MISSION_TARGET
import uk.edbetter.kemdaily.core.game.AtomTile
import uk.edbetter.kemdaily.core.game.TileSpecial
import uk.edbetter.kemdaily.core.game.Riddles
import uk.edbetter.kemdaily.data.DailyElement
import uk.edbetter.kemdaily.data.ElementOfDay
import uk.edbetter.kemdaily.data.ElementFactsTable
import uk.edbetter.kemdaily.data.EverydayFacts
import uk.edbetter.kemdaily.data.MysteryCategory
import uk.edbetter.kemdaily.data.ScienceMysteries
import uk.edbetter.kemdaily.data.MysterySlot
import uk.edbetter.kemdaily.core.game.ScienceQuotient
import uk.edbetter.kemdaily.data.ScienceLeaderboardEntry
import uk.edbetter.kemdaily.data.ScienceRunSnapshot
import uk.edbetter.kemdaily.data.TablePosition
import uk.edbetter.kemdaily.ui.theme.Coral
import uk.edbetter.kemdaily.ui.theme.Gold
import uk.edbetter.kemdaily.ui.theme.Green
import uk.edbetter.kemdaily.ui.theme.Navy
import uk.edbetter.kemdaily.ui.theme.Sky
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object Routes {
    const val Home = "home"
    const val Daily = "daily"
    const val Challenge = "challenge"
    const val ScienceChallenge = "science_challenge"
    const val DailyHistory = "daily_history"
    const val Science = "science"
    const val Fact = "fact"
    const val Element = "element"
    const val Leaderboard = "leaderboard"
    const val Book = "book"
    const val Review = "review"
    const val Settings = "settings"
}

private data class LocalDailyTotal(
    val date: LocalDate,
    val science: ScienceLeaderboardEntry?,
    val molecule: DailyRecord?,
) {
    val score: Int get() = (science?.score ?: 0) + (molecule?.score ?: 0)
}

@Composable
fun KemistriApp(viewModel: MainViewModel) {
    val nav = rememberNavController()
    // Phone-shaped column on tablets and in landscape: Android 16 ignores the portrait lock on large screens.
    Box(Modifier.fillMaxSize().background(Color(0xFFE8FAFF)), contentAlignment = Alignment.TopCenter) {
    Box(Modifier.fillMaxHeight().widthIn(max = 520.dp)) {
    NavHost(navController = nav, startDestination = Routes.Home) {
        composable(Routes.Home) { HomeScreen(nav, viewModel) }
        composable(Routes.Daily) {
            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.start(GameMode.DAILY) }
            HuntScreen(nav, viewModel, daily = true)
        }
        composable(Routes.Challenge) {
            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.start(GameMode.CHALLENGE) }
            HuntScreen(nav, viewModel, daily = true, challenge = true)
        }
        composable(Routes.DailyHistory) { DailyHistoryScreen(nav, viewModel) }
        composable(Routes.Science) { ScienceUncoveredScreen(nav, viewModel) }
        composable(Routes.ScienceChallenge) { ScienceUncoveredScreen(nav, viewModel, challenge = true) }
        composable(Routes.Fact) { FactScreen(nav) }
        composable(Routes.Element) { ElementOfDayScreen(nav, viewModel) }
        composable(Routes.Leaderboard) { LeaderboardScreen(nav, viewModel) }
        composable(Routes.Book) { DiscoveryBookScreen(nav, viewModel) }
        composable(Routes.Review) { ReviewScreen(nav, viewModel) }
        composable(Routes.Settings) { SettingsScreen(nav, viewModel) }
    }
    }
    }
    FriendChallengeDialog(viewModel) { play ->
        val route = when (play) {
            ChallengePlay.DAILY_BOARD -> Routes.Daily
            ChallengePlay.PAST_BOARD -> Routes.Challenge
            ChallengePlay.SCIENCE -> Routes.ScienceChallenge
        }
        nav.navigate(route) { popUpTo(Routes.Home) }
    }
    // First launch (and Settings → Watch the intro again): Mendeleev recruits today's detective.
    val showIntro by viewModel.showIntro.collectAsStateWithLifecycle()
    val introSettings by viewModel.settings.collectAsStateWithLifecycle()
    if (showIntro) {
        val english = introSettings.languageTag == "en" ||
            (introSettings.languageTag == "system" && currentLanguage() == "en")
        IntroComic(
            soundOn = introSettings.sound,
            englishVoice = english,
            reducedMotion = introSettings.calmMotion,
            onChoose = { card ->
                viewModel.finishIntro()
                val route = when (card) {
                    IntroCard.BOARD -> Routes.Daily
                    IntroCard.SCIENCE -> Routes.Science
                    IntroCard.ELEMENT -> Routes.Element
                }
                nav.navigate(route) { popUpTo(Routes.Home) }
            },
            onDone = viewModel::finishIntro,
        )
    }
}

@Composable
private fun HomeScreen(nav: NavHostController, viewModel: MainViewModel) {
    val history by viewModel.dailyHistory.collectAsStateWithLifecycle()
    val scienceRuns by viewModel.scienceLeaderboard.collectAsStateWithLifecycle()
    val elementGuesses by viewModel.elementGuesses.collectAsStateWithLifecycle()
    val streakDates = history.keys + scienceRuns.map { it.date } + elementGuesses.values.filter { it.correct }.map { it.date }
    val streak = DailyHistory.streaks(streakDates, viewModel.todayUtc()).current
    val cloud by viewModel.scienceCloud.collectAsStateWithLifecycle()
    val weekly by viewModel.weekly.collectAsStateWithLifecycle()
    val book by viewModel.book.collectAsStateWithLifecycle()
    val sq by viewModel.sq.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.refreshWeekly() }
    Scaffold(containerColor = Color(0xFFE8FAFF)) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painterResource(Res.drawable.kemistri_everyday_brand),
                        contentDescription = stringResource(Res.string.home_logo_description),
                        modifier = Modifier.size(76.dp).clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(Res.string.app_name), color = Navy, fontWeight = FontWeight.Black, fontSize = 24.sp)
                        Text(
                            stringResource(Res.string.home_tagline),
                            color = Navy.copy(alpha = .72f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (cloud.nickname.isNotBlank()) {
                            // The public leaderboard name; tapping opens Daily Champions, where it can be changed.
                            val openChampionsLabel = stringResource(Res.string.home_open_champions)
                            Row(
                                Modifier.padding(top = 6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable(onClickLabel = openChampionsLabel) { nav.navigate(Routes.Leaderboard) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.EmojiEvents, null, tint = Gold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(stringResource(Res.string.home_playing_as, cloud.nickname), color = Navy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            item { MendeleevQuip(viewModel.todayPlan()) }
            item { ScienceQuotientCard(sq) }
            item {
                val dailySubtitle = if (streak > 0) {
                    pluralStringResource(Res.plurals.home_daily_subtitle_streak, streak, streak)
                } else {
                    stringResource(Res.string.home_daily_subtitle)
                }
                FeatureCard(stringResource(Res.string.home_daily_title), dailySubtitle, Icons.Default.CalendarMonth, Green) {
                    nav.navigate(Routes.Daily)
                }
            }
            item {
                val filled = remember(book) { uk.edbetter.kemdaily.core.game.DiscoveryBook.filledKeys(book).size }
                HomeTodayCard(viewModel.todayPlan(), weekly, filled, onPlay = { nav.navigate(Routes.Daily) }, onBook = { nav.navigate(Routes.Book) })
            }
            item {
                FeatureCard(stringResource(Res.string.home_science_title), stringResource(Res.string.home_science_subtitle), Icons.Default.AutoAwesome, Sky) {
                    nav.navigate(Routes.Science)
                }
            }
            item {
                FeatureCard(stringResource(Res.string.home_everyday_title), stringResource(Res.string.home_everyday_subtitle), Icons.Default.Lightbulb, Gold) {
                    nav.navigate(Routes.Fact)
                }
            }
            item {
                FeatureCard(stringResource(Res.string.home_element_title), stringResource(Res.string.home_element_subtitle), Icons.Default.Science, Coral) {
                    nav.navigate(Routes.Element)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallNavCard(stringResource(Res.string.home_nav_streak), Icons.Default.LocalFireDepartment, Modifier.weight(1f)) { nav.navigate(Routes.DailyHistory) }
                    SmallNavCard(stringResource(Res.string.home_nav_leaders), Icons.Default.EmojiEvents, Modifier.weight(1f)) { nav.navigate(Routes.Leaderboard) }
                    SmallNavCard(stringResource(Res.string.home_nav_settings), Icons.Default.Settings, Modifier.weight(1f)) { nav.navigate(Routes.Settings) }
                }
            }
            item {
                FeatureCard(stringResource(Res.string.challenge_menu_title), stringResource(Res.string.challenge_menu_subtitle), Icons.Default.Groups, Navy) {
                    viewModel.openChallengeEntry()
                }
            }
            item {
                Text(
                    stringResource(Res.string.common_copyright),
                    modifier = Modifier.fillMaxWidth().padding(10.dp), textAlign = TextAlign.Center,
                    color = Navy.copy(alpha = .55f), fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: ImageVector, color: Color, action: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 92.dp).clickable(onClick = action),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = .13f)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 92.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(31.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(subtitle, color = Navy.copy(alpha = .7f), fontSize = 13.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = color)
        }
    }
}

@Composable
private fun SmallNavCard(title: String, icon: ImageVector, modifier: Modifier, action: () -> Unit) {
    Card(modifier.height(78.dp).clickable(onClick = action), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = Navy)
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HuntScreen(nav: NavHostController, viewModel: MainViewModel, daily: Boolean = false, challenge: Boolean = false) {
    val leave = rememberLeaveWithAd(nav)
    // Play time (a friend-challenge tie-breaker) runs only while this screen is resumed.
    LifecycleResumeEffect(viewModel) {
        viewModel.resumeClock()
        onPauseOrDispose { viewModel.pauseClock() }
    }
    val state by viewModel.game.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val platform = LocalPlatformUi.current
    var showRules by remember { mutableStateOf(false) }
    var showDiscoveries by remember { mutableStateOf(false) }
    var revealDiscovery by remember { mutableStateOf(false) }
    val weekly by viewModel.weekly.collectAsStateWithLifecycle()
    val twistIntro by viewModel.twistIntro.collectAsStateWithLifecycle()
    val newToBook by viewModel.newToBook.collectAsStateWithLifecycle()
    var showToday by remember { mutableStateOf(false) }
    // The mystery tile being quizzed; kept after answering so the player sees whether they were right.
    var quizTile by remember { mutableStateOf<uk.edbetter.kemdaily.core.game.AtomTile?>(null) }
    androidx.compose.runtime.LaunchedEffect(state?.pendingMystery) {
        state?.pendingMystery?.let { quizTile = state?.board?.get(it.index) }
    }
    val rankUp by viewModel.rankUp.collectAsStateWithLifecycle()
    val sqGain by viewModel.sqGain.collectAsStateWithLifecycle()
    // Game feel (ScienceFx.kt): a shake for misses, confetti for big moments, the lab assistant's jokes.
    var missTick by remember { mutableStateOf(0) }
    var confettiTick by remember { mutableStateOf(0) }
    var boardQuip by remember { mutableStateOf<StringResource?>(null) }
    var boardQuipKey by remember { mutableStateOf(0) }
    var discoveryQuip by remember { mutableStateOf<StringResource?>(null) }
    fun sayOnBoard(quip: Quip) { boardQuip = quip.pick(boardQuip); boardQuipKey++ }
    // A buzz for misses, and a chime when stuck players get their free hint.
    androidx.compose.runtime.LaunchedEffect(state?.message) {
        val message = state?.message ?: return@LaunchedEffect
        if (message.contains("not yet")) { missTick++; sayOnBoard(Quip.BOARD_MISS) }
        if (message.contains("not yet") || message.startsWith(GameEngine.COACH_PREFIX)) Feedback.play(platform, Moment.MISS, settings.sound, settings.vibration)
        if (message == GameEngine.MSG_FREE_HINT) Feedback.play(platform, Moment.REPEAT, settings.sound, settings.vibration)
    }
    androidx.compose.runtime.LaunchedEffect(state?.lastDiscovery, settings.calmMotion) {
        revealDiscovery = false
        state?.lastDiscovery?.let { discovery ->
            val moment = when {
                discovery.completedReaction != null -> Moment.REACTION
                discovery.score.golden -> Moment.GOLDEN
                discovery.isFirst -> Moment.FOUND
                else -> Moment.REPEAT
            }
            // Each step of a combo chimes a little higher.
            val pitch = 1.0 + .06 * ((state?.consecutiveUnique ?: 1) - 1).coerceIn(0, 8)
            Feedback.play(platform, moment, settings.sound, settings.vibration, pitch)
            // Confetti for the special moves and every few new finds in a row.
            val streak = state?.consecutiveUnique ?: 0
            if (discovery.score.golden || discovery.completedReaction != null || (discovery.isFirst && streak in setOf(3, 5, 8, 12))) confettiTick++
            if (discovery.isFirst) discoveryQuip = Quip.BOARD_NEW.pick(discoveryQuip) else sayOnBoard(Quip.BOARD_REPEAT)
            // Let the burst, praise and falling atoms play before the card covers the board.
            if (!settings.calmMotion) delay(1050)
            if (discovery.isFirst) {
                revealDiscovery = true
            } else {
                platform.toast(
                    pluralTextNow(
                        Res.plurals.hunt_already_found_toast,
                        discovery.score.awarded,
                        discovery.substance.formula.withSubscripts(),
                        discovery.score.awarded,
                    ),
                )
                viewModel.dismissDiscovery()
            }
        }
    }
    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(
                    when {
                        challenge -> Res.string.challenge_menu_title
                        daily -> Res.string.home_daily_title
                        else -> Res.string.hunt_title_standard
                    },
                ),
                back = { leave() },
                actions = {
                    if (daily && !challenge) {
                        IconButton({ nav.navigate(Routes.DailyHistory) }) { Icon(Icons.Default.CalendarMonth, stringResource(Res.string.hunt_daily_history)) }
                    }
                    IconButton({ showDiscoveries = true }) {
                        Box {
                            Icon(Icons.Default.EmojiEvents, stringResource(Res.string.hunt_session_discoveries))
                            val found = state?.uniqueDiscoveries?.size ?: 0
                            if (found > 0) {
                                Box(
                                    Modifier.align(Alignment.TopEnd).size(16.dp).background(Coral, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) { Text(found.toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black) }
                            }
                        }
                    }
                    IconButton({ showRules = true }) { Icon(Icons.Default.Info, stringResource(Res.string.hunt_game_rules)) }
                },
            )
        },
        containerColor = Color(0xFFF4FCFF),
    ) { padding ->
        state?.let { game ->
            // Small phones, such as an iPhone SE, give the space of two text lines and a button row to the board.
            val compact = screenHeight() < 700.dp
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(8.dp))
                if (daily && !compact) {
                    Text(
                        stringResource(
                            Res.string.hunt_shared_puzzle,
                            (viewModel.boardDate ?: viewModel.todayUtc()).formatLocalized("d MMMM yyyy"),
                        ),
                        color = Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                if (game.plan != null) {
                    TodayStrip(game, weekly.takeIf { daily && !challenge }, onClick = { showToday = true })
                    Spacer(Modifier.height(6.dp))
                }
                StatsRow(game, onFoundClick = { showDiscoveries = true }, reducedMotion = settings.calmMotion, compact = compact)
                Spacer(Modifier.height(5.dp))
                // On small phones the Found pill already shows the goal.
                if (!compact || game.consecutiveUnique >= 2) Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!compact) Text(
                        if (game.missionTarget == MISSION_TARGET) stringResource(Res.string.hunt_mission_goal)
                        else stringResource(Res.string.hunt_mission_goal_n, game.missionTarget),
                        fontSize = 11.sp, color = Navy.copy(alpha = .65f),
                    )
                    // New discoveries in a row build a combo (the streak bonus), shown so it feels earned.
                    if (game.consecutiveUnique >= 2) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "🔥 " + stringResource(Res.string.combo, game.consecutiveUnique),
                            Modifier.clip(CircleShape).background(CatalystOrange).padding(horizontal = 8.dp, vertical = 1.dp),
                            color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black,
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (game.uniqueDiscoveries.size / game.missionTarget.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = Green,
                    trackColor = Color(0xFFDDE9EC),
                )
                Spacer(Modifier.height(8.dp))
                // The board takes only the space left, so the Discover and Hint buttons are never pushed off screen.
                AtomBoard(game, viewModel::select, settings.calmMotion, Modifier.weight(1f, fill = false).shake(missTick, settings.calmMotion))
                Spacer(Modifier.height(7.dp))
                val book by viewModel.book.collectAsStateWithLifecycle()
                SelectionTray(game, beginner = book.size < 3)
                RecentDiscoveries(game, onBurn = viewModel::burn)
                // Fixed height, so the board keeps one size when messages come and go.
                Box(Modifier.fillMaxWidth().height(if (compact) 30.dp else 44.dp).padding(top = 4.dp), contentAlignment = Alignment.TopCenter) {
                    androidx.compose.animation.AnimatedVisibility(game.message != null, enter = fadeIn(), exit = fadeOut()) {
                        val message = game.message.orEmpty()
                        val coach = coachMessage(message)
                        Text(coach ?: localizedGameMessage(message), color = if (coach != null) MysteryPurple else if (message.contains("not yet")) Coral else Green,
                            fontWeight = FontWeight.SemiBold, fontSize = if (coach != null) 11.sp else 12.sp, lineHeight = 13.sp, maxLines = 3, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.weight(.01f))
                val hint: @Composable (Modifier) -> Unit = { modifier ->
                    val label = stringResource(Res.string.hunt_hint)
                    OutlinedButton(viewModel::hint, modifier, contentPadding = PaddingValues(8.dp)) {
                        Icon(Icons.Default.Lightbulb, label.takeIf { compact }); Spacer(Modifier.width(5.dp))
                        Text(if (compact) "${game.hintsLeft}" else "$label (${game.hintsLeft})")
                    }
                }
                val shuffle: @Composable (Modifier) -> Unit = { modifier ->
                    val label = stringResource(if (game.shufflesLeft > 0) Res.string.hunt_shuffle else Res.string.hunt_shuffle_paid)
                    OutlinedButton(viewModel::shuffle, modifier, contentPadding = PaddingValues(8.dp)) {
                        Icon(Icons.Default.Shuffle, label.takeIf { compact }); Spacer(Modifier.width(5.dp))
                        Text(if (compact) (if (game.shufflesLeft > 0) "${game.shufflesLeft}" else "−1") else if (game.shufflesLeft > 0) "$label (${game.shufflesLeft})" else label)
                    }
                }
                if (!compact) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        hint(Modifier.weight(1f))
                        shuffle(Modifier.weight(1f))
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = if (compact) 4.dp else 9.dp), horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 9.dp)) {
                    if (compact) {
                        hint(Modifier.weight(.55f))
                        shuffle(Modifier.weight(.55f))
                    }
                    OutlinedButton(
                        viewModel::clearSelection, Modifier.weight(.8f),
                        contentPadding = if (compact) PaddingValues(4.dp) else ButtonDefaults.ContentPadding,
                    ) { Text(stringResource(Res.string.hunt_clear), color = Coral, maxLines = 1) }
                    Button(
                        viewModel::submit, Modifier.weight(1.35f),
                        colors = ButtonDefaults.buttonColors(containerColor = Green),
                        contentPadding = if (compact) PaddingValues(4.dp) else ButtonDefaults.ContentPadding,
                    ) {
                        if (!compact) { Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(6.dp)) }
                        Text(stringResource(Res.string.hunt_discover), maxLines = 1)
                    }
                }
            }
            // Drawn over the screen without catching taps: confetti and the floating joke bubble.
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Confetti(confettiTick, settings.calmMotion, Modifier.matchParentSize())
                FloatingQuip(boardQuip?.let { stringResource(it) }, boardQuipKey, settings.calmMotion)
            }
            if (game.phase == GamePhase.MISSION_COMPLETE) MissionDialog(game, viewModel, nav, settings.calmMotion)
            else if (game.phase == GamePhase.FINISHED) ResultDialog(game, viewModel, nav, settings.calmMotion)
            else if (game.lastDiscovery?.isFirst == true && revealDiscovery) {
                DiscoveryDialog(game, viewModel, newToBook, sqGain, settings.calmMotion, discoveryQuip?.let { stringResource(it) })
            }
            else if (rankUp != null && game.lastDiscovery == null) {
                val sq by viewModel.sq.collectAsStateWithLifecycle()
                androidx.compose.runtime.LaunchedEffect(rankUp) { Feedback.play(platform, Moment.RANK_UP, settings.sound, settings.vibration) }
                RankUpDialog(rankUp!!, sq.sq, settings.calmMotion, viewModel::dismissRankUp)
            }
            else if (game.lastBurn != null) {
                val burn = game.lastBurn!!
                androidx.compose.runtime.LaunchedEffect(burn) { Feedback.play(platform, Moment.REACTION, settings.sound, settings.vibration) }
                BurnDialog(burn, viewModel::dismissBurn)
            }
            else if (quizTile != null) {
                MysteryQuizDialog(quizTile!!, onAnswer = { symbol ->
                    val right = viewModel.answerMystery(symbol)
                    Feedback.play(platform, if (right) Moment.FOUND else Moment.MISS, settings.sound, settings.vibration)
                    right
                }, onDone = { quizTile = null })
            }
            else if (twistIntro || showToday) game.plan?.let { plan ->
                TwistIntroDialog(plan, weekly.takeIf { daily && !challenge }) {
                    showToday = false
                    if (twistIntro) viewModel.dismissTwistIntro()
                }
            }
            if (showRules) RulesDialog(onDismiss = { showRules = false })
            if (showDiscoveries) {
                SessionDiscoveriesDialog(
                    game = game,
                    onDismiss = { showDiscoveries = false },
                )
            }
        }
    }
}

@Composable
private fun StatsRow(game: GameState, onFoundClick: () -> Unit, reducedMotion: Boolean, compact: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        StatPill(stringResource(Res.string.hunt_stat_moves), game.movesRemaining.toString(), Modifier.weight(1f), reducedMotion, compact)
        // The score rolls up to its new value and bounces.
        StatPill(stringResource(Res.string.hunt_stat_score), rollingNumber(game.score, reducedMotion).toString(), Modifier.weight(1f), reducedMotion, compact, bumpKey = game.score)
        StatPill(stringResource(Res.string.hunt_stat_found), "${game.uniqueDiscoveries.size}/${game.missionTarget}", Modifier.weight(1f).clickable(onClick = onFoundClick), reducedMotion, compact)
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier, reducedMotion: Boolean = false, compact: Boolean = false, bumpKey: Any = value) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = if (compact) 3.dp else 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, lineHeight = if (compact) 13.sp else 24.sp, color = Navy.copy(alpha = .65f))
            Text(value, Modifier.bumpOn(bumpKey, reducedMotion), fontSize = 19.sp, fontWeight = FontWeight.Black)
        }
    }
}

private val atomColors = mapOf(
    "H" to Color(0xFFBFE4FF), "O" to Color(0xFFFFBECB), "C" to Color(0xFFFFE08A),
    "N" to Color(0xFFD4C8FF), "Na" to Color(0xFFBFC8FF), "Cl" to Color(0xFFBDE9B6),
    "K" to Color(0xFFFFC4DE), "S" to Color(0xFFFFE49A), "Li" to Color(0xFFDCCBFA),
    "F" to Color(0xFFB7ECE7), "Ca" to Color(0xFFBBDFF6), "Mg" to Color(0xFFFFD0AD),
)

@Composable
private fun screenHeight(): Dp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }

@Composable
private fun AtomBoard(game: GameState, onSelect: (Cell) -> Unit, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    val effects = rememberBoardEffects(game, reducedMotion)
    val measurer = rememberTextMeasurer()
    Column(
        // Keep the whole hunt on screen when the window is short (tablets in landscape).
        modifier.widthIn(max = (screenHeight() - 480.dp).coerceAtLeast(300.dp))
            .fillMaxWidth().aspectRatio(1f, matchHeightConstraintsFirst = true)
            .graphicsLayer { translationX = effects.shake }
            .background(Color.White, RoundedCornerShape(20.dp)).padding(7.dp)
            // Bond lines, bursts and floating points are drawn over the tiles.
            .drawWithContent { drawContent(); drawBoardEffects(game, effects, 5.dp.toPx(), measurer) }
            .pointerInput(game.board) {
                var lastDragCell: Cell? = null
                fun cellAt(x: Float, y: Float): Cell? {
                    if (x !in 0f..size.width.toFloat() || y !in 0f..size.height.toFloat()) return null
                    val column = (x / (size.width / BOARD_SIZE.toFloat())).toInt().coerceIn(0, BOARD_SIZE - 1)
                    val row = (y / (size.height / BOARD_SIZE.toFloat())).toInt().coerceIn(0, BOARD_SIZE - 1)
                    return Cell(row, column)
                }
                detectDragGestures(
                    onDragStart = { offset ->
                        cellAt(offset.x, offset.y)?.let { cell ->
                            lastDragCell = cell
                            onSelect(cell)
                        }
                    },
                    onDrag = { change, _ ->
                        cellAt(change.position.x, change.position.y)?.let { cell ->
                            if (cell != lastDragCell) {
                                lastDragCell = cell
                                onSelect(cell)
                            }
                        }
                    },
                    onDragEnd = { lastDragCell = null },
                    onDragCancel = { lastDragCell = null },
                )
            },
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(BOARD_SIZE) { row ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(BOARD_SIZE) { column ->
                    val cell = Cell(row, column)
                    val tile = game.board[cell.index]
                    val number = game.selection.indexOf(cell).takeIf { it >= 0 }?.plus(1)
                    val selected = number != null
                    val hinted = cell in game.hintedCells
                    val unlockFormula = tile.unlockBy?.let(SubstanceCatalog::byId)?.formula?.withSubscripts().orEmpty()
                    val tileDescription = buildString {
                        if (tile.isHiddenMystery) {
                            append(stringResource(Res.string.tile_mystery_description, stringResource(if (tile.symbol in METALS) Res.string.tile_metal else Res.string.tile_nonmetal), row + 1, column + 1))
                        } else {
                            append(stringResource(Res.string.hunt_tile_description, ElementCatalog.names[tile.symbol] ?: tile.symbol, row + 1, column + 1))
                        }
                        when (tile.special) {
                            TileSpecial.GOLDEN -> append(stringResource(Res.string.tile_golden_description))
                            TileSpecial.CATALYST -> append(stringResource(Res.string.tile_catalyst_description))
                            TileSpecial.LOCKED -> append(stringResource(Res.string.tile_locked_description, unlockFormula))
                            else -> Unit
                        }
                        if (number != null) append(stringResource(Res.string.hunt_tile_selected, number))
                        if (hinted) append(stringResource(Res.string.hunt_tile_hinted))
                    }
                    // A selected tile springs up, like it is jumping off the board.
                    val lift by androidx.compose.animation.core.animateFloatAsState(
                        if (selected && !reducedMotion) 1.12f else 1f,
                        androidx.compose.animation.core.spring(dampingRatio = .32f, stiffness = 500f),
                        label = "tile lift",
                    )
                    Box(
                        Modifier.weight(1f).fillMaxSize()
                            .graphicsLayer { scaleX = lift; scaleY = lift }
                            .then(
                                when {
                                    hinted -> Modifier.border(3.dp, Gold, RoundedCornerShape(12.dp))
                                    tile.special == TileSpecial.GOLDEN -> Modifier.border(3.dp, Color(0xFFE2A400), RoundedCornerShape(12.dp))
                                    tile.special == TileSpecial.CATALYST -> Modifier.border(2.dp, CatalystOrange, RoundedCornerShape(12.dp))
                                    tile.special == TileSpecial.CHAIN -> Modifier.border(3.dp, Color(0xFF2E9BEA), RoundedCornerShape(12.dp))
                                    else -> Modifier
                                },
                            )
                            .clickable { onSelect(cell) }
                            .semantics {
                                contentDescription = tileDescription
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (reducedMotion) {
                            AtomTileFace(tile, selected)
                        } else {
                            AnimatedContent(
                                targetState = tile,
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                                transitionSpec = {
                                    // Atoms used in a discovery burst outwards; atoms that only moved slide on down.
                                    val used = game.board.none { it.id == initialState.id }
                                    val exit = if (used) {
                                        scaleOut(tween(280), targetScale = 1.9f) + fadeOut(tween(260))
                                    } else {
                                        slideOutVertically(tween(170), targetOffsetY = { it }) + fadeOut(tween(140))
                                    }
                                    // New atoms fall in from above and bounce as they land.
                                    val enter = slideInVertically(
                                        androidx.compose.animation.core.spring(dampingRatio = .45f, stiffness = 260f),
                                        initialOffsetY = { -it * (2 + row) / 2 },
                                    ) + fadeIn(tween(160, delayMillis = if (used) 140 else 0))
                                    (enter togetherWith exit).using(SizeTransform(clip = false))
                                },
                                label = "atom drop",
                            ) { animatedTile ->
                                AtomTileFace(animatedTile, selected)
                            }
                        }
                        number?.let {
                            Box(Modifier.align(Alignment.TopEnd).padding(3.dp).size(17.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                                Text(it.toString(), color = Green, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val METALS = setOf("Na", "K", "Ca", "Mg", "Li")

@Composable
private fun AtomTileFace(tile: AtomTile, selected: Boolean) {
    val background = when {
        selected -> Green
        tile.isHiddenMystery -> MysteryPurple
        tile.isLocked -> Color(0xFFD5DAE2)
        tile.special == TileSpecial.GOLDEN -> Color(0xFFFFE27A)
        else -> atomColors[tile.symbol] ?: Color.LightGray
    }
    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(background), contentAlignment = Alignment.Center) {
        if (tile.isHiddenMystery) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("?", fontSize = 21.sp, lineHeight = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text(
                    stringResource(if (tile.symbol in METALS) Res.string.tile_metal else Res.string.tile_nonmetal),
                    fontSize = 7.sp, lineHeight = 9.sp, color = Color.White.copy(alpha = .85f), fontWeight = FontWeight.Bold, maxLines = 1,
                )
            }
        } else if (tile.isCatalyst && !selected) {
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFFE9EDF2), Color(0xFFB9C2CE)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tile.symbol, fontSize = 18.sp, lineHeight = 21.sp, softWrap = false, fontWeight = FontWeight.Black, color = CatalystOrange)
                    Text("⚡", fontSize = 9.sp, lineHeight = 11.sp)
                }
            }
        } else if (tile.isNoble) {
            Box(Modifier.fillMaxSize().background(Color(0xFFFFE3D6)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tile.symbol, fontSize = 17.sp, lineHeight = 20.sp, softWrap = false, fontWeight = FontWeight.Black, color = Color(0xFFFF6F3C))
                    Text("🎈", fontSize = 9.sp, lineHeight = 11.sp)
                }
            }
        } else if (tile.isLocked) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tile.symbol, fontSize = 15.sp, lineHeight = 18.sp, softWrap = false, fontWeight = FontWeight.Black, color = Navy.copy(alpha = .45f))
                Text(
                    "🔒" + tile.unlockBy?.let(SubstanceCatalog::byId)?.formula?.withSubscripts().orEmpty(),
                    fontSize = 8.sp, lineHeight = 10.sp, color = Navy, fontWeight = FontWeight.Bold, maxLines = 1,
                )
            }
        } else {
            Text(tile.symbol, fontSize = 19.sp, softWrap = false, fontWeight = FontWeight.Black, color = if (selected) Color.White else Navy)
        }
        val badge = when {
            tile.special == TileSpecial.GOLDEN -> "⭐"
            tile.special == TileSpecial.CHAIN -> "💥"
            tile.special == TileSpecial.MYSTERY && tile.revealed -> "❓"
            else -> null
        }
        badge?.let { Text(it, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopStart).padding(3.dp)) }
    }
}

@Composable
private fun SelectionTray(game: GameState, beginner: Boolean = false) {
    val symbols = game.selectedAtoms.map { game.board[it.index].symbol }
    val recognized = if (symbols.size >= 2) {
        when (val result = SubstanceCatalog.recognize(Composition.fromSymbols(symbols))) {
            is Recognition.Recognized -> result.substance
            is Recognition.Ambiguous -> result.substances.firstOrNull()
            is Recognition.NotYetRecognized -> null
        }
    } else null
    // One height for both states, so the board does not change size under the player's finger.
    Card(Modifier.fillMaxWidth().height(66.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF7FF)), shape = RoundedCornerShape(13.dp)) {
        if (symbols.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 10.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                Text(stringResource(Res.string.hunt_select_neighbours), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = Navy)
                // New players get a starter molecule to try, so the first discovery comes quickly.
                if (beginner) {
                    Text(
                        stringResource(if (game.uniqueDiscoveries.isEmpty()) Res.string.tip_beginner else Res.string.tip_beginner_2),
                        fontSize = 11.sp, lineHeight = 14.sp, color = Coral, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(symbols.joinToString(" + "), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text("→", color = Navy.copy(alpha = .55f), fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp))
                if (recognized == null) {
                    Text(stringResource(Res.string.hunt_ready_to_review), color = Navy.copy(alpha = .65f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    val first = recognized.id !in game.uniqueDiscoveries
                    val preview = GameEngine.preview(game, recognized)
                    val points = preview.awarded
                    Column(horizontalAlignment = Alignment.End) {
                        Text(recognized.formula.withSubscripts(), fontWeight = FontWeight.Black, fontSize = 16.sp, lineHeight = 22.sp)
                        Text(recognized.displayName, fontSize = 10.sp, lineHeight = 14.sp, color = Navy.copy(alpha = .65f))
                        Text(
                            (if (preview.golden) "⭐×2 " else "") + pluralStringResource(Res.plurals.common_points_awarded, points, points),
                            fontSize = 10.sp, lineHeight = 14.sp, color = Green, fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentDiscoveries(game: GameState, onBurn: () -> Unit = {}) {
    val recent = game.discoveryHistory.asReversed().distinct().take(5).mapNotNull { id ->
        SubstanceCatalog.all.firstOrNull { it.id == id }
    }
    // Always takes its row, so the board does not shrink after the first discovery.
    Box(Modifier.fillMaxWidth().height(29.dp)) {
        if (recent.isNotEmpty() || game.burnableFuel != null) Row(
            Modifier.fillMaxWidth().padding(top = 5.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // A fuel found on this board can be burned once with the board's oxygen.
            game.burnableFuel?.let { fuel ->
                Text(
                    "🔥 " + stringResource(Res.string.burn_button, uk.edbetter.kemdaily.core.game.Fuels.substance(fuel).formula.withSubscripts()),
                    Modifier.clip(RoundedCornerShape(9.dp)).background(CatalystOrange).clickable(onClick = onBurn).padding(horizontal = 9.dp, vertical = 4.dp),
                    color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black,
                )
            }
            Text(stringResource(Res.string.hunt_stat_found), fontSize = 10.sp, color = Navy.copy(alpha = .55f), fontWeight = FontWeight.Bold)
            recent.forEach { substance ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(9.dp)) {
                    Text(substance.formula.withSubscripts(), Modifier.padding(horizontal = 9.dp, vertical = 4.dp), fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MissionDialog(game: GameState, viewModel: MainViewModel, nav: NavHostController, reducedMotion: Boolean = false) {
    val quip = remember { Quip.BOARD_MISSION.pick(null) }
    AlertDialog(
        onDismissRequest = {},
        icon = { DialogConfetti(reducedMotion) { Icon(Icons.Default.EmojiEvents, null, tint = Gold, modifier = Modifier.size(48.dp)) } },
        title = { Text(stringResource(Res.string.hunt_mission_complete_title), fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(quip), color = MysteryPurple, fontWeight = FontWeight.Bold)
                Text(
                    stringResource(
                        Res.string.hunt_mission_complete_text,
                        pluralStringResource(Res.plurals.hunt_found_substances, game.uniqueDiscoveries.size, game.uniqueDiscoveries.size),
                        pluralStringResource(Res.plurals.hunt_moves_remaining, game.movesRemaining, game.movesRemaining),
                        game.score,
                    ),
                )
                val card by viewModel.newCard.collectAsStateWithLifecycle()
                card?.let { ElementCardReveal(it) }
            }
        },
        confirmButton = { Button({ viewModel.dismissCard(); viewModel.continueMission() }) { Text(stringResource(Res.string.hunt_keep_discovering)) } },
        dismissButton = {
            val platform = LocalPlatformUi.current
            OutlinedButton({
                viewModel.finish()
                platform.showAdThen { nav.popBackStack() }
            }) { Text(stringResource(Res.string.hunt_finish)) }
        },
    )
}

@Composable
private fun DiscoveryDialog(
    game: GameState,
    viewModel: MainViewModel,
    newToBook: String? = null,
    sqGain: Pair<String, Int>? = null,
    reducedMotion: Boolean = false,
    quip: String? = null,
) {
    val discovery = game.lastDiscovery ?: return
    val item = discovery.substance
    val score = discovery.score
    Dialog(
        onDismissRequest = viewModel::dismissDiscovery,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp).widthIn(max = 430.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().background(Color(0xFFE9FAFF)).padding(top = 22.dp, bottom = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!reducedMotion) {
                        val celebrate = discovery.score.golden || discovery.completedReaction != null
                        Confetti(1, reducedMotion, Modifier.matchParentSize(), pieces = if (celebrate) 90 else 45)
                        Burst(if (celebrate) Gold else Green.copy(alpha = .6f), Modifier.matchParentSize(), sparks = if (celebrate) 34 else 18)
                    }
                    Text("🍃", fontSize = 34.sp, modifier = Modifier.align(Alignment.TopStart).padding(start = 20.dp))
                    Text("✨", fontSize = 28.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 20.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            stringResource(if (discovery.isFirst) Res.string.hunt_discovery_great else Res.string.hunt_discovery_again),
                            color = Navy, fontWeight = FontWeight.Black, fontSize = 24.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        CompositionGraphic(item)
                        Spacer(Modifier.height(10.dp))
                        Text(item.formula.withSubscripts(), color = Navy, fontWeight = FontWeight.Black, fontSize = 34.sp)
                        Text(item.displayName, color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(item.category.label, color = Navy.copy(alpha = .58f), fontSize = 11.sp)
                        quip?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = MysteryPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                        // The learning moment: this substance is new to the player and raises their Science Quotient.
                        if (newToBook == item.id) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "📖 " + stringResource(Res.string.discovery_new_page),
                                Modifier.clip(CircleShape).background(MysteryPurple).padding(horizontal = 12.dp, vertical = 4.dp),
                                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                            )
                        }
                        sqGain?.takeIf { it.first == item.id }?.let { (_, gain) ->
                            Text(
                                "🧠 " + stringResource(Res.string.sq_gain, gain),
                                color = MysteryPurple, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
                Card(
                    modifier = Modifier.padding(top = 14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE34E)),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        pluralStringResource(Res.plurals.common_points_awarded, score.awarded, score.awarded),
                        Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                        color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp,
                    )
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F9FB)),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Science, null, tint = Navy.copy(alpha = .7f), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(item.fact, color = Navy, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
                Text(
                    listOfNotNull(
                        pluralStringResource(Res.plurals.hunt_score_atoms, score.atoms, score.atoms),
                        pluralStringResource(Res.plurals.hunt_score_elements, score.elements, score.elements),
                        stringResource(Res.string.hunt_score_rarity, score.rarity),
                        if (score.streak > 0) stringResource(Res.string.hunt_score_streak, score.streak) else null,
                    ).joinToString(" · "),
                    color = Navy.copy(alpha = .55f), fontSize = 10.sp,
                )
                val bonuses = listOfNotNull(
                    if (score.golden) "⭐ " + stringResource(Res.string.discovery_golden) else null,
                    if (score.featured > 0) "🕵️ " + stringResource(Res.string.discovery_case_solved, score.featured) else null,
                    if (discovery.chainPairs > 0) "💥 " + stringResource(Res.string.hunt_msg_chain, discovery.chainPairs) + " +${score.chain}" else null,
                    if (discovery.precipitated) "⬇️ " + stringResource(Res.string.precipitate) else null,
                )
                if (bonuses.isNotEmpty()) {
                    Text(bonuses.joinToString("   "), color = Color(0xFFB07C00), fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 6.dp))
                }
                if (score.featured > 0) Riddles.of(item)?.let { riddle ->
                    Text("“$riddle”", color = Navy.copy(alpha = .7f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
                }
                discovery.completedReaction?.let { ReactionCompleteCard(it, reducedMotion) }
                Button(
                    viewModel::dismissDiscovery,
                    modifier = Modifier.fillMaxWidth().padding(18.dp).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                ) { Text(stringResource(Res.string.common_continue), fontWeight = FontWeight.Black, fontSize = 16.sp) }
            }
        }
    }
}

@Composable
private fun CompositionGraphic(substance: Substance) {
    val atoms = substance.composition.atoms.entries.flatMap { (symbol, count) -> List(count) { symbol } }.take(7)
    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp), verticalAlignment = Alignment.CenterVertically) {
        atoms.forEachIndexed { index, symbol ->
            if (index > 0) Box(Modifier.width(14.dp).height(4.dp).background(Color(0xFFBBC2C8)))
            Box(
                Modifier.size(if (index == atoms.lastIndex / 2) 48.dp else 42.dp)
                    .background(atomColors[symbol] ?: Sky, CircleShape)
                    .border(2.dp, Color.White.copy(alpha = .85f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(symbol, color = Navy, fontWeight = FontWeight.Black, fontSize = 13.sp) }
        }
    }
}

@Composable
private fun RulesDialog(onDismiss: () -> Unit) {
    val rules = listOf(
        stringResource(Res.string.hunt_rule_1),
        stringResource(Res.string.hunt_rule_2),
        stringResource(Res.string.hunt_rule_3),
        stringResource(Res.string.hunt_rule_4),
        stringResource(Res.string.hunt_rule_5),
        stringResource(Res.string.hunt_rule_6),
        stringResource(Res.string.hunt_rule_7),
        stringResource(Res.string.hunt_rule_8),
        stringResource(Res.string.hunt_rule_9),
        stringResource(Res.string.hunt_rule_10),
    )
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            Modifier.fillMaxWidth().padding(18.dp).heightIn(max = 760.dp).widthIn(max = 520.dp),
            shape = RoundedCornerShape(24.dp),
        ) {
            LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Sky, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(stringResource(Res.string.hunt_rules_title), fontWeight = FontWeight.Black, fontSize = 21.sp)
                            Text(stringResource(Res.string.hunt_rules_subtitle), color = Navy.copy(alpha = .62f), fontSize = 12.sp)
                        }
                    }
                }
                items(rules.size) { index ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(22.dp).background(Coral.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
                            Text((index + 1).toString(), color = Coral, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        Spacer(Modifier.width(9.dp))
                        Text(rules[index], fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
                item { HorizontalDivider(Modifier.padding(vertical = 5.dp)) }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFFBF3))) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(Res.string.hunt_scoring), fontWeight = FontWeight.Black, fontSize = 17.sp)
                            Text(stringResource(Res.string.hunt_scoring_formula), color = Green, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text(
                                stringResource(Res.string.hunt_scoring_legend),
                                color = Navy.copy(alpha = .68f), textAlign = TextAlign.Center, fontSize = 11.sp,
                            )
                        }
                    }
                }
                item {
                    Text(
                        stringResource(Res.string.hunt_formula_note),
                        color = Navy.copy(alpha = .65f), textAlign = TextAlign.Center, fontSize = 11.sp,
                    )
                }
                item { Button(onDismiss, Modifier.fillMaxWidth()) { Text(stringResource(Res.string.common_got_it)) } }
            }
        }
    }
}

@Composable
private fun SessionDiscoveriesDialog(game: GameState, onDismiss: () -> Unit) {
    val counts = game.discoveryHistory.groupingBy { it }.eachCount()
    val discoveries = game.discoveryHistory.distinct().mapNotNull { id ->
        SubstanceCatalog.all.firstOrNull { it.id == id }
    }
    val missionDiscoveries = discoveries.take(game.missionTarget)
    val extraDiscoveries = discoveries.drop(game.missionTarget)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            Modifier.fillMaxWidth().padding(18.dp).heightIn(max = 720.dp).widthIn(max = 500.dp),
            shape = RoundedCornerShape(24.dp),
        ) {
            LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, null, tint = Gold, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.hunt_discoveries_title), fontWeight = FontWeight.Black, fontSize = 22.sp)
                            Text(
                                listOf(
                                    pluralStringResource(Res.plurals.hunt_discoveries_mission, missionDiscoveries.size, missionDiscoveries.size),
                                    pluralStringResource(Res.plurals.hunt_discoveries_extra, extraDiscoveries.size, extraDiscoveries.size),
                                    pluralStringResource(Res.plurals.hunt_discoveries_total, game.discoveryHistory.size, game.discoveryHistory.size),
                                ).joinToString(" · "),
                                color = Navy.copy(alpha = .62f),
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                if (discoveries.isEmpty()) {
                    item {
                        Text(stringResource(Res.string.hunt_discoveries_empty), Modifier.padding(vertical = 24.dp), textAlign = TextAlign.Center)
                    }
                } else {
                    item { Text(stringResource(Res.string.hunt_mission_discoveries), color = Green, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp) }
                    items(missionDiscoveries, key = { "mission_${it.id}" }) { substance ->
                        DiscoverySummaryRow(substance, counts[substance.id] ?: 1)
                    }
                    if (extraDiscoveries.isNotEmpty()) {
                        item {
                            Text(
                                stringResource(Res.string.hunt_extra_discoveries),
                                modifier = Modifier.padding(top = 8.dp),
                                color = Coral,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp,
                            )
                        }
                        items(extraDiscoveries, key = { "extra_${it.id}" }) { substance ->
                            DiscoverySummaryRow(substance, counts[substance.id] ?: 1)
                        }
                    }
                }
                item { HorizontalDivider(Modifier.padding(vertical = 3.dp)) }
                item {
                    Button(onDismiss, Modifier.fillMaxWidth()) { Text(stringResource(Res.string.hunt_back_to_hunt)) }
                }
            }
        }
    }
}

@Composable
private fun DiscoverySummaryRow(substance: Substance, timesFound: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).background(atomColors[substance.composition.atoms.keys.first()] ?: Sky, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(substance.formula.withSubscripts(), color = Navy, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(substance.displayName, fontWeight = FontWeight.Bold)
            Text(substance.category.label, color = Navy.copy(alpha = .58f), fontSize = 11.sp)
        }
        Text("×$timesFound", color = Green, fontWeight = FontWeight.Black)
    }
}

internal fun String.withSubscripts(): String = buildString {
    this@withSubscripts.forEach { character ->
        append(
            when (character) {
                '0' -> '₀'; '1' -> '₁'; '2' -> '₂'; '3' -> '₃'; '4' -> '₄'
                '5' -> '₅'; '6' -> '₆'; '7' -> '₇'; '8' -> '₈'; '9' -> '₉'
                else -> character
            }
        )
    }
}

@Composable
private fun ResultDialog(game: GameState, viewModel: MainViewModel, nav: NavHostController, reducedMotion: Boolean = false) {
    val platform = LocalPlatformUi.current
    val challengeResult by viewModel.challengeResult.collectAsStateWithLifecycle()
    val shareable = viewModel.challengeFor(game)
    val measurer = rememberTextMeasurer()
    val quip = remember { (if (game.missionAchieved) Quip.BOARD_END_GREAT else Quip.BOARD_END).pick(null) }
    AlertDialog(
        onDismissRequest = {},
        icon = {
            if (game.missionAchieved) DialogConfetti(reducedMotion) { Icon(Icons.Default.Star, null, tint = Gold) }
            else Icon(Icons.Default.Star, null, tint = Gold)
        },
        title = { Text(stringResource(if (game.missionAchieved) Res.string.hunt_result_brilliant else Res.string.hunt_result_complete)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(quip), color = MysteryPurple, fontWeight = FontWeight.Bold)
                challengeResult?.let { result ->
                    val beaten = result.outcome == ChallengeCode.Outcome.BEATEN
                    Text(
                        challengeResultText(result),
                        color = if (result.outcome == ChallengeCode.Outcome.NOT_YET) Coral else Green,
                        fontWeight = if (beaten) FontWeight.Black else FontWeight.Bold,
                    )
                }
                Text(pluralStringResource(Res.plurals.hunt_result_summary, game.uniqueDiscoveries.size, game.score, game.uniqueDiscoveries.size))
                if (viewModel.isPerfect(game)) {
                    val perfect by viewModel.perfectBoards.collectAsStateWithLifecycle()
                    Box(Modifier.fillMaxWidth().height(70.dp), contentAlignment = Alignment.Center) {
                        Burst(Gold, Modifier.matchParentSize(), sparks = 40)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(Res.string.perfect_board), color = Navy, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            Text(stringResource(Res.string.perfect_count, perfect), color = Navy.copy(alpha = .6f), fontSize = 12.sp)
                        }
                    }
                }
                if (shareable != null) {
                    val sq by viewModel.sq.collectAsStateWithLifecycle()
                    OutlinedButton({ shareResultCard(platform, measurer, game, sq, viewModel.boardDate, shareable, viewModel) }, Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Share, null); Spacer(Modifier.width(6.dp)); Text(stringResource(Res.string.challenge_button))
                    }
                }
            }
        },
        confirmButton = {
            val platform = LocalPlatformUi.current
            Button({ platform.showAdThen { viewModel.start(game.mode, fresh = true) } }) { Text(stringResource(Res.string.hunt_play_again)) }
        },
        dismissButton = {
            val platform = LocalPlatformUi.current
            OutlinedButton({ platform.showAdThen { nav.popBackStack() } }) { Text(stringResource(Res.string.common_home)) }
        },
    )
}

/**
 * Confetti raining over a whole AlertDialog from its icon slot: the canvas is bigger than the slot
 * and the dialog's rounded surface clips it, so the pieces fall behind the title and text.
 */
@Composable
private fun DialogConfetti(reducedMotion: Boolean, icon: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        Confetti(1, reducedMotion, Modifier.requiredSize(360.dp, 520.dp).offset(y = 230.dp))
        icon()
    }
}

/** "245" or, when the challenge carries a time, "245 in 5:12". */
@Composable
private fun challengeTargetText(code: ChallengeCode): String =
    if (code.hasTime) stringResource(Res.string.challenge_target_time, code.score, ChallengeCode.formatTime(code.seconds))
    else code.score.toString()

@Composable
private fun challengeResultText(result: ChallengeResult): String {
    val target = challengeTargetText(result.target)
    return when (result.outcome) {
        ChallengeCode.Outcome.BEATEN -> stringResource(Res.string.challenge_beaten, target, result.attempt)
        ChallengeCode.Outcome.TIED ->
            if (result.target.hasTime) stringResource(Res.string.challenge_tied_time, target, result.attempt)
            else stringResource(Res.string.challenge_tied, target, result.attempt)
        ChallengeCode.Outcome.NOT_YET -> stringResource(Res.string.challenge_to_beat, result.attempt, target)
    }
}

private fun challengeDate(code: ChallengeCode): String = code.date.formatLocalized("d MMMM yyyy")

private fun challengeTimeNote(code: ChallengeCode): String =
    if (code.hasTime) "\n" + textNow(Res.string.challenge_time_note, ChallengeCode.formatTime(code.seconds)) else ""

private fun shareChallenge(platform: PlatformUi, code: ChallengeCode, viewModel: MainViewModel, summary: String? = null) {
    val message = when (code.mode) {
        ChallengeCode.Mode.BOARD -> Res.string.challenge_share_board
        ChallengeCode.Mode.SCIENCE -> Res.string.challenge_share_science
    }
    val text = (summary?.let { it + "\n\n" } ?: "") +
        textNow(message, code.score, code.count, challengeDate(code), code.url, code.code) +
        challengeTimeNote(code)
    if (platform.shareText(text, textNow(Res.string.challenge_button))) viewModel.challengeShared(code)
}

/** The code box (Home → Friend challenge, or a broken link) and the "Challenge accepted!" dialog. */
@Composable
private fun FriendChallengeDialog(viewModel: MainViewModel, play: (ChallengePlay) -> Unit) {
    val dialog by viewModel.challengeDialog.collectAsStateWithLifecycle()
    val platform = LocalPlatformUi.current
    when (val current = dialog) {
        null -> Unit
        is ChallengeDialog.Entry -> {
            var text by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = viewModel::dismissChallengeDialog,
                icon = { Icon(Icons.Default.Groups, null, tint = Navy) },
                title = { Text(stringResource(Res.string.challenge_enter_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(Res.string.challenge_enter_message))
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            singleLine = true,
                            placeholder = { Text(stringResource(Res.string.challenge_enter_hint)) },
                            isError = current.invalid,
                            supportingText = if (current.invalid) {
                                { Text(stringResource(Res.string.challenge_invalid)) }
                            } else {
                                null
                            },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        )
                    }
                },
                confirmButton = { Button({ viewModel.submitChallengeCode(text) }) { Text(stringResource(Res.string.challenge_play)) } },
                dismissButton = { TextButton(viewModel::dismissChallengeDialog) { Text(stringResource(Res.string.common_cancel)) } },
            )
        }
        is ChallengeDialog.Accept -> {
            val code = current.code
            val science = code.mode == ChallengeCode.Mode.SCIENCE
            val pastBoard = !science && code.date != viewModel.todayUtc()
            AlertDialog(
                onDismissRequest = viewModel::dismissChallengeDialog,
                icon = { Icon(Icons.Default.EmojiEvents, null, tint = Gold, modifier = Modifier.size(48.dp)) },
                title = { Text(stringResource(Res.string.challenge_accept_title), fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(
                                if (science) Res.string.challenge_accept_science else Res.string.challenge_accept_board,
                                challengeTargetText(code), challengeDate(code),
                            ),
                        )
                        Text(
                            stringResource(if (science) Res.string.challenge_count_science else Res.string.challenge_count_board, code.count),
                            fontSize = 13.sp, color = Navy.copy(alpha = .7f),
                        )
                        if (code.hasTime) {
                            Text(stringResource(Res.string.challenge_time_note, ChallengeCode.formatTime(code.seconds)), fontSize = 13.sp, color = Navy.copy(alpha = .7f))
                        }
                        if (pastBoard || science) {
                            Text(stringResource(if (science) Res.string.challenge_separate_note_science else Res.string.challenge_past_note), fontSize = 13.sp, color = Navy.copy(alpha = .7f))
                        }
                    }
                },
                confirmButton = { Button({ play(viewModel.acceptChallenge(code, current.source)) }) { Text(stringResource(Res.string.challenge_play)) } },
                dismissButton = { TextButton(viewModel::dismissChallengeDialog) { Text(stringResource(Res.string.common_cancel)) } },
            )
        }
    }
}

/**
 * Leaving a feature (back arrow, system back or its finish button) returns Home through an interstitial.
 * Ads never interrupt play, and AdMobInterstitial allows at most one every 30 seconds.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun rememberLeaveWithAd(nav: NavHostController): () -> Unit {
    val platform = LocalPlatformUi.current
    val leave: () -> Unit = remember(nav, platform) { { platform.showAdThen { nav.popBackStack() } } }
    BackHandler(onBack = leave)
    return leave
}

@Composable
private fun ScienceUncoveredScreen(nav: NavHostController, viewModel: MainViewModel, challenge: Boolean = false) {
    val leave = rememberLeaveWithAd(nav)
    val platform = LocalPlatformUi.current
    val savedBest by viewModel.scienceBestScore.collectAsStateWithLifecycle()
    val restoredRun = remember { viewModel.loadScienceRun(challenge) }
    val scienceChallengeResult by viewModel.scienceChallengeResult.collectAsStateWithLifecycle()
    // A Friend challenge run never changes the Science best score.
    fun recordBest(score: Int) { if (!challenge) viewModel.recordScienceBest(score) }
    // Play time (a friend-challenge tie-breaker) runs only while this screen is resumed.
    LifecycleResumeEffect(viewModel, challenge) {
        viewModel.resumeScienceClock(challenge)
        onPauseOrDispose { viewModel.pauseScienceClock() }
    }
    val todaysMysteries = remember { ScienceMysteries.forDay(restoredRun.date) }
    var mysteryOffset by remember { mutableStateOf(restoredRun.mysteryOffset) }
    var totalScore by remember { mutableStateOf(restoredRun.totalScore) }
    var lives by remember { mutableStateOf(restoredRun.lives) }
    var solvedCount by remember { mutableStateOf(restoredRun.solvedCount) }
    var mysteryNumber by remember { mutableStateOf(restoredRun.mysteryNumber) }
    var runOver by remember { mutableStateOf(restoredRun.runOver) }
    val mystery = todaysMysteries[mysteryOffset.coerceIn(0, todaysMysteries.lastIndex)]
    val lastOfToday = mysteryOffset >= todaysMysteries.lastIndex
    var visibleClues by remember(mysteryOffset) { mutableStateOf(if (mysteryOffset == restoredRun.mysteryOffset) restoredRun.visibleClues else 1) }
    var guessedLetters by remember(mysteryOffset) { mutableStateOf(if (mysteryOffset == restoredRun.mysteryOffset) restoredRun.guessedLetters else emptySet()) }
    var points by remember(mysteryOffset) { mutableStateOf(if (mysteryOffset == restoredRun.mysteryOffset) restoredRun.points else 100) }
    var wrongAnswers by remember(mysteryOffset) { mutableStateOf(if (mysteryOffset == restoredRun.mysteryOffset) restoredRun.wrongAnswers else 0) }
    var solved by remember(mysteryOffset) { mutableStateOf(mysteryOffset == restoredRun.mysteryOffset && restoredRun.solved) }
    var revealed by remember(mysteryOffset) { mutableStateOf(mysteryOffset == restoredRun.mysteryOffset && restoredRun.revealed) }
    var message by remember(mysteryOffset) { mutableStateOf<String?>(null) }
    // Whether this solve added a new exhibit to the Science Museum (and SQ).
    var newExhibit by remember(mysteryOffset) { mutableStateOf(false) }
    val rankUp by viewModel.rankUp.collectAsStateWithLifecycle()
    val sqState by viewModel.sq.collectAsStateWithLifecycle()
    rankUp?.let { rank -> RankUpDialog(rank, sqState.sq, false, viewModel::dismissRankUp) }
    val complete by remember(mysteryOffset) { derivedStateOf { solved || revealed } }
    val answerLength = mystery.normalizedAnswer.length
    // Game feel: sounds, haptics, shakes, pops and the lab assistant's jokes (ScienceFx.kt).
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val reducedMotion = settings.calmMotion
    var shakeTick by remember { mutableStateOf(0) }
    var celebrateTick by remember { mutableStateOf(0) }
    var scorePopTick by remember { mutableStateOf(0) }
    var scorePopPoints by remember { mutableStateOf(0) }
    var combo by remember(mysteryOffset) { mutableStateOf(0) }
    var quipRes by remember { mutableStateOf<StringResource?>(null) }
    fun say(quip: Quip) { quipRes = quip.pick(quipRes) }
    fun feel(moment: Moment, pitch: Double = 1.0) = Feedback.play(platform, moment, settings.sound, settings.vibration, pitch)
    fun celebrate(points: Int) {
        celebrateTick++
        scorePopPoints = points
        scorePopTick++
    }
    fun saveRun(
        storedVisibleClues: Int = visibleClues,
        storedGuessedLetters: Set<Char> = guessedLetters,
        storedPoints: Int = points,
        storedWrongAnswers: Int = wrongAnswers,
        storedSolved: Boolean = solved,
        storedRevealed: Boolean = revealed,
        storedRunOver: Boolean = runOver,
    ) {
        viewModel.saveScienceRun(
            ScienceRunSnapshot(
                date = restoredRun.date,
                mysteryOffset = mysteryOffset,
                totalScore = totalScore,
                lives = lives,
                solvedCount = solvedCount,
                mysteryNumber = mysteryNumber,
                visibleClues = storedVisibleClues,
                guessedLetters = storedGuessedLetters,
                points = storedPoints,
                wrongAnswers = storedWrongAnswers,
                solved = storedSolved,
                revealed = storedRevealed,
                runOver = storedRunOver,
            ),
            challenge,
        )
    }
    // Recover stuck saves: if all required letters are already guessed but solved wasn't persisted, mark solved now.
    androidx.compose.runtime.LaunchedEffect(mysteryOffset, guessedLetters) {
        if (!solved && !revealed && !runOver && mystery.normalizedAnswer.toSet().all { it in guessedLetters }) {
            solved = true
            saveRun(storedSolved = true)
        }
    }
    Scaffold(
        topBar = { AppBar(stringResource(if (challenge) Res.string.challenge_menu_title else Res.string.home_science_title), leave) },
        containerColor = Color(0xFFF4F7FB),
    ) { padding ->
        // Confetti over the whole screen when a mystery is cracked; it only draws, so taps go through.
        Confetti(celebrateTick, reducedMotion, Modifier.fillMaxSize().padding(padding).zIndex(1f))
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Navy),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) {
                                Text(
                                    stringResource(Res.string.science_run_score, rollingNumber(totalScore, reducedMotion)),
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                )
                                ScorePop(scorePopPoints, scorePopTick, reducedMotion, Modifier.padding(start = 90.dp))
                            }
                            HeartsRow(lives.coerceIn(0, ScienceMysteries.STARTING_LIVES), ScienceMysteries.STARTING_LIVES, reducedMotion)
                        }
                        Text(
                            stringResource(Res.string.science_run_status, mysteryOffset + 1, todaysMysteries.size, savedBest),
                            color = Color.White.copy(alpha = .62f),
                            fontSize = 10.sp,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                // From launch, each of the day's three mysteries has a role.
                                ScienceMysteries.slotFor(restoredRun.date, mysteryOffset)?.let { slot ->
                                    Text(
                                        stringResource(
                                            when (slot) {
                                                MysterySlot.WARM_UP -> Res.string.science_slot_warm_up
                                                MysterySlot.INVESTIGATION -> Res.string.science_slot_investigation
                                                MysterySlot.THINK_DEEPER -> Res.string.science_slot_think_deeper
                                            },
                                        ),
                                        color = Color.White.copy(alpha = .75f), fontWeight = FontWeight.Bold, fontSize = 11.sp,
                                    )
                                }
                                Text(mystery.category.localizedLabel().uppercase(), color = Gold, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.3.sp)
                                Text(mystery.category.localizedPrompt(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 25.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(rollingNumber(points, reducedMotion).toString(), color = Gold, fontWeight = FontWeight.Black, fontSize = 28.sp)
                                Text(stringResource(Res.string.science_possible_points), color = Color.White.copy(alpha = .62f), fontSize = 10.sp)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { points / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = if (points >= 55) Green else Coral,
                            trackColor = Color.White.copy(alpha = .15f),
                        )
                    }
                }
            }
            item {
                Box(contentAlignment = Alignment.Center) {
                Card(
                    Modifier.shake(shakeTick, reducedMotion),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AnswerTiles(mystery.answer, guessedLetters, complete, solved, reducedMotion)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(
                                Res.string.science_answer_shape,
                                pluralStringResource(Res.plurals.science_letter_count, answerLength, answerLength),
                                pluralStringResource(Res.plurals.science_word_count, mystery.wordCount, mystery.wordCount),
                            ),
                            color = Navy.copy(alpha = .55f),
                            fontSize = 11.sp,
                        )
                    }
                }
                // Floats over the card's corner, so it never shifts the keyboard.
                if (!complete) ComboChip(combo, reducedMotion, Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-12).dp))
                // Confetti over the answer when a mystery is cracked or a run ends well.
                if (celebrateTick > 0 && !reducedMotion) {
                    androidx.compose.runtime.key(celebrateTick) {
                        Burst(Gold, Modifier.matchParentSize(), sparks = 34)
                        Burst(Green, Modifier.matchParentSize(), sparks = 18)
                    }
                }
                }
            }
            item { QuipBubble(quipRes?.let { stringResource(it) }, reducedMotion) }
            items(visibleClues) { index ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (index == visibleClues - 1) Color(0xFFFFF3C9) else Color.White,
                    ),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(28.dp).background(Gold, CircleShape), contentAlignment = Alignment.Center) {
                            Text((index + 1).toString(), color = Navy, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.science_clue_number, index + 1), color = Navy.copy(alpha = .5f), fontWeight = FontWeight.Black, fontSize = 10.sp)
                            Text(mystery.clues[index], color = Navy, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
                        }
                    }
                }
            }
            if (!complete) {
                item {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEach { keyboardRow ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                                keyboardRow.forEach { letter ->
                                    val alreadyGuessed = letter in guessedLetters
                                    val inAnswer = letter in mystery.normalizedAnswer
                                    // Used keys stay coloured: green for a hit, coral for a miss.
                                    val keyColour = when {
                                        !alreadyGuessed -> Color.White
                                        inAnswer -> Green.copy(alpha = .22f)
                                        else -> Coral.copy(alpha = .16f)
                                    }
                                    Box(
                                        Modifier.size(width = 31.dp, height = 40.dp)
                                            .background(keyColour, RoundedCornerShape(8.dp))
                                            .border(1.dp, Navy.copy(alpha = .12f), RoundedCornerShape(8.dp))
                                            .clickable(enabled = !alreadyGuessed) {
                                                val updatedGuesses = guessedLetters + letter
                                                guessedLetters = updatedGuesses
                                                message = null
                                                if (letter in mystery.normalizedAnswer) {
                                                    combo++
                                                    if (mystery.normalizedAnswer.toSet().all { it in updatedGuesses }) {
                                                        solved = true
                                                        newExhibit = viewModel.mysterySolved(mystery.id)
                                                        if (wrongAnswers == 0) points += ScienceMysteries.PERFECT_BONUS
                                                        val updatedScore = totalScore + points
                                                        totalScore = updatedScore
                                                        solvedCount++
                                                        recordBest(updatedScore)
                                                        saveRun(storedGuessedLetters = updatedGuesses, storedSolved = true)
                                                        feel(Moment.GOLDEN)
                                                        celebrate(points)
                                                        say(if (wrongAnswers == 0) Quip.PERFECT else Quip.SOLVED)
                                                    } else {
                                                        saveRun(storedGuessedLetters = updatedGuesses)
                                                        feel(Moment.FOUND, comboPitch(combo))
                                                        // A joke every few hits keeps it fresh without nagging.
                                                        if (combo == 3 || combo == 5 || kotlin.random.Random.nextInt(4) == 0) say(Quip.CORRECT)
                                                    }
                                                } else {
                                                    combo = 0
                                                    shakeTick++
                                                    feel(Moment.MISS)
                                                    wrongAnswers++
                                                    points = (points - 10).coerceAtLeast(0)
                                                    val remainingLives = (lives - 1).coerceAtLeast(0)
                                                    lives = remainingLives
                                                    say(if (remainingLives == 1) Quip.LAST_LIFE else Quip.WRONG)
                                                    if (remainingLives == 0) {
                                                        say(Quip.RUN_OVER)
                                                        revealed = true
                                                        runOver = true
                                                        recordBest(totalScore)
                                                        saveRun(
                                                            storedGuessedLetters = updatedGuesses,
                                                            storedPoints = points,
                                                            storedWrongAnswers = wrongAnswers,
                                                            storedRevealed = true,
                                                            storedRunOver = true,
                                                        )
                                                    } else {
                                                        message = textNow(Res.string.science_letter_wrong, letter.toString())
                                                        saveRun(
                                                            storedGuessedLetters = updatedGuesses,
                                                            storedPoints = points,
                                                            storedWrongAnswers = wrongAnswers,
                                                        )
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            letter.toString(),
                                            color = when {
                                                !alreadyGuessed -> Navy
                                                inAnswer -> Green
                                                else -> Coral.copy(alpha = .6f)
                                            },
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            stringResource(Res.string.science_keyboard_hint),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            color = Navy.copy(alpha = .58f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                        )
                    }
                }
                message?.let { feedback ->
                    item { Text(feedback, color = Coral, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                visibleClues++
                                points = (points - 15).coerceAtLeast(0)
                                message = null
                                saveRun(storedVisibleClues = visibleClues, storedPoints = points)
                                feel(Moment.REPEAT)
                                say(Quip.CLUE)
                            },
                            enabled = visibleClues < mystery.clues.size,
                            modifier = Modifier.weight(1.35f),
                        ) { Text(stringResource(if (visibleClues < mystery.clues.size) Res.string.science_next_clue else Res.string.science_all_clues)) }
                        OutlinedButton(
                            onClick = {
                                points = 0
                                revealed = true
                                val remainingLives = (lives - 1).coerceAtLeast(0)
                                lives = remainingLives
                                if (remainingLives == 0) {
                                    runOver = true
                                    recordBest(totalScore)
                                }
                                saveRun(storedPoints = 0, storedRevealed = true, storedRunOver = remainingLives == 0)
                                combo = 0
                                feel(Moment.MISS)
                                say(if (remainingLives == 0) Quip.RUN_OVER else Quip.SKIP)
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text(stringResource(Res.string.science_skip)) }
                    }
                }
            } else {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (solved) Color(0xFFDDF8F2) else Color(0xFFFFE8E8)),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(
                                when {
                                    solved -> pluralStringResource(Res.plurals.science_solved, points, points)
                                    runOver -> pluralStringResource(Res.plurals.science_run_over, totalScore, totalScore)
                                    else -> stringResource(Res.string.science_revealed)
                                },
                                color = if (solved) Green else Coral,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                            )
                            if (wrongAnswers == 0 && solved) Text(pluralStringResource(Res.plurals.science_perfect_bonus, ScienceMysteries.PERFECT_BONUS, ScienceMysteries.PERFECT_BONUS), color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (solved && newExhibit) Text(stringResource(Res.string.museum_new, ScienceQuotient.PER_MYSTERY), color = MysteryPurple, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            if (runOver && lastOfToday && lives > 0) Text(pluralStringResource(Res.plurals.science_life_bonus, lives, lives * ScienceMysteries.LIFE_BONUS, lives), color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (wrongAnswers > 0 && solved) Text(pluralStringResource(Res.plurals.science_solved_after, wrongAnswers, wrongAnswers), color = Navy.copy(alpha = .62f), fontSize = 12.sp)
                            Text(mystery.story, color = Navy, lineHeight = 21.sp)
                            if (runOver) {
                                Text(pluralStringResource(Res.plurals.science_run_solved_count, solvedCount, solvedCount), color = Navy.copy(alpha = .62f), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            if (runOver) {
                                leave()
                            } else if (lastOfToday) {
                                val lifeBonus = lives * ScienceMysteries.LIFE_BONUS
                                totalScore += lifeBonus
                                runOver = true
                                recordBest(totalScore)
                                saveRun(storedRunOver = true)
                                feel(Moment.RANK_UP)
                                celebrate(lifeBonus)
                                say(Quip.RUN_OVER)
                            } else {
                                quipRes = null
                                val nextOffset = mysteryOffset + 1
                                val nextNumber = mysteryNumber + 1
                                mysteryOffset = nextOffset
                                mysteryNumber = nextNumber
                                viewModel.saveScienceRun(
                                    ScienceRunSnapshot(
                                        date = restoredRun.date,
                                        mysteryOffset = nextOffset,
                                        totalScore = totalScore,
                                        lives = lives,
                                        solvedCount = solvedCount,
                                        mysteryNumber = nextNumber,
                                    ),
                                    challenge,
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            when {
                                runOver -> stringResource(Res.string.science_back_home)
                                lastOfToday -> stringResource(Res.string.science_see_score)
                                solved -> stringResource(Res.string.science_next_mystery)
                                else -> pluralStringResource(Res.plurals.science_continue_lives, lives, lives)
                            },
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
                if (runOver) {
                    if (challenge) {
                        scienceChallengeResult?.let { result ->
                            item {
                                Text(
                                    challengeResultText(result),
                                    color = if (result.outcome == ChallengeCode.Outcome.NOT_YET) Coral else Green,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                    val finishedRun = ScienceRunSnapshot(
                        date = restoredRun.date, totalScore = totalScore, lives = lives,
                        solvedCount = solvedCount, runOver = true,
                    )
                    viewModel.scienceChallengeFor(finishedRun, challenge)?.let { code ->
                        item {
                            OutlinedButton({ shareChallenge(platform, code, viewModel) }, Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Share, null); Spacer(Modifier.width(6.dp)); Text(stringResource(Res.string.challenge_button))
                            }
                        }
                    }
                    if (challenge) {
                        item {
                            OutlinedButton(
                                {
                                    viewModel.restartScienceChallenge()
                                    nav.navigate(Routes.ScienceChallenge) { popUpTo(Routes.Home) }
                                },
                                Modifier.fillMaxWidth(),
                            ) { Text(stringResource(Res.string.hunt_play_again)) }
                        }
                    }
                }
                if (runOver && !challenge) {
                    // Perfect investigation: all three solved without losing a life.
                    if (solvedCount >= ScienceMysteries.PER_DAY && lives >= ScienceMysteries.STARTING_LIVES) {
                        item {
                            val count = remember { viewModel.recordPerfectInvestigation(restoredRun.date) }
                            PerfectInvestigationCard(count)
                        }
                    }
                    uk.edbetter.kemdaily.data.Connections.forDate(restoredRun.date)?.let { connection ->
                        item { ConnectionCard(restoredRun.date, connection, viewModel) }
                    }
                    uk.edbetter.kemdaily.data.SecretMysteries.forDate(restoredRun.date)?.let { secret ->
                        item { SecretMysteryCard(restoredRun.date, secret, viewModel) }
                    }
                    item {
                        Text(
                            stringResource(Res.string.science_done_today),
                            color = Navy.copy(alpha = .62f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppBar(title: String, back: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.ExtraBold) },
        navigationIcon = { IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.common_back)) } },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White, titleContentColor = Navy),
    )
}

@Composable
private fun FactScreen(nav: NavHostController) {
    val leave = rememberLeaveWithAd(nav)
    val platform = LocalPlatformUi.current
    val fact = remember { EverydayFacts.today().localized() }
    var selectedGuess by remember(fact.id) { mutableStateOf<Int?>(null) }
    var revealed by remember(fact.id) { mutableStateOf(false) }
    Scaffold(topBar = { AppBar(stringResource(Res.string.home_everyday_title), leave) }, containerColor = Color(0xFFF6F0E5)) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(if (revealed) Res.string.everyday_the_answer else Res.string.everyday_the_question),
                        color = Green,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(stringResource(Res.string.everyday_card_number, fact.number), color = Navy.copy(alpha = .55f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
            item {
                Image(
                    painter = painterResource(everydayArtwork(fact.id)),
                    contentDescription = fact.setup,
                    modifier = Modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            if (!revealed) {
                item {
                    Text(
                        fact.question,
                        modifier = Modifier.fillMaxWidth(),
                        color = Navy,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        lineHeight = 33.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                        Text(fact.setup, Modifier.fillMaxWidth().padding(16.dp), color = Navy.copy(alpha = .75f), lineHeight = 20.sp)
                    }
                }
                item {
                    Text(
                        stringResource(Res.string.everyday_quick_guess),
                        Modifier.fillMaxWidth().padding(top = 3.dp),
                        color = Navy.copy(alpha = .58f),
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                    )
                }
                items(fact.guesses.size) { index ->
                    val selected = selectedGuess == index
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedGuess = index },
                        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFDDF8F2) else Color.White),
                        shape = RoundedCornerShape(15.dp),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(28.dp).border(2.dp, if (selected) Green else Navy.copy(alpha = .25f), CircleShape)
                                    .background(if (selected) Green else Color.Transparent, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(fact.guesses[index], color = Navy, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Button(
                        onClick = { revealed = true },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Green),
                        shape = RoundedCornerShape(15.dp),
                    ) { Text(stringResource(Res.string.everyday_show_me), fontWeight = FontWeight.Black) }
                }
            } else {
                selectedGuess?.let { guess ->
                    item {
                        Text(
                            stringResource(if (guess == fact.correctGuess) Res.string.everyday_spot_on else Res.string.everyday_not_quite),
                            color = if (guess == fact.correctGuess) Green else Coral,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                item {
                    Text(
                        fact.answerHeadline,
                        modifier = Modifier.fillMaxWidth(),
                        color = Navy,
                        fontWeight = FontWeight.Black,
                        fontSize = 25.sp,
                        lineHeight = 31.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(stringResource(Res.string.everyday_chemistry_underneath), color = Gold, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.1.sp)
                            Text(fact.chemistryTags, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(fact.explanation, color = Color.White.copy(alpha = .88f), lineHeight = 21.sp)
                            HorizontalDivider(color = Color.White.copy(alpha = .14f))
                            Text(fact.equation, color = Gold, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                if (fact.tryIt != null) {
                    item {
                        InfoCard(
                            stringResource(Res.string.everyday_try_it, fact.tryIt) +
                                (fact.safety?.let { "\n\n" + stringResource(Res.string.everyday_safety, it) } ?: ""),
                            Icons.Default.Science, Color(0xFFFFEABB),
                        )
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        OutlinedButton(
                            onClick = { selectedGuess = null; revealed = false },
                            modifier = Modifier.weight(1f),
                        ) { Text(stringResource(Res.string.everyday_ask_again)) }
                        Button(onClick = { leave() }, modifier = Modifier.weight(1f)) { Text(stringResource(Res.string.everyday_got_it)) }
                    }
                }
            }
        }
    }
}

private fun everydayArtwork(id: String): DrawableResource = when (id) {
    "antacid" -> Res.drawable.everyday_art_antacid
    "apple_brown" -> Res.drawable.everyday_art_apple_brown
    "avocado_brown" -> Res.drawable.everyday_art_avocado_brown
    "baking_powder", "yeast_bread" -> Res.drawable.everyday_art_baking_powder_yeast
    "baking_soda_vinegar" -> Res.drawable.everyday_art_baking_soda_vinegar
    "banana_brown" -> Res.drawable.everyday_art_banana_brown
    "battery" -> Res.drawable.everyday_art_battery
    "bleach" -> Res.drawable.everyday_art_bleach
    "bleach_disinfect" -> Res.drawable.everyday_art_bleach_disinfect
    "bread_stale" -> Res.drawable.everyday_art_bread_stale
    "cake_rise" -> Res.drawable.everyday_art_cake_rise
    "chilli_after" -> Res.drawable.everyday_art_chilli_after
    "chilli_heat" -> Res.drawable.everyday_art_chilli_heat
    "coffee_aroma" -> Res.drawable.everyday_art_coffee_aroma
    "cold_can" -> Res.drawable.everyday_art_cold_can
    "descale" -> Res.drawable.everyday_art_descale
    "dishwasher" -> Res.drawable.everyday_art_dishwasher
    "egg_white", "egg_yolk" -> Res.drawable.everyday_art_egg_cheese
    "fireworks" -> Res.drawable.everyday_art_fireworks
    "fizzy_drink" -> Res.drawable.everyday_art_fizzy_drink
    "garlic_smell", "mint_cool", "mustard", "pepper_aroma" -> Res.drawable.everyday_art_flavour_aroma
    "fluoride" -> Res.drawable.everyday_art_fluoride
    "fluoride_varnish" -> Res.drawable.everyday_art_fluoride_varnish
    "glow_stick" -> Res.drawable.everyday_art_glow_stick
    "hard_water", "shower_scale" -> Res.drawable.everyday_art_hard_water
    "ice_slippery" -> Res.drawable.everyday_art_ice_slippery
    "led" -> Res.drawable.everyday_art_led
    "lemon_sour" -> Res.drawable.everyday_art_lemon_sour
    "caramel", "meat_brown" -> Res.drawable.everyday_art_meat_caramel
    "cheese", "milk_curdle" -> Res.drawable.everyday_art_milk_curdle
    "onion_storage", "onion_tears" -> Res.drawable.everyday_art_onion_tears
    "orange_peel" -> Res.drawable.everyday_art_orange_peel
    "nail_polish", "paint_dry" -> Res.drawable.everyday_art_paint_nailpolish
    "perfume", "perfume_heat" -> Res.drawable.everyday_art_perfume
    "red_cabbage", "tea_lemon" -> Res.drawable.everyday_art_red_cabbage
    "redox_apple" -> Res.drawable.everyday_art_redox_apple
    "rust", "rust_protection" -> Res.drawable.everyday_art_rust
    "salt_ice" -> Res.drawable.everyday_art_salt_ice
    "salt_pasta" -> Res.drawable.everyday_art_salt_pasta
    "soap_bubbles" -> Res.drawable.everyday_art_soap_bubbles
    "detergent_grease", "soap_oil" -> Res.drawable.everyday_art_soap_grease
    "soap_ph" -> Res.drawable.everyday_art_soap_ph
    "static_shock" -> Res.drawable.everyday_art_static_shock
    "steam_burn" -> Res.drawable.everyday_art_steam_burn
    "toast_brown" -> Res.drawable.everyday_art_toast_brown
    "tooth_decay" -> Res.drawable.everyday_art_tooth_decay
    "yogurt" -> Res.drawable.everyday_art_yogurt
    else -> Res.drawable.everyday_art_everyday_mixed
}

@Composable
private fun InfoCard(text: String, icon: ImageVector, color: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(16.dp)) { Icon(icon, null, tint = Color(0xFFE48600)); Spacer(Modifier.width(12.dp)); Text(text, lineHeight = 20.sp) }
    }
}

private fun familyColor(family: String): Color = when (family) {
    "Alkali metals" -> Color(0xFFFFB4A2)
    "Alkaline-earth metals" -> Color(0xFFFFD58A)
    "Transition metals" -> Color(0xFFB9D7F7)
    "Post-transition metals" -> Color(0xFFC9E4C5)
    "Metalloids" -> Color(0xFFB7ECE7)
    "Reactive nonmetals" -> Color(0xFFFFE49A)
    "Halogens" -> Color(0xFFBDE9B6)
    "Noble gases" -> Color(0xFFD4C8FF)
    "Lanthanides" -> Color(0xFFFFC4DE)
    "Actinides" -> Color(0xFFF2C6F7)
    else -> Sky
}

@Composable
private fun ElementOfDayScreen(nav: NavHostController, viewModel: MainViewModel) {
    val leave = rememberLeaveWithAd(nav)
    val element = remember { ElementOfDay.today() }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val guesses by viewModel.elementGuesses.collectAsStateWithLifecycle()
    val todayGuess = guesses[viewModel.todayUtc()]
    val collected = guesses.values.map { it.symbol }.toSet()
    val tint = familyColor(element.family)
    Scaffold(topBar = { AppBar(stringResource(Res.string.home_element_title), leave) }, containerColor = Color(0xFFFFF5F1)) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            item {
                Text(stringResource(Res.string.element_todays), color = Coral, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.5.sp)
            }
            if (todayGuess == null) {
                item { ElementGuessCard(element, tint) { choice -> viewModel.recordElementGuess(choice.symbol, choice == element) } }
            } else {
                item {
                    val correct = todayGuess.correct
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (correct) Color(0xFFDDF8F2) else Color(0xFFFFE8E8)),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(
                            stringResource(if (correct) Res.string.element_correct else Res.string.element_wrong, element.name),
                            Modifier.fillMaxWidth().padding(14.dp),
                            color = if (correct) Green else Coral, fontWeight = FontWeight.Bold,
                        )
                    }
                }
                item { ElementTileRow(element, tint, animate = !settings.calmMotion) }
                item {
                    Text(
                        listOfNotNull(
                            localizedFamily(element.family), localizedState(element.state),
                            stringResource(Res.string.element_made_in_lab).takeIf { element.atomicNumber >= 93 },
                            stringResource(Res.string.element_period, element.period), localizedGroup(element.group),
                        ).joinToString(" · "),
                        color = Navy.copy(alpha = .7f), fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    )
                }
                item { ElementFactsCard(element) }
                item { ElementStoryCard(stringResource(Res.string.element_remember_it), element.story.hook, Icons.Default.Lightbulb, Gold, highlight = true) }
                item { ElementStoryCard(stringResource(Res.string.element_how_found), element.story.discovery, Icons.Default.Science, Coral) }
                item { ElementStoryCard(stringResource(Res.string.element_where_meet), element.story.uses, Icons.Default.Home, Green) }
                val compounds = ElementOfDay.compounds(element)
                if (compounds.isNotEmpty()) item { ElementCompoundsCard(compounds) }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(Res.string.element_collection), color = Navy, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                                Text(stringResource(Res.string.element_collection_count, collected.size, ElementOfDay.all.size), color = Coral, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                            MiniPeriodicTable(element, collected)
                            Text(
                                stringResource(Res.string.element_collection_hint),
                                color = Navy.copy(alpha = .55f), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    stringResource(Res.string.element_new_daily),
                    Modifier.fillMaxWidth(), color = Navy.copy(alpha = .55f), textAlign = TextAlign.Center, fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun ElementGuessCard(element: DailyElement, tint: Color, onGuess: (DailyElement) -> Unit) {
    val options = remember { ElementOfDay.guessOptions() }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(64.dp).background(tint, RoundedCornerShape(16.dp))
                        .border(2.dp, Navy.copy(alpha = .18f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) { Text("?", color = Navy, fontWeight = FontWeight.Black, fontSize = 34.sp) }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(stringResource(Res.string.element_which_am_i), color = Navy, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Text(
                        listOf(
                            localizedFamily(element.family),
                            stringResource(Res.string.element_period, element.period),
                            localizedGroup(element.group),
                        ).joinToString(" · "),
                        color = Navy.copy(alpha = .6f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3C9)), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(14.dp)) {
                    Icon(Icons.Default.Lightbulb, null, tint = Gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(ElementOfDay.maskedClue(element), color = Navy, fontWeight = FontWeight.Bold, lineHeight = 21.sp)
                }
            }
            options.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { option ->
                        OutlinedButton(
                            { onGuess(option) },
                            Modifier.weight(1f).heightIn(min = 52.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) { Text("${option.name} (${option.symbol})", color = Navy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
                    }
                }
            }
            Text(
                stringResource(Res.string.element_first_guess_counts),
                color = Navy.copy(alpha = .55f), fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun ElementTileRow(element: DailyElement, tint: Color, animate: Boolean) {
    val tileDescription = stringResource(
        Res.string.element_tile_description,
        element.name,
        element.symbol,
        element.atomicNumber,
        element.atomicWeight,
        element.core.orEmpty() + " " + element.configuration.joinToString(" ") { "${it.first} ${it.second}" },
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(
            Modifier.weight(1f).aspectRatio(1f)
                .background(tint, RoundedCornerShape(22.dp))
                .border(3.dp, Navy.copy(alpha = .18f), RoundedCornerShape(22.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .semantics {
                    contentDescription = tileDescription
                },
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(element.atomicNumber.toString(), color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp, modifier = Modifier.weight(1f))
                Text(element.atomicWeight, color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                Text(element.symbol, color = Navy, fontWeight = FontWeight.Black, fontSize = 52.sp)
            }
            Text(
                buildAnnotatedString {
                    element.core?.let(::append)
                    element.configuration.forEachIndexed { index, (subshell, count) ->
                        if (index > 0) append(" ")
                        append(subshell)
                        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 8.sp)) { append(count.toString()) }
                    }
                },
                color = Navy, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 2,
            )
            Text(element.name.lowercase(), color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        }
        val shells = remember(element) { ElementOfDay.electronShells(element.atomicNumber) }
        val outer = remember(element) { ElementOfDay.outerSubshell(element.atomicNumber) }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            AtomModel(shells, outer.second, tint, animate = animate, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
            Text(
                stringResource(Res.string.element_outer_electrons, "${outer.first}${"spdf"[outer.second]}"),
                color = Navy.copy(alpha = .6f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ElementFactsCard(element: DailyElement) {
    val facts = ElementFactsTable.bySymbol[element.symbol]
    val densityUnit = if (element.state == "Gas") "g/L" else "g/cm³"
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            facts?.picture?.let { picture ->
                Image(
                    painterResource(picture), contentDescription = stringResource(Res.string.element_picture_description, element.name),
                    modifier = Modifier.width(76.dp).height(120.dp), contentScale = ContentScale.Fit,
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FactLine(Icons.Default.Thermostat, stringResource(Res.string.element_melts), facts?.meltingC?.let { "$it °C" })
                FactLine(Icons.Default.LocalFireDepartment, stringResource(Res.string.element_boils), facts?.boilingC?.let { "$it °C" })
                FactLine(Icons.Default.Scale, stringResource(Res.string.element_density), facts?.density?.let { "$it $densityUnit" })
                FactLine(Icons.Default.CalendarMonth, stringResource(Res.string.element_discovered), facts?.discovered)
            }
        }
    }
}

@Composable
private fun FactLine(icon: ImageVector, label: String, value: String?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Coral, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Navy.copy(alpha = .6f), fontSize = 13.sp, modifier = Modifier.width(84.dp))
        Text(value ?: stringResource(Res.string.element_not_measured), color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun ElementCompoundsCard(compounds: List<Substance>) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(Res.string.element_in_things_you_know), color = ScienceBlue, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.1.sp)
            compounds.forEach { substance ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(substance.formula.withSubscripts(), color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp, modifier = Modifier.width(92.dp))
                    Text(substance.displayName, color = Navy, modifier = Modifier.weight(1f))
                    if (substance.isPlayable) {
                        Text(
                            stringResource(Res.string.element_on_the_board),
                            Modifier.clip(CircleShape).background(Color(0xFFDDF8F2)).padding(horizontal = 8.dp, vertical = 3.dp),
                            color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

private class CloudPoint(val x: Float, val y: Float, val size: Float, val phase: Float, val outer: Boolean)

/** A normally distributed number (Box–Muller), which Kotlin's shared Random lacks. */
private fun kotlin.random.Random.nextGaussian(): Double =
    kotlin.math.sqrt(-2 * kotlin.math.ln(1 - nextDouble())) * cos(2 * PI * nextDouble())

/**
 * Schrödinger-style electron cloud: each dot is a likely place to find an electron. Inner electrons form
 * a soft spherical haze; the outermost subshell is drawn in its orbital shape (s sphere, p dumbbell,
 * d cloverleaf, f six lobes) as the 2D projection |cos(lθ)|.
 */
private fun electronCloud(shells: List<Int>, outerL: Int, seed: Int): List<CloudPoint> {
    val random = kotlin.random.Random(seed)
    val points = mutableListOf<CloudPoint>()
    val shellCount = shells.size
    // Inner haze: denser near the nucleus, one soft band per shell.
    shells.forEachIndexed { index, electrons ->
        repeat((25 + electrons * 4).coerceAtMost(140)) {
            val angle = random.nextDouble() * 2 * PI
            val radius = ((index + .7f) / (shellCount + .5f) * .8f + random.nextGaussian().toFloat() * .05f).coerceIn(.1f, .85f)
            points += CloudPoint(
                (radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat(),
                .5f + random.nextFloat() * .5f, random.nextFloat() * 2f * PI.toFloat(), outer = false,
            )
        }
    }
    // Outer orbital lobes.
    repeat(700) {
        val angle = random.nextDouble() * 2 * PI
        val lobe = if (outerL == 0) 1.0 else kotlin.math.abs(cos(outerL * angle))
        val radius = if (outerL == 0) {
            (.55 + random.nextGaussian() * .14).coerceIn(.15, 1.0)
        } else {
            .18 + .82 * lobe * kotlin.math.sqrt(random.nextDouble())
        }
        if (outerL > 0 && radius < .2 + random.nextDouble() * .1) return@repeat
        points += CloudPoint(
            (radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat(),
            .6f + random.nextFloat() * .9f, random.nextFloat() * 2f * PI.toFloat(), outer = true,
        )
    }
    return points
}

@Composable
private fun AtomModel(shells: List<Int>, outerL: Int, nucleusColor: Color, animate: Boolean, modifier: Modifier) {
    val cloud = remember(shells, outerL) { electronCloud(shells, outerL, shells.sum()) }
    val time = if (animate) {
        val transition = rememberInfiniteTransition(label = "cloud")
        transition.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(30_000, easing = LinearEasing)),
            label = "time",
        ).value
    } else 0f
    val orbitalName = "spdf"[outerL.coerceIn(0, 3)]
    val cloudDescription = stringResource(Res.string.element_cloud_description, shells.joinToString(", "), orbitalName.toString())
    Canvas(
        modifier.semantics {
            contentDescription = cloudDescription
        },
    ) {
        val centre = this.center
        val scale = size.minDimension / 2f * .92f
        val dot = size.minDimension / 170f
        drawCircle(
            Brush.radialGradient(listOf(Sky.copy(alpha = .35f), Color.Transparent), centre, scale),
            scale, centre,
        )
        val turn = time * 2f * PI.toFloat()
        val cosT = cos(turn)
        val sinT = sin(turn)
        cloud.forEach { point ->
            val (x, y) = if (point.outer) (point.x * cosT - point.y * sinT) to (point.x * sinT + point.y * cosT) else point.x to point.y
            val shimmer = .3f + .7f * ((sin(point.phase + turn * 8f) + 1f) / 2f)
            drawCircle(
                (if (point.outer) Coral else Color(0xFF2F7DD1)).copy(alpha = shimmer * if (point.outer) .7f else .35f),
                dot * point.size,
                Offset(centre.x + x * scale, centre.y + y * scale),
            )
        }
        drawCircle(
            Brush.radialGradient(listOf(Color.White, nucleusColor, Navy.copy(alpha = .6f)), centre, scale * .1f),
            scale * .09f, centre,
        )
    }
}

@Composable
private fun ElementStoryCard(label: String, text: String, icon: ImageVector, accent: Color, highlight: Boolean = false) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (highlight) Color(0xFFFFF3C9) else Color.White),
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp)) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, color = accent, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.1.sp)
                Text(
                    text, color = Navy,
                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
                    fontSize = if (highlight) 17.sp else 15.sp, lineHeight = if (highlight) 23.sp else 21.sp,
                )
            }
        }
    }
}

@Composable
private fun MiniPeriodicTable(selected: DailyElement, collected: Set<String>) {
    val cells = remember { ElementOfDay.all.associateBy(ElementOfDay::position) }
    val collectedSuffix = stringResource(Res.string.element_collected)
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        for (row in 0..9) {
            if (row == 7) { Spacer(Modifier.height(5.dp)); continue }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                for (column in 0..17) {
                    val element = cells[TablePosition(row, column)]
                    Box(Modifier.weight(1f).aspectRatio(1f)) {
                        if (element != null) {
                            val isSelected = element == selected
                            Box(
                                Modifier.fillMaxSize()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        when {
                                            isSelected -> Coral
                                            element.symbol in collected -> familyColor(element.family)
                                            else -> Navy.copy(alpha = .07f)
                                        },
                                    )
                                    .semantics {
                                        contentDescription = element.name + if (element.symbol in collected) collectedSuffix else ""
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardScreen(nav: NavHostController, viewModel: MainViewModel) {
    val leave = rememberLeaveWithAd(nav)
    val entries by viewModel.scienceLeaderboard.collectAsStateWithLifecycle()
    val cloud by viewModel.scienceCloud.collectAsStateWithLifecycle()
    val today = viewModel.todayUtc()
    val weekStart = viewModel.currentWeekStartUtc()
    val weekEnd = weekStart.plusDays(6)
    val run = remember { viewModel.loadScienceRun() }
    val history by viewModel.dailyHistory.collectAsStateWithLifecycle()
    val board = history[today]
    val localDailyTotals = remember(entries, history) {
        val scienceByDate = entries.associateBy { it.date }
        (scienceByDate.keys + history.keys).distinct().map { date ->
            LocalDailyTotal(date, scienceByDate[date], history[date])
        }.sortedWith(
            compareByDescending<LocalDailyTotal> { it.score }
                .thenByDescending { it.science?.mysteriesSolved ?: 0 },
        )
    }
    var showWeekly by remember { mutableStateOf(false) }
    val visibleRankings = if (showWeekly) cloud.weeklyRankings else cloud.rankings
    val currentWeekTotals = localDailyTotals.filter { !it.date.isBefore(weekStart) && !it.date.isAfter(weekEnd) }
    val displayedBoardScore = if (showWeekly) currentWeekTotals.sumOf { it.molecule?.score ?: 0 } else board?.score ?: 0
    val displayedScienceScore = if (showWeekly) currentWeekTotals.sumOf { it.science?.score ?: 0 } else if (run.runOver) run.totalScore else 0
    var editNickname by remember { mutableStateOf(false) }
    var nicknameDraft by remember(cloud.nickname) { mutableStateOf(cloud.nickname) }
    Scaffold(topBar = { AppBar(stringResource(Res.string.champions_title), leave) }, containerColor = Color(0xFFF4FCFF)) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(Sky, CircleShape), contentAlignment = Alignment.Center) {
                            if (cloud.connecting) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Navy)
                            else Icon(Icons.Default.Science, null, tint = Navy)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            val defaultPlayer = stringResource(Res.string.champions_default_player)
                            Text(cloud.nickname.ifBlank { defaultPlayer }, color = Navy, fontWeight = FontWeight.Black)
                            Text(cloud.message, color = Navy.copy(alpha = .6f), fontSize = 10.sp, lineHeight = 14.sp)
                        }
                        if (cloud.online) {
                            IconButton({ nicknameDraft = cloud.nickname; editNickname = true }) {
                                Icon(Icons.Default.Edit, stringResource(Res.string.champions_edit_nickname), tint = Coral)
                            }
                        } else {
                            IconButton(viewModel::refreshScienceLeaderboard) {
                                Icon(Icons.Default.Refresh, stringResource(Res.string.champions_retry), tint = Coral)
                            }
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showWeekly = false },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!showWeekly) Navy else Color.White,
                            contentColor = if (!showWeekly) Color.White else Navy,
                        ),
                    ) { Text(stringResource(Res.string.champions_today), fontWeight = FontWeight.Black) }
                    Button(
                        onClick = { showWeekly = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showWeekly) Navy else Color.White,
                            contentColor = if (showWeekly) Color.White else Navy,
                        ),
                    ) { Text(stringResource(Res.string.champions_this_week), fontWeight = FontWeight.Black) }
                }
            }
            if (visibleRankings.isEmpty()) {
                item {
                    Text(
                        stringResource(
                            if (!cloud.online) Res.string.champions_scores_need_firebase
                            else if (showWeekly) Res.string.champions_no_scores_week
                            else Res.string.champions_no_scores_today,
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        color = Navy.copy(alpha = .62f),
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                items(visibleRankings.size) { index ->
                    val entry = visibleRankings[index]
                    val isPlayer = entry.playerId == cloud.playerId
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isPlayer) Color(0xFFFFF3C9) else Color.White),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(42.dp).background(if (entry.rank <= 3) Gold else Sky, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) { Text("#${entry.rank}", color = Navy, fontWeight = FontWeight.Black) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (isPlayer) stringResource(Res.string.champions_you, entry.displayName) else entry.displayName, fontWeight = FontWeight.Bold)
                                Text(
                                    stringResource(Res.string.champions_entry_scores, entry.moleculeScore, entry.scienceScore),
                                    color = Navy.copy(alpha = .6f), fontSize = 11.sp,
                                )
                            }
                            Text(entry.score.toString(), color = Green, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        }
                    }
                }
            }
            item {
                Text(stringResource(Res.string.champions_your_score), modifier = Modifier.padding(top = 8.dp), color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(
                                    if (showWeekly) Res.string.champions_week_total
                                    else if (board != null && run.runOver) Res.string.champions_todays_total
                                    else Res.string.champions_today_so_far,
                                ),
                                color = Gold,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                            )
                            Text(
                                stringResource(
                                    Res.string.champions_today_breakdown,
                                    displayedBoardScore.toString(),
                                    displayedScienceScore.toString(),
                                ),
                                color = Color.White.copy(alpha = .7f),
                                fontSize = 12.sp,
                            )
                        }
                        Text((displayedBoardScore + displayedScienceScore).toString(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 32.sp)
                    }
                }
            }
            // Today's entry is the "Your score" card above; this is the phone's record of earlier days.
            val pastDays = localDailyTotals.filter { it.date.isBefore(today) }.sortedByDescending { it.date }.take(7)
            if (pastDays.isNotEmpty()) {
                item {
                    Text(stringResource(Res.string.champions_past_days), modifier = Modifier.padding(top = 8.dp), color = Navy.copy(alpha = .7f), fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                items(pastDays.size) { index ->
                    val total = pastDays[index]
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(total.date.formatLocalized("d MMM yyyy"), color = Navy, fontSize = 12.sp, modifier = Modifier.width(96.dp))
                        Text(
                            stringResource(Res.string.champions_entry_scores, total.molecule?.score ?: 0, total.science?.score ?: 0),
                            color = Navy.copy(alpha = .55f), fontSize = 11.sp, modifier = Modifier.weight(1f),
                        )
                        Text(total.score.toString(), color = Green, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        }
    }
    if (editNickname) {
        AlertDialog(
            onDismissRequest = { editNickname = false },
            title = { Text(stringResource(Res.string.champions_choose_name)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.champions_nickname_note), color = Navy.copy(alpha = .7f))
                    OutlinedTextField(
                        value = nicknameDraft,
                        onValueChange = { if (it.length <= 16) nicknameDraft = it },
                        label = { Text(stringResource(Res.string.champions_nickname_label)) },
                        supportingText = { Text(stringResource(Res.string.champions_nickname_support)) },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.updatePlayerNickname(nicknameDraft); editNickname = false }) { Text(stringResource(Res.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { editNickname = false }) { Text(stringResource(Res.string.common_cancel)) } },
        )
    }
}

@Composable
private fun DailyHistoryScreen(nav: NavHostController, viewModel: MainViewModel) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.refreshDailyHistory() }
    val history by viewModel.dailyHistory.collectAsStateWithLifecycle()
    val scienceRuns by viewModel.scienceLeaderboard.collectAsStateWithLifecycle()
    val scienceDates = scienceRuns.map { it.date }.toSet()
    val elementGuesses by viewModel.elementGuesses.collectAsStateWithLifecycle()
    val elementDates = elementGuesses.values.filter { it.correct }.map { it.date }.toSet()
    val today = viewModel.todayUtc()
    // A day counts when the Molecule Board or Science Uncovered is finished, or today's element is guessed.
    val summary = DailyHistory.streaks(history.keys + scienceDates + elementDates, today)
    val currentMonth = today.yearMonth()
    val firstMonth = history.keys.minOrNull()?.yearMonth()?.takeIf { it < currentMonth } ?: currentMonth
    var month by remember { mutableStateOf(currentMonth) }
    val recent = history.values.sortedByDescending { it.date }.take(14)
    Scaffold(topBar = { AppBar(stringResource(Res.string.streak_title), { nav.popBackStack() }) }, containerColor = Color(0xFFF4FCFF)) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Coral.copy(alpha = .13f)), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalFireDepartment, null, tint = Coral, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    when (summary.current) {
                                        0 -> stringResource(Res.string.streak_none)
                                        else -> pluralStringResource(Res.plurals.streak_days, summary.current, summary.current)
                                    },
                                    color = Navy, fontWeight = FontWeight.Black, fontSize = 24.sp,
                                )
                                Text(
                                    when {
                                        summary.playedToday -> stringResource(Res.string.streak_played_today)
                                        summary.current > 0 -> stringResource(Res.string.streak_keep_going)
                                        else -> stringResource(Res.string.streak_start)
                                    },
                                    color = Navy.copy(alpha = .7f), fontSize = 12.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatPill(stringResource(Res.string.streak_best), summary.longest.toString(), Modifier.weight(1f))
                            StatPill(stringResource(Res.string.streak_days_played), summary.daysPlayed.toString(), Modifier.weight(1f))
                            StatPill(stringResource(Res.string.streak_best_score), history.values.maxOfOrNull { it.score }?.toString() ?: "–", Modifier.weight(1f))
                        }
                        if (!summary.playedToday) {
                            Spacer(Modifier.height(12.dp))
                            Button(
                                { nav.navigate(Routes.Daily) },
                                Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Green),
                            ) { Text(stringResource(Res.string.streak_play_today)) }
                        }
                    }
                }
            }
            item {
                StreakCalendar(
                    month = month,
                    days = DailyHistory.monthGrid(month, history, today),
                    scienceDates = scienceDates,
                    elementDates = elementDates,
                    canGoBack = month > firstMonth,
                    canGoForward = month < currentMonth,
                    onBack = { month = month.minusMonth() },
                    onForward = { month = month.plusMonth() },
                )
            }
            item { Text(stringResource(Res.string.streak_recent), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Navy) }
            if (recent.isEmpty()) {
                item {
                    Text(
                        stringResource(Res.string.streak_recent_empty),
                        color = Navy.copy(alpha = .62f), fontSize = 13.sp,
                    )
                }
            }
            items(recent, key = { it.date.toString() }) { record ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (record.missionAchieved) Icons.Default.Star else Icons.Default.CheckCircle,
                            null,
                            tint = if (record.missionAchieved) Gold else Green,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(record.date.formatLocalized("EEE d MMM"), fontWeight = FontWeight.Bold)
                            Text(
                                pluralStringResource(
                                    if (record.missionAchieved) Res.plurals.streak_unique_mission else Res.plurals.streak_unique,
                                    record.uniqueDiscoveries,
                                    record.uniqueDiscoveries,
                                ),
                                color = Navy.copy(alpha = .6f), fontSize = 11.sp,
                            )
                        }
                        Text(record.score.toString(), color = Green, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    }
                }
            }
            item {
                Text(
                    stringResource(Res.string.streak_footer),
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    color = Navy.copy(alpha = .55f), textAlign = TextAlign.Center, fontSize = 11.sp,
                )
            }
        }
    }
}

private val ScienceBlue = Color(0xFF2F9BD6)

@Composable
private fun StreakCalendar(
    month: YearMonth,
    days: List<CalendarDay>,
    scienceDates: Set<LocalDate>,
    elementDates: Set<LocalDate>,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onBack, enabled = canGoBack) { Icon(Icons.Default.ChevronLeft, stringResource(Res.string.streak_previous_month)) }
                Text(
                    month.formatLocalized("MMMM yyyy"), Modifier.weight(1f),
                    textAlign = TextAlign.Center, fontWeight = FontWeight.Black, color = Navy,
                )
                IconButton(onForward, enabled = canGoForward) { Icon(Icons.Default.ChevronRight, stringResource(Res.string.streak_next_month)) }
            }
            Row(Modifier.fillMaxWidth()) {
                narrowWeekdayNames().forEach { label ->
                    Text(
                        label, Modifier.weight(1f), textAlign = TextAlign.Center,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Navy.copy(alpha = .5f),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            days.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                            val date = day.date ?: return@Box
                            val record = day.record
                            val science = date in scienceDates
                            val element = date in elementDates
                            val played = record != null || science || element
                            val fill = when {
                                record != null && science -> Gold
                                record != null -> Green
                                science -> ScienceBlue
                                element -> Coral
                                else -> Color.Transparent
                            }
                            val description = buildString {
                                append(date.formatLocalized("d MMMM"))
                                if (!played) append(stringResource(Res.string.streak_day_not_played))
                                if (record != null) append(stringResource(Res.string.streak_day_board_score, record.score))
                                if (science) append(stringResource(Res.string.streak_day_science))
                                if (element) append(stringResource(Res.string.streak_day_element))
                                if (day.isToday) append(stringResource(Res.string.streak_day_today))
                            }
                            Box(
                                Modifier.fillMaxSize()
                                    .clip(CircleShape)
                                    .background(fill)
                                    .then(if (day.isToday) Modifier.border(2.dp, Coral, CircleShape) else Modifier)
                                    .semantics { contentDescription = description },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    date.dayOfMonth.toString(),
                                    color = if (played) Color.White else Navy.copy(alpha = .75f),
                                    fontWeight = if (played || day.isToday) FontWeight.Black else FontWeight.Normal,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                CalendarLegend(Green, stringResource(Res.string.streak_legend_board))
                CalendarLegend(ScienceBlue, stringResource(Res.string.streak_legend_science))
                CalendarLegend(Coral, stringResource(Res.string.streak_legend_element))
                CalendarLegend(Gold, stringResource(Res.string.streak_legend_both))
            }
        }
    }
}

@Composable
private fun CalendarLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = Navy.copy(alpha = .65f))
    }
}

@Composable
private fun ReviewScreen(nav: NavHostController, viewModel: MainViewModel) {
    val records by viewModel.pending.collectAsStateWithLifecycle()
    Scaffold(topBar = { AppBar(stringResource(Res.string.review_title), { nav.popBackStack() }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(stringResource(Res.string.review_intro), color = Navy.copy(alpha = .7f)) }
            if (records.isEmpty()) item {
                Text(stringResource(Res.string.review_empty), Modifier.fillMaxWidth().padding(40.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            }
            items(records, key = { it.canonicalKey }) { record ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LockOpen, null, tint = Gold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(record.formula, fontWeight = FontWeight.Black, fontSize = 19.sp)
                            Text(pluralStringResource(Res.plurals.review_tried, record.count, record.count), fontSize = 12.sp)
                        }
                        IconButton({ viewModel.deletePending(record) }) { Icon(Icons.Default.DeleteOutline, stringResource(Res.string.common_delete)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(nav: NavHostController, viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    Scaffold(topBar = { AppBar(stringResource(Res.string.settings_title), { nav.popBackStack() }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            SettingRow(stringResource(Res.string.settings_sound), stringResource(Res.string.settings_sound_description), settings.sound, viewModel::setSound)
            SettingRow(stringResource(Res.string.settings_vibration), stringResource(Res.string.settings_vibration_description), settings.vibration, viewModel::setVibration)
            SettingRow(stringResource(Res.string.settings_reduced_motion), stringResource(Res.string.settings_reduced_motion_description), settings.reducedMotion, viewModel::setReducedMotion)
            Row(
                Modifier.fillMaxWidth().clickable { viewModel.replayIntro() }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.settings_intro), fontWeight = FontWeight.Bold, color = Navy)
                    Text(stringResource(Res.string.settings_intro_description), fontSize = 12.sp, color = Navy.copy(alpha = .65f))
                }
                Text("▶", color = Green, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            val platform = LocalPlatformUi.current
            SettingRow(
                stringResource(Res.string.settings_reminder),
                stringResource(Res.string.settings_reminder_description),
                settings.dailyReminder,
            ) { on ->
                // Permission is asked for only when the player turns the reminder on; a refusal leaves
                // the switch off rather than pretending it is scheduled.
                if (!on) viewModel.setDailyReminder(false)
                else platform.requestReminderPermission { granted -> if (granted) viewModel.setDailyReminder(true) }
            }
            var showLanguageDialog by remember { mutableStateOf(false) }
            val currentLanguage = AppLanguage.fromTag(settings.languageTag)
            val currentLanguageLabel = if (currentLanguage == AppLanguage.SYSTEM) {
                stringResource(Res.string.settings_language_system)
            } else {
                currentLanguage.displayName
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageDialog = true }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = Coral)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.settings_language), fontWeight = FontWeight.Bold)
                    Text(currentLanguageLabel, fontSize = 12.sp, color = Navy.copy(alpha = .65f))
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Coral)
            }
            if (showLanguageDialog) {
                LanguagePickerDialog(
                    current = currentLanguage,
                    onDismiss = { showLanguageDialog = false },
                    onSelect = { language ->
                        showLanguageDialog = false
                        if (language.tag != settings.languageTag) {
                            viewModel.setLanguage(language.tag)
                            platform.applyLanguage(language.tag)
                        }
                    },
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(stringResource(Res.string.settings_privacy), fontWeight = FontWeight.Black, fontSize = 18.sp)
            Text(stringResource(Res.string.settings_privacy_text), color = Navy.copy(alpha = .7f), modifier = Modifier.padding(top = 6.dp))
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (platform.adPrivacyOptionsRequired) {
                    OutlinedButton({ platform.showAdPrivacyOptions() }) { Text(stringResource(Res.string.settings_ad_choices)) }
                }
                OutlinedButton({ platform.openUrl("https://www.edbetter.uk/mobile-privacy/") }) { Text(stringResource(Res.string.settings_privacy_policy)) }
            }
            Spacer(Modifier.height(18.dp))
            Text(stringResource(Res.string.settings_about), fontWeight = FontWeight.Black, fontSize = 18.sp)
            Text(stringResource(Res.string.settings_about_text), color = Navy.copy(alpha = .7f), modifier = Modifier.padding(top = 6.dp))
            TextButton({ platform.openUrl("https://www.edbetter.uk") }, contentPadding = PaddingValues(0.dp)) { Text("edbetter.uk", color = Coral, fontWeight = FontWeight.Bold) }
            if (platform.kemistriAppLinks.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(stringResource(Res.string.settings_more), fontWeight = FontWeight.Black, fontSize = 18.sp)
                Card(
                    Modifier.fillMaxWidth().padding(top = 8.dp).clickable {
                        platform.kemistriAppLinks.firstOrNull(platform::openUrl)
                    },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(Res.drawable.kemistri_app_icon), contentDescription = null,
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Kemistri", fontWeight = FontWeight.Black, fontSize = 17.sp, color = Navy)
                            Text(stringResource(Res.string.settings_kemistri_description), fontSize = 12.sp, color = Navy.copy(alpha = .65f))
                        }
                        Icon(Icons.Default.ChevronRight, stringResource(Res.string.settings_open_kemistri), tint = Coral)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(Res.string.settings_version, platform.versionName),
                Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Navy.copy(alpha = .5f), fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, fontSize = 12.sp, color = Navy.copy(alpha = .65f)) }
        Switch(checked, change)
    }
}

@Composable
private fun LanguagePickerDialog(
    current: AppLanguage,
    onDismiss: () -> Unit,
    onSelect: (AppLanguage) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.settings_language), fontWeight = FontWeight.Black) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                AppLanguage.entries.forEach { language ->
                    val label = if (language == AppLanguage.SYSTEM) {
                        stringResource(Res.string.settings_language_system)
                    } else {
                        language.displayName
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(language) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = language == current, onClick = { onSelect(language) })
                        Spacer(Modifier.width(8.dp))
                        Text(label, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
        },
    )
}
