package id.attauhid.sholatku.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.*

private fun findDalilFor(info: SunnahInfo.Info): Dalil? {
    val byId = when (info.id) {
        "qabliyah_subuh" -> DalilData.all.firstOrNull { it.title.startsWith("Dua rakaat sebelum Subuh") }
        "qabliyah_dhuhr", "badiyah_dhuhr", "badiyah_maghrib", "badiyah_isya" ->
            DalilData.all.firstOrNull { it.title.startsWith("12 rakaat") }
        "qabliyah_ashar" -> DalilData.all.firstOrNull { it.title.startsWith("Empat rakaat sebelum Ashar") }
        "qabliyah_maghrib" -> DalilData.all.firstOrNull { it.title.startsWith("Dua rakaat sebelum Maghrib") }
        "badiyah_jumat" -> DalilData.all.firstOrNull { it.title.startsWith("Shalat empat rakaat setelah Jumat") }
        "dhuha" -> DalilData.all.firstOrNull { it.title.startsWith("Dhuha:") }
        "tahajjud" -> DalilData.all.firstOrNull { it.title.startsWith("Qiyamul Lail") }
        "witir" -> DalilData.all.firstOrNull { it.title.startsWith("Witir itu") }
        "tarawih" -> DalilData.all.firstOrNull { it.title.startsWith("Tarawih") }
        "tahiyatul_masjid" -> DalilData.all.firstOrNull { it.title.startsWith("Tahiyatul") }
        "istikharah" -> DalilData.all.firstOrNull { it.title.startsWith("Istikharah") }
        "kusuf" -> DalilData.all.firstOrNull { it.title.startsWith("Shalat gerhana") }
        else -> null
    }
    return byId
}

/** Dalil praktik para sahabat yang ditampilkan khusus pada kartu Tahajjud. */
private fun tahajjudCompanionDalil(): List<Dalil> = listOf(
    "Witir Abu Bakar di awal malam, Umar di akhir malam",
    "Umar membangunkan keluarganya di akhir malam",
    "Abdullah bin Umar menghidupkan malam",
).mapNotNull { title -> DalilData.all.firstOrNull { it.title == title } }

private fun tahajjudOffsetLabel(offset: Int): String = when (offset) {
    0 -> "Awal sepertiga malam"
    30 -> "30 menit sesudahnya"
    60 -> "1 jam sesudahnya"
    90 -> "1 jam 30 menit sesudahnya"
    else -> "$offset menit sesudahnya"
}

