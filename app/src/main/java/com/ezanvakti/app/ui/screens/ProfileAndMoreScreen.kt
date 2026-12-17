package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ezanvakti.app.data.local.EsmaCatalog
import com.ezanvakti.app.data.local.StaticIslamicData
import com.ezanvakti.app.data.local.SurahCatalog
import com.ezanvakti.app.ui.navigation.Screen
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.theme.ThemeMode
import com.ezanvakti.app.ui.viewmodel.MainViewModel

@Composable
fun ProfileAndMoreScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val prefs by viewModel.prefs.collectAsState()
    var showPrivacyDialog by remember { mutableStateOf(false) }

    data class MenuItem(val title: String, val subtitle: String, val icon: ImageVector, val route: String)

    val worshipTools = listOf(
        MenuItem("Akıllı Dini Asistan", "Doğrulanmış kaynaklı İslami soru-cevap ve sesli yanıt", Icons.Rounded.SmartToy, Screen.AiAssistant.route),
        MenuItem("Kaza Namazı Takipçisi", "5 vakit borç hesabı, hedef ve ilerleme", Icons.Rounded.HistoryToggleOff, Screen.KazaTracker.route),
        MenuItem("Hafızlık ve Ezber Modu", "Ayet gizleme testi, tekrar ve ezber takibi", Icons.Rounded.Psychology, Screen.Memorization.route),
        MenuItem("Kelime Kelime Kur'an Meali", "Kelime anlamları, okunuş ve kök bilgisi", Icons.Rounded.Translate, Screen.WordByWord.route),
        MenuItem("Uyku Modu & Ses Zamanlayıcı", "Kademeli ses kısarak otomatik kapatma", Icons.Rounded.Bedtime, Screen.SleepMode.route),
        MenuItem("Sesli Dua Tanıma", "Türkçe/Arapça konuşma tanıma ve dua arama", Icons.Rounded.Mic, Screen.VoiceDua.route),
        MenuItem("Zikirmatik", "Dijital tesbih ve zikir geçmişi", Icons.Rounded.TouchApp, Screen.Zikirmatik.route),
        MenuItem("Dualar ve Hadisler", "10 kategori dua ve sahih hadisler", Icons.Rounded.MenuBook, Screen.DuasHadiths.route),
        MenuItem("Esmâü'l Hüsnâ", "Allah'ın 99 güzel ismi", Icons.Rounded.AutoAwesome, Screen.Esma.route),
        MenuItem("Amel Defteri", "Namaz, Kur'an, oruç istatistikleri", Icons.Rounded.CheckCircle, Screen.AmelDefteri.route),
        MenuItem("İstatistikler & CSV Dışa Aktar", "7 günlük grafikler ve rapor paylaşımı", Icons.Rounded.BarChart, Screen.StatisticsExport.route),
        MenuItem("Hatırlatıcılar", "Cuma, teheccüd, sahur ve özel uyarılar", Icons.Rounded.Alarm, Screen.Reminders.route)
    )

    val calendarAndLife = listOf(
        MenuItem("Ramazan & Mukabele Merkezi", "30 cüz hatim takibi ve Kadir Gecesi sayacı", Icons.Rounded.NightsStay, Screen.RamadanCenter.route),
        MenuItem("Kıble AR Kamera Modu", "Kamera ve sensör füzyonu ile canlı kıble yönü", Icons.Rounded.CameraAlt, Screen.QiblaAr.route),
        MenuItem("İslami Bilgi Yarışması", "Kategorili, seviyeli ve süreli yarışma", Icons.Rounded.Quiz, Screen.Quiz.route),
        MenuItem("İslam Tarihi & Peygamberler", "Kronolojik kütüphane ve kaynakça", Icons.Rounded.AccountBalance, Screen.IslamicHistory.route),
        MenuItem("Aile İbadet Takvimi", "Yetişkin/çocuk profilleri ve haftalık takip", Icons.Rounded.FamilyRestroom, Screen.FamilyCalendar.route),
        MenuItem("Cami ve Helal Restoranlar", "Doğrulanmış etiketli mekanlar ve yol tarifi", Icons.Rounded.Restaurant, Screen.HalalPlaces.route),
        MenuItem("Hicri Takvim & Ramazan", "İmsakiye, dini günler, tarih çevirici", Icons.Rounded.CalendarMonth, Screen.CalendarRamadan.route),
        MenuItem("Zekât Hesaplayıcı", "Altın, gümüş, nakit ve ticari mal", Icons.Rounded.Calculate, Screen.Zakat.route),
        MenuItem("Yakın Camiler", "Konuma göre camiler ve yol tarifi", Icons.Rounded.Mosque, Screen.NearbyMosques.route),
        MenuItem("Hava Durumu", "Güncel ve 5 günlük tahmin", Icons.Rounded.WbSunny, Screen.Weather.route),
        MenuItem("Kâbe Canlı İzleme", "Resmi Mescid-i Haram yayını", Icons.Rounded.LiveTv, Screen.KaabaLive.route),
        MenuItem("Dua Kardeşliği & Hatim", "Çevrimiçi topluluk (Sunucu durumu)", Icons.Rounded.Group, Screen.CommunityFeatures.route)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Özellikler ve Ayarlar", style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = { onNavigate(Screen.GlobalSearch.route) }) {
                    Icon(Icons.Rounded.Search, contentDescription = "Genel Arama")
                }
            }
        }

        item { Text("İbadet Araçları", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
        items(worshipTools) { item ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable { onNavigate(item.route) }) {
                ListItem(
                    leadingContent = { Icon(item.icon, contentDescription = null, tint = OrangePrimary) },
                    headlineContent = { Text(item.title, fontWeight = FontWeight.SemiBold) },
                    supportingContent = { Text(item.subtitle) },
                    trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) }
                )
            }
        }

        item { Text("Takvim, Yaşam ve Rehber", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
        items(calendarAndLife) { item ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable { onNavigate(item.route) }) {
                ListItem(
                    leadingContent = { Icon(item.icon, contentDescription = null, tint = OrangePrimary) },
                    headlineContent = { Text(item.title, fontWeight = FontWeight.SemiBold) },
                    supportingContent = { Text(item.subtitle) },
                    trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) }
                )
            }
        }

        // Personalization Section
        item {
            Text("Kişiselleştirme", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
            Spacer(Modifier.height(6.dp))
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tema Modu", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemeMode.AUTO to "Otomatik",
                            ThemeMode.LIGHT to "Açık",
                            ThemeMode.DARK to "Koyu"
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { viewModel.updateTheme(mode) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("Vurgu Rengi", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(0xFFF57C00L, 0xFFE65100L, 0xFF1B5E20L, 0xFF0D47A1L).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .clickable { viewModel.updateTheme(prefs.themeMode, hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (prefs.accentHex == hex) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Text("Yazı Boyutu (${String.format("%.2fx", prefs.fontScale)})", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = prefs.fontScale,
                        onValueChange = { viewModel.updateFontScales(it, prefs.arabicFontScale) },
                        valueRange = 0.85f..1.30f
                    )

                    Text("Dil (Çoklu Dil Altyapısı)", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.languageCode == "tr",
                            onClick = { viewModel.updateLanguage("tr") },
                            label = { Text("Türkçe") }
                        )
                        FilterChip(
                            selected = prefs.languageCode == "en",
                            onClick = { viewModel.updateLanguage("en") },
                            label = { Text("English (Hazır)") }
                        )
                    }
                }
            }
        }

        // Privacy & Free Usage Disclosure
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { showPrivacyDialog = true }) {
                ListItem(
                    leadingContent = { Icon(Icons.Rounded.Security, contentDescription = null, tint = OrangePrimary) },
                    headlineContent = { Text("Gizlilik, İzinler ve Reklamsız Kullanım") },
                    supportingContent = { Text("Konum ve veri güvenliği bilgilendirmesi") },
                    trailingContent = { Icon(Icons.Rounded.Info, contentDescription = null) }
                )
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Gizlilik ve Kullanım Politikası") },
            text = {
                Text(
                    "• Tüm temel özellikler tamamen ücretsizdir.\n" +
                    "• Uygulama, ibadet ve namaz vakitlerini bölen tam ekran reklam içermez.\n" +
                    "• Konum izni yalnızca namaz vakti, kıble pusulası ve yakın camiler için kullanılır.\n" +
                    "• Zikir, amel defteri, favoriler ve hatırlatıcı verileriniz yalnızca cihazınızda (Room/DataStore) saklanır; izinsiz sunucuya gönderilmez."
                )
            },
            confirmButton = { Button(onClick = { showPrivacyDialog = false }) { Text("Anladım") } }
        )
    }
}

