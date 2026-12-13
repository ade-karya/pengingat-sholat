package id.attauhid.sholatku

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import id.attauhid.sholatku.data.SurgaInfo
import id.attauhid.sholatku.ui.AkhiratCard
import id.attauhid.sholatku.ui.AkhiratDialogContent
import id.attauhid.sholatku.ui.FirdausRewardCard
import id.attauhid.sholatku.ui.PengingatSholatTheme
import id.attauhid.sholatku.ui.SeeingAllahCard
import id.attauhid.sholatku.ui.SurgaGardenList
import id.attauhid.sholatku.ui.SurgaRewardList
import org.junit.Rule
import org.junit.Test

/**
 * Screenshot QA headless (layoutlib) — tanpa emulator.
 * Golden image tersimpan di app/src/test/snapshots; perbarui dengan
 * ./gradlew recordPaparazziDebug
 */
class ScreenshotQaTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6)

    @Composable
    private fun Padded(content: @Composable () -> Unit) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.padding(16.dp)) { content() }
        }
    }

    @Test
    fun akhiratDialogLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                AkhiratDialogContent(onDismiss = {})
            }
        }
    }

    @Test
    fun akhiratDialogDark() {
        paparazzi.snapshot {
            val base = LocalConfiguration.current
            val night = Configuration(base).apply {
                uiMode = (base.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    Configuration.UI_MODE_NIGHT_YES
            }
            CompositionLocalProvider(LocalConfiguration provides night) {
                PengingatSholatTheme {
                    AkhiratDialogContent(onDismiss = {})
                }
            }
        }
    }

    @Test
    fun akhiratCardLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { AkhiratCard(onOpen = {}) }
            }
        }
    }

    @Test
    fun firdausLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { FirdausRewardCard(SurgaInfo.firdaus) }
            }
        }
    }

    @Test
    fun seeingAllahLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { SeeingAllahCard(SurgaInfo.seeingAllah) }
            }
        }
    }

    @Test
    fun gardensLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { SurgaGardenList(SurgaInfo.gardens) }
            }
        }
    }

    @Test
    fun rewardsLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { SurgaRewardList(SurgaInfo.rewards) }
            }
        }
    }
}
