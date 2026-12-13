package uk.edbetter.kemdaily.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * What a new player does first: open the app, skip the intro, open the Daily Molecule Board, go
 * back and open Science Uncovered. The code these steps run goes into the Baseline Profile.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun startupAndFirstScreens() = rule.collect(packageName = "uk.edbetter.kemdaily", includeInStartupProfile = true) {
        pressHome()
        // The intro opens in its own dialog window, which Macrobenchmark's startActivityAndWait() cannot
        // see finish drawing, so start the app from the shell and wait for its window instead.
        device.executeShellCommand("am start -W -n $packageName/.MainActivity")
        device.wait(Until.hasObject(By.pkg(packageName).depth(0)), 15_000)
        // A fresh install starts with Mendeleev's intro: skip it and close its menu.
        tap("Skip")
        tap("Let's go!")
        declineConsentIfShown()
        if (tap("Daily Molecule Board")) {
            device.waitForIdle()
            device.pressBack()
            declineConsentIfShown()
        }
        if (tap("Science Uncovered")) {
            device.waitForIdle()
            device.pressBack()
        }
    }

    /** Taps a control found by its text or content description; returns whether it was there. */
    private fun MacrobenchmarkScope.tap(label: String): Boolean {
        val target = device.wait(Until.findObject(By.text(label)), 5_000) ?: device.findObject(By.desc(label)) ?: return false
        target.click()
        device.waitForIdle()
        return true
    }

    /** The ads consent form can appear after the intro; the most private choice keeps the run going. */
    private fun MacrobenchmarkScope.declineConsentIfShown() {
        device.wait(Until.findObject(By.text("Do not consent")), 2_000)?.click()
        device.waitForIdle()
    }
}
