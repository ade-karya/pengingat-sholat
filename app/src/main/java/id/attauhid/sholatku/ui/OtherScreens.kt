package id.attauhid.sholatku.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun SunnahScreen(store: SettingsStore, onChanged: () -> Unit) {
    var expandedId by remember { mutableStateOf<String?>(null) }
    val now = remember { System.currentTimeMillis() }
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val times = remember(store.method, store.madhab, store.ikhtiyatMinutes, store.cityName) {
        store.prayerTimesFor(dayStart)
    }
    val nextTodayTomorrow = remember(store.tahajjudTime, store.method, store.madhab) {
        (ScheduleBuilder.buildForDay(store, dayStart, forceIncludeAll = true) +
            ScheduleBuilder.buildForDay(store, dayStart + 86400000L, forceIncludeAll = true))
            .filter { it.kind == ReminderKind.SUNNAH }
    }
    fun nextTimeFor(id: String): String? {
        // Waktu acuan hari ini untuk kartu (bukan hanya yang aktif)
        val same = nextTodayTomorrow.firstOrNull { it.id.startsWith("sunnah_${id}_") }
        return same?.let { Formatters.time(it.triggerMillis, store.timeZone) }
    }
    val lastThirdStart = ScheduleBuilder.lastThirdStartFor(store, dayStart + 86400000L)
    val hijriToday = IslamicCalendar.fromGregorian(dayStart, store.timeZone)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Shalat Sunnah & Pengingatnya", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Aktifkan pengingat untuk shalat sunnah yang ingin dirutinkan. " +
                    "Rawatib mu'akkad adalah yang paling ditekankan Nabi ﷺ (HR. Muslim 728).",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp
            )
        }

        items(SunnahInfo.allScheduled, key = { it.id }) { info ->
            val enabled = store.isSunnahEnabled(info.id)
            val expanded = expandedId == info.id
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(info.title, fontWeight = FontWeight.Bold)
                            Text(info.arabic, color = DeepGreen, fontSize = 13.sp)
                            Text(info.rakaatText, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val nt = nextTimeFor(info.id)
                        if (nt != null) {
                            Text(nt, fontWeight = FontWeight.Bold, color = DeepGreen, fontSize = 16.sp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { v -> store.setSunnahEnabled(info.id, v); onChanged() }
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else info.id },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            info.hukum, fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, "Detail")
                    }
                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        Text("Waktu: ${info.windowText}", fontSize = 13.sp)
                        if (info.id == "dhuha") {
                            Text(
                                "Hari ini: Syuruq ${Formatters.time(times.sunrise, store.timeZone)}, " +
                                    "pengingat Dhuha ${Formatters.time(times.sunrise + 20 * 60000L, store.timeZone)}, " +
                                    "berhenti ±10 menit sebelum Dzuhur (${Formatters.time(times.dhuhr - 10 * 60000L, store.timeZone)}).",
                                fontSize = 13.sp
                            )
                        }
                        if (info.id == "tahajjud") {
                            Text(
                                "Sepertiga malam terakhir (menuju Subuh besok) mulai sekitar " +
                                    "${Formatters.time(lastThirdStart, store.timeZone)}. " +
                                    "Pengingat mengikuti jam pilihan di bawah — pastikan jam itu berada dalam jendela tersebut.",
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("Jam pengingat Tahajjud:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            val options = listOf("01:30", "02:00", "02:30", "03:00", "03:30", "04:00")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                options.take(3).forEach { opt ->
                                    FilterChip(
                                        selected = store.tahajjudTime == opt,
                                        onClick = { store.updateTahajjudTime(opt); onChanged() },
                                        label = { Text(opt) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                options.drop(3).forEach { opt ->
                                    FilterChip(
                                        selected = store.tahajjudTime == opt,
                                        onClick = { store.updateTahajjudTime(opt); onChanged() },
                                        label = { Text(opt) }
                                    )
                                }
                            }
                        }
                        if (info.id == "tarawih") {
                            Text(
                                if (hijriToday.month == 9)
                                    "Saat ini Ramadhan (${hijriToday}) — pengingat Tarawih aktif setelah Isya bila diaktifkan."
                                else
                                    "Saat ini ${hijriToday}. Pengingat Tarawih hanya muncul pada bulan Ramadhan " +
                                        "(tanggal tabular; awal Ramadhan mengikuti sidang isbat pemerintah).",
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Keutamaan: ${info.virtue}", fontSize = 13.sp)
                        findDalilFor(info)?.let { d ->
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(8.dp))
                            Text(d.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(d.arabic, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), fontSize = 15.sp)
                            Text("“${d.translation}”", fontSize = 13.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            Text("${d.source} • Derajat: ${d.grade}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("Tidak terjadwal — sesuai kejadian", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Shalat-shalat ini dikerjakan saat peristiwa/kebutuhan terjadi, bukan pada jam tertentu, " +
                    "sehingga aplikasi tidak memberi alarm untuknya — cukup pengingat edukasi.",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(SunnahInfo.unscheduled, key = { it.id }) { info ->
            var expanded by remember(info.id) { mutableStateOf(false) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { expanded = !expanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(info.title, fontWeight = FontWeight.Bold)
                            Text("${info.rakaatText} • ${info.hukum}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, "Detail")
                    }
                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        Text("Waktu: ${info.windowText}", fontSize = 13.sp)
                        Text("Keutamaan: ${info.virtue}", fontSize = 13.sp)
                        if (info.id == "istikharah") {
                            Spacer(Modifier.height(8.dp))
                            Text("Doa Istikharah (HR. Bukhari 6382):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ وَتَعْلَمُ وَلَا أَعْلَمُ وَأَنْتَ عَلَّامُ الْغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ",
                                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), fontSize = 15.sp
                            )
                            Text(
                                "“Ya Allah, aku beristikharah kepada-Mu dengan ilmu-Mu dan memohon kekuatan dengan kekuasaan-Mu, dan aku memohon karunia-Mu yang agung. Sesungguhnya Engkau Maha Kuasa dan aku tidak kuasa; Engkau Maha Mengetahui dan aku tidak mengetahui; Engkau Maha Mengetahui yang gaib. Ya Allah, jika Engkau mengetahui bahwa urusan ini baik bagiku dalam agama, kehidupanku, dan akhir perkaraku, takdirkanlah untukku, mudahkanlah bagiku, lalu berkahilah aku padanya. Dan jika Engkau mengetahui bahwa urusan ini buruk bagiku dalam agama, kehidupanku, dan akhir perkaraku, jauhkanlah ia dariku dan jauhkan aku darinya, dan takdirkanlah kebaikan untukku di mana pun ia berada, kemudian jadikanlah aku ridha dengannya.”",
                                fontSize = 13.sp
                            )
                            Text(
                                "Latin: “Allaahumma innii astakhiiruka bi‘ilmika wa astaqdiruka biqudratika wa as'aluka min fadhlikal ‘azhiim, fa innaka taqdiru wa laa aqdiru, wa ta‘lamu wa laa a‘lamu, wa anta ‘allaamul ghuyuub. Allaahumma in kunta ta‘lamu anna haadzaa al-amra khairun lii fii diinii wa ma‘aasyii wa ‘aaqibati amrii faqdurhu lii wa yassirhu lii tsumma baarik lii fiih, wa in kunta ta‘lamu anna haadzaa al-amra syarrun lii fii diinii wa ma‘aasyii wa ‘aaqibati amrii fashrifhu ‘annii wash-rifnii ‘anhu waqdur liyal khaira haitsu kaana tsumma ardhinii bih.”",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        findDalilFor(info)?.let { d ->
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(8.dp))
                            Text(d.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(d.arabic, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), fontSize = 15.sp)
                            Text("“${d.translation}”", fontSize = 13.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            Text("${d.source} • Derajat: ${d.grade}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Catatan: penggolongan mu'akkad/ghairu mu'akkad mengikuti pendapat jumhur ulama. " +
                    "Perbedaan furu'iyah adalah khazanah — pilih yang paling sesuai dengan keyakinan dan bimbingan guru Anda.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Dalil Al-Qur'an & Hadits", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Dasar waktu shalat wajib dan anjuran shalat sunnah yang dipakai aplikasi. " +
                    "Nomor hadits mengikuti penomoran yang umum dipakai (Fathul Bari untuk Bukhari, Syarh Muslim untuk Muslim).",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari judul, lafal, atau sumber…") },
                leadingIcon = { Icon(Icons.Filled.Search, "Cari") },
                singleLine = true,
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
        if (filtered.isEmpty()) {
            item { Text("Tidak ditemukan. Coba kata kunci lain.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(filtered, key = { it.title }) { d ->
            val expanded = expandedTitle == d.title
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(d.title, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(onClick = {}, label = { Text(d.category) })
                                AssistChip(onClick = {}, label = { Text(d.grade) })
                            }
                        }
                        IconButton(onClick = { expandedTitle = if (expanded) null else d.title }) {
                            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, "Detail")
                        }
                    }
                    if (expanded) {
                        Spacer(Modifier.height(6.dp))
                        Text(d.arabic, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), fontSize = 16.sp, lineHeight = 26.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("“${d.translation}”", fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(d.source, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DeepGreen)
                        Text(d.explanation, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            Text(
                "Hadits dengan derajat hasan (mis. qabliyah Ashar, Isyraq) ditandai apa adanya pada kartu masing-masing — " +
                    "tidak disamarkan sebagai sahih mutlak. Silakan verifikasi pada kitab induk / syarahnya.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
