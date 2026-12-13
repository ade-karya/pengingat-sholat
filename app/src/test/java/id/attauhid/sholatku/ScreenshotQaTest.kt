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
import id.attauhid.sholatku.data.AmalanInfo
import id.attauhid.sholatku.data.CircleRules
import id.attauhid.sholatku.data.ContextualDalilRules
import id.attauhid.sholatku.data.DayPeriod
import id.attauhid.sholatku.data.FocusRules
import id.attauhid.sholatku.data.NightIntention
import id.attauhid.sholatku.data.SurgaInfo
import id.attauhid.sholatku.ui.AkhiratCard
import id.attauhid.sholatku.ui.AkhiratDialogContent
import id.attauhid.sholatku.data.DalilData
import id.attauhid.sholatku.ui.ChestCard
import id.attauhid.sholatku.ui.CircleCard
import id.attauhid.sholatku.ui.ComebackCard
import id.attauhid.sholatku.ui.ContextualDalilCard
import id.attauhid.sholatku.ui.DailyQuestCard
import id.attauhid.sholatku.ui.DalilHariIniCard
import id.attauhid.sholatku.ui.MuhasabahCard
import id.attauhid.sholatku.ui.NightIntentCard
import id.attauhid.sholatku.ui.StreakCalendar
import id.attauhid.sholatku.ui.WeeklyFocusCard
import java.time.LocalDate
import java.time.YearMonth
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

    @Test
    fun chestReadyLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { ChestCard(questsComplete = true, claimed = false, onClaim = {}) }
            }
        }
    }

    @Test
    fun chestLockedLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { ChestCard(questsComplete = false, claimed = false, onClaim = {}) }
            }
        }
    }

    @Test
    fun dailyQuestLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    DailyQuestCard(
                        todayXp = 18,
                        fardhuCount = 3,
                        questAmalanTitle = "Tilawah Al-Qur'an",
                        questAmalanDone = false,
                        chestClaimed = false,
                        isFriday = false,
                        onClaimChest = {},
                    )
                }
            }
        }
    }

    @Test
    fun dalilHariIniLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { DalilHariIniCard(dalil = DalilData.all.first(), onOpenDalil = {}) }
            }
        }
    }

    @Test
    fun streakCalendarLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    StreakCalendar(
                        month = YearMonth.of(2026, 12),
                        today = LocalDate.of(2026, 12, 13),
                        isActive = { it.dayOfMonth % 3 == 0 || it == LocalDate.of(2026, 12, 13) },
                        isFrozen = { it == LocalDate.of(2026, 12, 5) },
                    )
                }
            }
        }
    }

    // ---- Kartu perilaku v1.5.0/v1.6.0 ----

    @Test
    fun comebackLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { ComebackCard(onStart = {}, onDismiss = {}) }
            }
        }
    }

    @Test
    fun weeklyFocusEmptyLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    WeeklyFocusCard(
                        focusItem = null,
                        candidates = FocusRules.candidateIds.mapNotNull { AmalanInfo.byId(it) },
                        isDone = { false },
                        onPick = {},
                        onStartSession = {},
                        onToggle = {},
                    )
                }
            }
        }
    }

    @Test
    fun weeklyFocusFilledLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    WeeklyFocusCard(
                        focusItem = AmalanInfo.byId("dzikir_pagi"),
                        candidates = FocusRules.candidateIds.mapNotNull { AmalanInfo.byId(it) },
                        isDone = { false },
                        onPick = {},
                        onStartSession = {},
                        onToggle = {},
                    )
                }
            }
        }
    }

    @Test
    fun contextualDalilLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    ContextualDalilCard(
                        item = ContextualDalilRules.forPeriod(DayPeriod.PAGI),
                        dalil = ContextualDalilRules.dalilFor(DayPeriod.PAGI),
                        onAction = {},
                    )
                }
            }
        }
    }

    @Test
    fun nightIntentEmptyLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    NightIntentCard(
                        existing = null,
                        tomorrowFajrLabel = "04:41",
                        departSuggestions = listOf("04:11", "04:21", "04:26"),
                        onSave = { _, _, _ -> },
                        onClear = {},
                    )
                }
            }
        }
    }

    @Test
    fun nightIntentSavedLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    NightIntentCard(
                        existing = NightIntention("Masjid Al-Ikhlas", "04.20", "keluarga"),
                        tomorrowFajrLabel = "04:41",
                        departSuggestions = listOf("04:11", "04:21", "04:26"),
                        onSave = { _, _, _ -> },
                        onClear = {},
                    )
                }
            }
        }
    }

    @Test
    fun muhasabahLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded { MuhasabahCard(filledEasy = "", filledHindrance = "", onSave = { _, _ -> }) }
            }
        }
    }

    @Test
    fun muhasabahFilledLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    MuhasabahCard(
                        filledEasy = "Dzikir",
                        filledHindrance = "Lelah",
                        onSave = { _, _ -> },
                    )
                }
            }
        }
    }

    @Test
    fun circleEmptyLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    CircleCard(
                        members = emptyList(),
                        isReminded = { false },
                        summaryText = CircleRules.weeklySummary(17, 5, 3, 0),
                        onAdd = {},
                        onRemove = {},
                        onToggleReminded = {},
                        onShare = {},
                        reminderTextFor = { CircleRules.reminderMessage(it, "Maghrib") },
                    )
                }
            }
        }
    }

    @Test
    fun circleMembersLight() {
        paparazzi.snapshot {
            PengingatSholatTheme {
                Padded {
                    CircleCard(
                        members = listOf("Ibu", "Budi"),
                        isReminded = { it == "Ibu" },
                        summaryText = CircleRules.weeklySummary(17, 5, 3, 2),
                        onAdd = {},
                        onRemove = {},
                        onToggleReminded = {},
                        onShare = {},
                        reminderTextFor = { CircleRules.reminderMessage(it, "Maghrib") },
                    )
                }
            }
        }
    }

    @Test
    fun circleMembersDark() {
        paparazzi.snapshot {
            val base = LocalConfiguration.current
            val night = Configuration(base).apply {
                uiMode = (base.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    Configuration.UI_MODE_NIGHT_YES
            }
            CompositionLocalProvider(LocalConfiguration provides night) {
                PengingatSholatTheme {
                    Padded {
                        CircleCard(
                            members = listOf("Ibu", "Budi"),
                            isReminded = { it == "Ibu" },
                            summaryText = CircleRules.weeklySummary(17, 5, 3, 2),
                            onAdd = {},
                            onRemove = {},
                            onToggleReminded = {},
                            onShare = {},
                            reminderTextFor = { CircleRules.reminderMessage(it, "Maghrib") },
                        )
                    }
                }
            }
        }
    }
}