@Composable
fun GlobalSearchScreen(
    onNavigate: (String) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val surahMatches = remember(query) {
        if (query.isBlank()) emptyList()
        else SurahCatalog.allSurahs.filter { it.turkishName.contains(query, ignoreCase = true) }.take(8)
    }
    val duaMatches = remember(query) {
        if (query.isBlank()) emptyList()
        else StaticIslamicData.duas.filter {
            it.title.contains(query, ignoreCase = true) || it.meaning.contains(query, ignoreCase = true)
        }.take(6)
    }
    val hadithMatches = remember(query) {
        if (query.isBlank()) emptyList()
        else StaticIslamicData.hadiths.filter {
            it.title.contains(query, ignoreCase = true) || it.turkish.contains(query, ignoreCase = true)
        }.take(6)
    }
    val esmaMatches = remember(query) {
        if (query.isBlank()) emptyList()
        else EsmaCatalog.allNames.filter {
            it.nameTr.contains(query, ignoreCase = true) || it.meaning.contains(query, ignoreCase = true)
        }.take(6)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Sure, dua, hadis, esma veya özellik ara...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (surahMatches.isNotEmpty()) {
                item { Text("Sureler", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
                items(surahMatches) { s ->
                    ListItem(
                        headlineContent = { Text("${s.number}. ${s.turkishName}") },
                        supportingContent = { Text("${s.ayahCount} Ayet") },
                        modifier = Modifier.clickable {
                            onOpenSurah(s.number)
                            onNavigate(Screen.Quran.route)
                        }
                    )
                }
            }
            if (duaMatches.isNotEmpty()) {
                item { Text("Dualar", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
                items(duaMatches) { d ->
                    ListItem(
                        headlineContent = { Text(d.title) },
                        supportingContent = { Text(d.meaning, maxLines = 2) },
                        modifier = Modifier.clickable { onNavigate(Screen.DuasHadiths.route) }
                    )
                }
            }
            if (hadithMatches.isNotEmpty()) {
                item { Text("Hadisler", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
                items(hadithMatches) { h ->
                    ListItem(
                        headlineContent = { Text(h.title) },
                        supportingContent = { Text(h.turkish, maxLines = 2) },
                        modifier = Modifier.clickable { onNavigate(Screen.DuasHadiths.route) }
                    )
                }
            }
            if (esmaMatches.isNotEmpty()) {
                item { Text("Esmâü'l Hüsnâ", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
                items(esmaMatches) { e ->
                    ListItem(
                        headlineContent = { Text("${e.number}. ${e.nameTr}") },
                        supportingContent = { Text(e.meaning) },
                        modifier = Modifier.clickable { onNavigate(Screen.Esma.route) }
                    )
                }
            }
        }
    }
}
