package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ezanvakti.app.data.local.AmelRecordEntity
import com.ezanvakti.app.domain.calc.HijriCalendarHelper
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun CalendarAndRamadanScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val todayPrayers by viewModel.todayPrayers.collectAsState()
    val calendarPrayers by viewModel.calendarPrayers.collectAsState()
    val todayAmel by viewModel.todayAmel.collectAsState()
    val recentAmel by viewModel.recentAmel.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Dini Günler, 1: Çevirici, 2: Ramazan & Oruç

    LaunchedEffect(selectedTab) {
        if (selectedTab == 2) viewModel.loadCalendarRange(30)
    }

    val today = remember { LocalDate.now() }
    val todayHijri = remember(today) { HijriCalendarHelper.toHijri(today) }
    val dateFmt = remember { DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr", "TR")) }
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Takvim ve Ramazan", style = MaterialTheme.typography.headlineMedium)
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NavyDark)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Bugün: ${today.format(dateFmt)}", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text("Hicri: ${todayHijri.formatted}", color = OrangePrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Dini Günler") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Tarih Çevirici") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Ramazan & Oruç") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HijriCalendarHelper.getReligiousDays()) { day ->
                        val daysLeft = ChronoUnit.DAYS.between(today, day.date)
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(day.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${day.date.format(dateFmt)} • ${day.hijriText}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(day.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (daysLeft >= 0) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            text = if (daysLeft == 0L) "Bugün" else "$daysLeft gün",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                var gYear by remember { mutableStateOf(today.year.toString()) }
                var gMonth by remember { mutableStateOf(today.monthValue.toString()) }
                var gDay by remember { mutableStateOf(today.dayOfMonth.toString()) }
                var convertedHijri by remember { mutableStateOf(todayHijri.formatted) }

                var hYear by remember { mutableStateOf(todayHijri.year.toString()) }
                var hMonth by remember { mutableStateOf(todayHijri.month.toString()) }
                var hDay by remember { mutableStateOf(todayHijri.day.toString()) }
                var convertedGregorian by remember { mutableStateOf(today.format(dateFmt)) }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Miladi → Hicri Çevirici", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = gDay, onValueChange = { gDay = it.filter { c -> c.isDigit() } }, label = { Text("Gün") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = gMonth, onValueChange = { gMonth = it.filter { c -> c.isDigit() } }, label = { Text("Ay") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = gYear, onValueChange = { gYear = it.filter { c -> c.isDigit() } }, label = { Text("Yıl") }, modifier = Modifier.weight(1f))
                                }
                                Button(onClick = {
                                    val d = runCatching { LocalDate.of(gYear.toInt(), gMonth.toInt(), gDay.toInt()) }.getOrNull()
                                    convertedHijri = d?.let { HijriCalendarHelper.toHijri(it).formatted } ?: "Geçersiz tarih"
                                }) { Text("Çevir") }
                                Text("Sonuç: $convertedHijri", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Hicri → Miladi Çevirici", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = hDay, onValueChange = { hDay = it.filter { c -> c.isDigit() } }, label = { Text("Gün") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = hMonth, onValueChange = { hMonth = it.filter { c -> c.isDigit() } }, label = { Text("Ay (1-12)") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = hYear, onValueChange = { hYear = it.filter { c -> c.isDigit() } }, label = { Text("Yıl") }, modifier = Modifier.weight(1f))
                                }
                                Button(onClick = {
                                    val d = HijriCalendarHelper.toGregorian(hYear.toIntOrNull() ?: 1448, hMonth.toIntOrNull() ?: 1, hDay.toIntOrNull() ?: 1)
                                    convertedGregorian = d?.format(dateFmt) ?: "Geçersiz Hicri tarih"
                                }) { Text("Çevir") }
                                Text("Sonuç: $convertedGregorian", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
                            }
                        }
                    }
                }
            }
            2 -> {
                val now = LocalTime.now()
                val imsak = todayPrayers?.imsak
                val aksam = todayPrayers?.aksam
                val iftarOrSahurText = if (imsak != null && aksam != null) {
                    if (now.isBefore(imsak)) {
                        val d = Duration.between(now, imsak)
                        "Sahur (İmsak) Vaktine: ${d.toHours()} sa ${d.toMinutes() % 60} dk"
                    } else if (now.isBefore(aksam)) {
                        val d = Duration.between(now, aksam)
                        "İftara Kalan Süre: ${d.toHours()} sa ${d.toMinutes() % 60} dk"
                    } else {
                        "İftar vakti girdi. Yarınki Sahur: ${imsak.format(timeFmt)}"
                    }
                } else "Vakitler yükleniyor..."

                val currentAmel = todayAmel ?: AmelRecordEntity(dateIso = today.toString())
                val fastDaysCount = recentAmel.count { it.fastingDone }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = OrangePrimary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sahur ve İftar Takibi", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(iftarOrSahurText, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Bugünkü Orucumu Tuttum ($fastDaysCount gün)")
                                    Switch(
                                        checked = currentAmel.fastingDone,
                                        onCheckedChange = { checked ->
                                            viewModel.saveAmel(currentAmel.copy(fastingDone = checked))
                                        }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("İftar Duası", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
                                Text("Allahümme leke sumtü ve bike âmentü ve aleyke tevekkeltü ve alâ rızkıke eftartü.", style = MaterialTheme.typography.bodyMedium)
                                Text("Allah'ım! Senin rızan için oruç tuttum, sana inandım, sana güvendim ve senin verdiğin rızıkla orucumu açtım.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    item {
                        Text("30 Günlük İmsakiye", style = MaterialTheme.typography.titleMedium)
                    }
                    items(calendarPrayers) { day ->
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(day.date.format(DateTimeFormatter.ofPattern("d MMM E", Locale("tr", "TR"))), fontWeight = FontWeight.Medium)
                                Text("İmsak: ${day.imsak.format(timeFmt)}", color = MaterialTheme.colorScheme.primary)
                                Text("İftar: ${day.aksam.format(timeFmt)}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
