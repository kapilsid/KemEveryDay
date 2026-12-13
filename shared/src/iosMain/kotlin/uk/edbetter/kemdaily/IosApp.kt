package uk.edbetter.kemdaily

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import platform.Foundation.NSURLComponents
import platform.Foundation.NSURLQueryItem
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIViewController
import uk.edbetter.kemdaily.data.FirestoreLeaderboard
import uk.edbetter.kemdaily.data.LocalRepository
import uk.edbetter.kemdaily.platform.AppServices
import uk.edbetter.kemdaily.platform.LocalPlatformUi
import uk.edbetter.kemdaily.platform.UserDefaultsStore
import uk.edbetter.kemdaily.platform.currentLanguage
import uk.edbetter.kemdaily.ui.KemistriApp
import uk.edbetter.kemdaily.ui.MainViewModel
import uk.edbetter.kemdaily.ui.theme.KemistriTheme

/** The iPhone app's entry point, created once by the Swift app. */
class IosApp(private val bridge: IosBridge) {
    private val store = UserDefaultsStore(NSUserDefaults.standardUserDefaults)
    private val repository = LocalRepository(store)

    init {
        IosPlatformUi.useLanguage(repository.languageTag)
        KemistriAnalytics.sink = bridge::logEvent
    }

    private val platform = IosPlatformUi(bridge)
    private val viewModel = MainViewModel(object : AppServices {
        override val store = this@IosApp.store
        override val leaderboard = FirestoreLeaderboard(IosFirestoreClient(bridge))
        override val lowRam = false
        override fun refreshReminder() = IosReminder.refresh(repository)
    })

    fun controller(): UIViewController = ComposeUIViewController {
        // Ads (and their consent form) start once the first-launch intro is over, as on Android.
        LaunchedEffect(Unit) {
            viewModel.showIntro.first { showing -> !showing }
            delay(3_000)
            bridge.startAds()
        }
        key(platform.languageVersion) {
            val direction = if (currentLanguage() in setOf("fa", "ar", "he", "ur")) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalPlatformUi provides platform, LocalLayoutDirection provides direction) {
                KemistriTheme(iosTypography) {
                    Box(Modifier.fillMaxSize()) {
                        KemistriApp(viewModel)
                        Toast(Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
    }.also { platform.controller = it }

    @Composable
    private fun Toast(modifier: Modifier) {
        val text = platform.toastText ?: return
        LaunchedEffect(text) { delay(2_000); platform.toastText = null }
        Text(
            text,
            modifier.navigationBarsPadding().padding(horizontal = 32.dp, vertical = 56.dp)
                .background(Color(0xE6323A45), RoundedCornerShape(24.dp)).padding(horizontal = 18.dp, vertical = 12.dp),
            color = Color.White, textAlign = TextAlign.Center,
        )
    }

    /** Friend challenge links: https://www.edbetter.uk/everyday/challenge/?c=CODE or kemdaily://challenge?c=CODE. */
    fun openLink(url: String) {
        val code = NSURLComponents.componentsWithString(url)?.queryItems
            ?.mapNotNull { it as? NSURLQueryItem }?.firstOrNull { it.name == "c" }?.value
        viewModel.openChallengeLink(code ?: url)
    }

    /** Called when the app opens or goes to the background, to keep the reminder up to date. */
    fun refreshReminder() = IosReminder.refresh(repository)
}

/** Material spaces letters for Android's narrower Roboto; Apple's system font looks stretched with the same gaps. */
private val iosTypography = with(Typography()) {
    Typography(
        displayLarge = displayLarge.copy(letterSpacing = 0.sp),
        displayMedium = displayMedium.copy(letterSpacing = 0.sp),
        displaySmall = displaySmall.copy(letterSpacing = 0.sp),
        headlineLarge = headlineLarge.copy(letterSpacing = 0.sp),
        headlineMedium = headlineMedium.copy(letterSpacing = 0.sp),
        headlineSmall = headlineSmall.copy(letterSpacing = 0.sp),
        titleLarge = titleLarge.copy(letterSpacing = 0.sp),
        titleMedium = titleMedium.copy(letterSpacing = 0.sp),
        titleSmall = titleSmall.copy(letterSpacing = 0.sp),
        bodyLarge = bodyLarge.copy(letterSpacing = 0.sp),
        bodyMedium = bodyMedium.copy(letterSpacing = 0.sp),
        bodySmall = bodySmall.copy(letterSpacing = 0.sp),
        labelLarge = labelLarge.copy(letterSpacing = 0.sp),
        labelMedium = labelMedium.copy(letterSpacing = 0.sp),
        labelSmall = labelSmall.copy(letterSpacing = 0.sp),
    )
}