@Composable
private fun TahajjudOptionRow(
    label: String,
    time: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Row(
            Modifier.padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    time,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun sunnahIcon(info: SunnahInfo.Info): ImageVector = when (info.id) {
    "qabliyah_subuh" -> Icons.Filled.WbTwilight
    "qabliyah_dhuhr", "badiyah_dhuhr", "dhuha" -> Icons.Filled.WbSunny
    "qabliyah_ashar" -> Icons.Filled.LightMode
    "qabliyah_maghrib", "badiyah_maghrib" -> Icons.Filled.WbTwilight
    "badiyah_isya", "witir", "tarawih" -> Icons.Filled.NightsStay
    "badiyah_jumat" -> Icons.Filled.Mosque
    "tahajjud" -> Icons.Filled.Bedtime
    else -> Icons.Filled.Mosque
}

@Composable
fun SunnahScreen(store: SettingsStore, onChanged: () -> Unit) {
    var expandedId by remember { mutableStateOf<String?>(null) }
    val now = remember { System.currentTimeMillis() }
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val trigger = (listOf(
        store.cityName, store.method, store.madhab, store.ikhtiyatMinutes,
        store.tahajjudOffsetMinutes, store.latitude, store.longitude
    ) + SunnahInfo.allScheduled.map { store.isSunnahEnabled(it.id).toString() }).joinToString()
    @Suppress("UNUSED_EXPRESSION") trigger

    val times = remember(trigger, dayStart) { store.prayerTimesFor(dayStart) }
    val nextTodayTomorrow = remember(trigger, dayStart) {
        (ScheduleBuilder.buildForDay(store, dayStart, forceIncludeAll = true) +
            ScheduleBuilder.buildForDay(store, dayStart + 86400000L, forceIncludeAll = true))
            .filter { it.kind == ReminderKind.SUNNAH }
    }
    val activeNext = remember(trigger, dayStart) {
        (ScheduleBuilder.buildForDay(store, dayStart) +
            ScheduleBuilder.buildForDay(store, dayStart + 86400000L))
            .firstOrNull { it.kind == ReminderKind.SUNNAH && it.triggerMillis > now }
    }
    val enabledCount = SunnahInfo.allScheduled.count { store.isSunnahEnabled(it.id) }

    fun nextTimeFor(id: String): String? {
        // Waktu terdekat yang belum lewat (hari ini, atau besok bila sudah lewat).
        val same = nextTodayTomorrow.firstOrNull {
            it.id.startsWith("sunnah_${id}_") && it.triggerMillis > now
        }
        return same?.let { Formatters.time(it.triggerMillis, store.timeZone) }
    }

    val referenceNightDay = if (now < times.fajr) dayStart else dayStart + 86400000L
    val lastThirdStart = ScheduleBuilder.lastThirdStartFor(store, referenceNightDay)
    val nightFajr = remember(trigger, referenceNightDay, times.fajr) {
        if (referenceNightDay == dayStart) times.fajr
        else store.prayerTimesFor(referenceNightDay).fajr
    }
    val nightMaghrib = remember(trigger, referenceNightDay, times.maghrib) {
        if (referenceNightDay == dayStart) store.prayerTimesFor(dayStart - 86400000L).maghrib
        else times.maghrib
    }
    val tahajjudOptions = remember(lastThirdStart, nightFajr) {
        TahajjudTiming.offsetOptionsMinutes.mapNotNull { offset ->
            TahajjudTiming.triggerMillis(lastThirdStart, nightFajr, offset)?.let { offset to it }
        }
    }
    val hijriToday = IslamicCalendar.fromGregorian(dayStart, store.timeZone)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                eyebrow = "Rawatib & Sunnah",
                title = "Shalat Sunnah",
                subtitle = "Aktifkan pengingat shalat sunnah yang ingin dirutinkan. Rawatib mu'akkad adalah yang paling ditekankan Nabi ﷺ (HR. Muslim 728).",
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconMedallion(
                        Icons.Filled.NotificationsActive,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        size = 40.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Pengingat sunnah aktif",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "$enabledCount dari ${SunnahInfo.allScheduled.size} sunnah",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    if (activeNext != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Berikutnya",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                Formatters.time(activeNext.triggerMillis, store.timeZone),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        items(SunnahInfo.allScheduled, key = { it.id }) { info ->
            val enabled = store.isSunnahEnabled(info.id)
            val expanded = expandedId == info.id
            val nextTime = nextTimeFor(info.id)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconMedallion(
                            sunnahIcon(info),
                            container = if (enabled) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            tint = if (enabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 42.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    info.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (nextTime != null) {
                                    Spacer(Modifier.width(6.dp))
                                    TimePill(nextTime)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                info.arabic,
                                fontFamily = FontFamily.Serif,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                info.rakaatText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = enabled,
                            onCheckedChange = { v -> store.setSunnahEnabled(info.id, v); onChanged() },
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expandedId = if (expanded) null else info.id }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            info.hukum,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Tutup detail" else "Buka detail",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                "Waktu",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(info.windowText, style = MaterialTheme.typography.bodyMedium)
                            if (info.id == "dhuha") {
                                Text(
                                    "Hari ini: Syuruq ${Formatters.time(times.sunrise, store.timeZone)}, " +
                                        "pengingat Dhuha ${Formatters.time(times.sunrise + 20 * 60000L, store.timeZone)}, " +
                                        "berhenti ±10 menit sebelum Dzuhur (${Formatters.time(times.dhuhr - 10 * 60000L, store.timeZone)}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (info.id == "tahajjud") {
                                Text(
                                    "Malam ini: Maghrib ${Formatters.time(nightMaghrib, store.timeZone)} → " +
                                        "Subuh ${Formatters.time(nightFajr, store.timeZone)}. " +
                                        "Awal sepertiga malam terakhir sekitar ${Formatters.time(lastThirdStart, store.timeZone)}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    "Pilihan waktu di bawah dihitung dari awal sepertiga malam tersebut — " +
                                        "bukan jam tetap — sehingga ikut menyesuaikan lokasi dan panjang malam.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    "Jam pengingat Tahajjud:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Column(
                                    modifier = Modifier.selectableGroup(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    tahajjudOptions.forEach { (offset, at) ->
                                        TahajjudOptionRow(
                                            label = tahajjudOffsetLabel(offset),
                                            time = Formatters.time(at, store.timeZone),
                                            selected = store.tahajjudOffsetMinutes == offset,
                                            onClick = {
                                                store.updateTahajjudOffset(offset)
                                                onChanged()
                                            },
                                        )
                                    }
                                }
                                if (tahajjudOptions.isEmpty()) {
                                    Text(
                                        "Malam ini jendela sepertiga malam terlalu pendek untuk pengingat. " +
                                            "Pengingat Tahajjud dilewati sampai malam berikutnya.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                } else if (tahajjudOptions.none { it.first == store.tahajjudOffsetMinutes }) {
                                    Text(
                                        "Pilihan tersimpan (+${store.tahajjudOffsetMinutes} menit) melewati batas Subuh " +
                                            "malam ini. Pilih salah satu waktu di atas agar pengingat tetap terjadwal.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                            if (info.id == "tarawih") {
                                Text(
                                    if (hijriToday.month == 9)
                                        "Saat ini Ramadhan (${hijriToday}) — pengingat Tarawih aktif setelah Isya bila diaktifkan."
                                    else
                                        "Saat ini ${hijriToday}. Pengingat Tarawih hanya muncul pada bulan Ramadhan " +
                                            "(tanggal tabular; awal Ramadhan mengikuti sidang isbat pemerintah).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            QuoteBlock("Keutamaan: ${info.virtue}")
                            if (info.id == "tahajjud") {
                                Text(
                                    "Praktik para sahabat",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                tahajjudCompanionDalil().forEach { d ->
                                    DalilBlock(d, showTitle = true)
                                }
                            } else {
                                findDalilFor(info)?.let { d ->
                                    DalilBlock(d, showTitle = true)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                "Tidak terjadwal — sesuai kejadian",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Shalat-shalat ini dikerjakan saat peristiwa/kebutuhan terjadi, bukan pada jam tertentu, " +
                    "sehingga aplikasi tidak memberi alarm untuknya — cukup pengingat edukasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(SunnahInfo.unscheduled, key = { it.id }) { info ->
            var expanded by remember(info.id) { mutableStateOf(false) }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expanded = !expanded }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconMedallion(
                            Icons.Filled.AutoAwesome,
                            container = MaterialTheme.colorScheme.secondaryContainer,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            size = 40.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(info.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${info.rakaatText} • ${info.hukum}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Tutup detail" else "Buka detail",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Spacer(Modifier.height(2.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(info.windowText, style = MaterialTheme.typography.bodyMedium)
                            QuoteBlock("Keutamaan: ${info.virtue}")
                            if (info.id == "istikharah") {
                                Text(
                                    "Doa Istikharah (HR. Bukhari 6382)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                ArabicText(
                                    "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ وَتَعْلَمُ وَلَا أَعْلَمُ وَأَنْتَ عَلَّامُ الْغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ",
                                    fontSize = 19.sp,
                                )
                                QuoteBlock(
                                    "Ya Allah, aku beristikharah kepada-Mu dengan ilmu-Mu dan memohon kekuatan dengan kekuasaan-Mu, " +
                                        "dan aku memohon karunia-Mu yang agung. Sesungguhnya Engkau Maha Kuasa dan aku tidak kuasa; " +
                                        "Engkau Maha Mengetahui dan aku tidak mengetahui; Engkau Maha Mengetahui yang gaib. " +
                                        "Ya Allah, jika Engkau mengetahui bahwa urusan ini baik bagiku dalam agama, kehidupanku, " +
                                        "dan akhir perkaraku, takdirkanlah untukku, mudahkanlah bagiku, lalu berkahilah aku padanya. " +
                                        "Dan jika Engkau mengetahui bahwa urusan ini buruk bagiku dalam agama, kehidupanku, " +
                                        "dan akhir perkaraku, jauhkanlah ia dariku dan jauhkan aku darinya, dan takdirkanlah " +
                                        "kebaikan untukku di mana pun ia berada, kemudian jadikanlah aku ridha dengannya."
                                )
                                Text(
                                    "Latin: “Allaahumma innii astakhiiruka bi‘ilmika wa astaqdiruka biqudratika wa as'aluka min " +
                                        "fadhlikal ‘azhiim, fa innaka taqdiru wa laa aqdiru, wa ta‘lamu wa laa a‘lamu, wa anta " +
                                        "‘allaamul ghuyuub. Allaahumma in kunta ta‘lamu anna haadzaa al-amra khairun lii fii diinii " +
                                        "wa ma‘aasyii wa ‘aaqibati amrii faqdurhu lii wa yassirhu lii tsumma baarik lii fiih, wa in " +
                                        "kunta ta‘lamu anna haadzaa al-amra syarrun lii fii diinii wa ma‘aasyii wa ‘aaqibati amrii " +
                                        "fashrifhu ‘annii wash-rifnii ‘anhu waqdur liyal khaira haitsu kaana tsumma ardhinii bih.”",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            findDalilFor(info)?.let { d ->
                                DalilBlock(d, showTitle = true)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Catatan: penggolongan mu'akkad/ghairu mu'akkad mengikuti pendapat jumhur ulama. " +
                    "Perbedaan furu'iyah adalah khazanah — pilih yang paling sesuai dengan keyakinan dan bimbingan guru Anda.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DalilBlock(d: Dalil, showTitle: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showTitle) {
                Text(d.title, style = MaterialTheme.typography.titleSmall)
            }
            ArabicText(d.arabic, fontSize = 19.sp)
            Text(
                d.translation,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "${d.source} • ${d.grade}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun DalilScreen() {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Semua") }
    var expandedTitle by remember { mutableStateOf<String?>(null) }

    val filtered = DalilData.all.filter { d ->
        (filter == "Semua" || d.category == filter) &&
            (query.isBlank() || d.title.contains(query, true) || d.translation.contains(query, true) ||
                d.source.contains(query, true) || d.explanation.contains(query, true))
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                eyebrow = "Al-Qur'an & Hadits",
                title = "Dalil & Sumber",
                subtitle = "Dasar waktu shalat wajib dan anjuran shalat sunnah yang dipakai aplikasi. " +
                    "Nomor hadits mengikuti penomoran yang umum dipakai (Fathul Bari untuk Bukhari, Syarh Muslim untuk Muslim).",
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari judul, lafal, atau sumber…") },
                leadingIcon = { Icon(Icons.Filled.Search, "Cari") },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semua", "Wajib", "Sunnah").forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }
        }
        item {
            Text(
                "${filtered.size} dalil ditampilkan" +
                    if (query.isNotBlank()) " untuk “$query”" else "",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (filtered.isEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Filled.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Tidak ditemukan",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "Coba kata kunci lain, misalnya “rawatib”, “dhuha”, atau “waktu”.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        items(filtered, key = { it.title }) { d ->
            val expanded = expandedTitle == d.title
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Tag(
                                    d.category,
                                    container = if (d.category == "Wajib")
                                        MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (d.category == "Wajib")
                                        MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Tag(
                                    d.grade.substringBefore(" ("),
                                    container = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(d.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                d.source,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { expandedTitle = if (expanded) null else d.title }) {
                            Icon(
                                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (expanded) "Tutup detail" else "Buka detail",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Spacer(Modifier.height(2.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ArabicText(d.arabic, fontSize = 21.sp)
                            Text(
                                d.translation,
                                style = MaterialTheme.typography.bodyLarge,
                                fontStyle = FontStyle.Italic,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    "${d.source} • ${d.grade}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                d.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Hadits dengan derajat hasan (mis. qabliyah Ashar, Isyraq) ditandai apa adanya pada kartu " +
                            "masing-masing — tidak disamarkan sebagai sahih mutlak. Silakan verifikasi pada kitab induk / syarahnya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
