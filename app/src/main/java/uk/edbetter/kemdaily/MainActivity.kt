package uk.edbetter.kemdaily

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uk.edbetter.kemdaily.ads.AdMobInterstitial
import uk.edbetter.kemdaily.platform.LocalPlatformUi
import uk.edbetter.kemdaily.ui.KemistriApp
import uk.edbetter.kemdaily.ui.MainViewModel
import uk.edbetter.kemdaily.ui.theme.KemistriTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        viewModelFactory { initializer { MainViewModel(AndroidServices(applicationContext)) } }
    }

    override fun attachBaseContext(newBase: Context) {
        val tag = newBase.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString("language_tag", "system")
        super.attachBaseContext(LocaleManager.wrap(newBase, tag))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before the ViewModel first touches Firebase Auth or Firestore.
        AppCheckSetup.install(applicationContext)
        AndroidAnalytics.init(applicationContext)
        enableEdgeToEdge()
        val platform = AndroidPlatformUi(this)
        setContent {
            CompositionLocalProvider(LocalPlatformUi provides platform) { KemistriTheme { KemistriApp(viewModel) } }
        }
        // Ads (and their consent form) start once the first-launch intro is over, so the form never covers
        // it, and a few seconds after the first screen, so they never slow the start. An ad is only needed
        // after a finished Daily board.
        lifecycleScope.launch {
            viewModel.showIntro.first { showing -> !showing }
            kotlinx.coroutines.delay(3_000)
            AdMobInterstitial.initialize(this@MainActivity)
        }
        // Re-arm the optional reminder whenever the app opens; harmless if already scheduled.
        DailyReminder.refresh(applicationContext)
        // A recreated activity (rotation, language change) has already handled its link.
        if (savedInstanceState == null) handleChallengeLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleChallengeLink(intent)
    }

    /** Friend challenge links: https://www.edbetter.uk/everyday/challenge/?c=CODE or kemdaily://challenge?c=CODE. */
    private fun handleChallengeLink(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val data = intent.data ?: return
        viewModel.openChallengeLink(data.getQueryParameter("c") ?: data.toString())
    }
}
