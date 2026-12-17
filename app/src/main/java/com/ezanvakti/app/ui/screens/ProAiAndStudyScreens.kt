package com.ezanvakti.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.local.*
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.theme.SuccessGreen
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import com.ezanvakti.app.ui.viewmodel.ProViewModel
import java.time.LocalDate
import java.util.Locale

@Composable
fun AiAssistantScreen(
    proVm: ProViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val messages by proVm.chatMessages.collectAsState()
    var input by remember { mutableStateOf("") }
    var speakReplies by remember { mutableStateOf(false) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("tr", "TR")
            }
        }
        instance
    }
    DisposableEffect(Unit) { onDispose { tts.stop(); tts.shutdown() } }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val (ans, _) = proVm.askIslamicAssistant(spoken)
                if (speakReplies) tts.speak(ans, TextToSpeech.QUEUE_FLUSH, null, "ai_reply")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Akıllı Dini Asistan", style = MaterialTheme.typography.titleLarge)
            }
            Row {
                IconButton(onClick = { speakReplies = !speakReplies }) {
                    Icon(
                        if (speakReplies) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Sesli Yanıt",
                        tint = if (speakReplies) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { proVm.clearChat() }) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Sohbeti Temizle")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(
                text = "Bilgilendirme: Bu asistan doğrulanmış çevrimdışı İslami bilgi kütüphanesini kullanır (APK içinde açık API anahtarı veya ücretli servis içermez). Ayet/hadis uydurmaz; kesin fıkhî fetva yerine kaynak ve mezhep farklarını özetler.",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(10.dp)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Abdestin farzları", "Gusül nasıl alınır?", "Namaz rekâtları", "Zekât oranı", "Orucu bozan durumlar", "Kaza namazı")) { chip ->
                AssistChip(
                    onClick = {
                        val (ans, _) = proVm.askIslamicAssistant(chip)
                        if (speakReplies) tts.speak(ans, TextToSpeech.QUEUE_FLUSH, null, "ai_chip")
                    },
                    label = { Text(chip) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Namaz, oruç, abdest, gusül, zekât, dua, Kur'an veya İslam tarihi hakkında soru sorabilirsiniz.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(messages) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) OrangePrimary else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = msg.content,
                                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (msg.sourceNote.isNotBlank()) {
                                Text(
                                    text = msg.sourceNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isUser) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!isUser) {
                                TextButton(
                                    onClick = { tts.speak(msg.content, TextToSpeech.QUEUE_FLUSH, null, "msg_${msg.id}") },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sesli Dinle", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Dini sorunuzu söyleyin...")
                }
                runCatching { voiceLauncher.launch(intent) }
            }) {
                Icon(Icons.Rounded.Mic, contentDescription = "Sesli Sor", tint = OrangePrimary)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Sorunuzu yazın...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                enabled = input.isNotBlank(),
                onClick = {
                    val q = input.trim()
                    input = ""
                    val (ans, _) = proVm.askIslamicAssistant(q)
                    if (speakReplies) tts.speak(ans, TextToSpeech.QUEUE_FLUSH, null, "ai_txt")
                }
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Gönder", tint = OrangePrimary)
            }
        }
    }
}

@Composable
fun KazaTrackerScreen(
    proVm: ProViewModel,
    onBack: () -> Unit
) {
    val debts by proVm.kazaDebts.collectAsState()
    val logs by proVm.kazaLogs.collectAsState()
    var editingDebt by remember { mutableStateOf<KazaDebtEntity?>(null) }

    val orderedNames = listOf("Sabah", "Öğle", "İkindi", "Akşam", "Yatsı")
    val mergedDebts = remember(debts) {
        val map = debts.associateBy { it.prayerName }
        orderedNames.map { map[it] ?: KazaDebtEntity(prayerName = it) }
    }

    val totalDebt = mergedDebts.sumOf { it.totalDebt }
    val totalDone = mergedDebts.sumOf { it.completedCount }
    val remaining = (totalDebt - totalDone).coerceAtLeast(0)
    val progress = if (totalDebt > 0) (totalDone.toFloat() / totalDebt.toFloat()).coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Kaza Namazı Takipçisi", style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Toplam İlerleme: %${(progress * 100).toInt()}", color = OrangePrimary, style = MaterialTheme.typography.titleMedium)
                    LinearProgressIndicator(progress = { progress }, color = OrangePrimary, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Borç: $totalDebt", color = Color.White)
                        Text("Kılınan: $totalDone", color = SuccessGreen)
                        Text("Kalan: $remaining", color = OrangePrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(mergedDebts) { d ->
            val rem = (d.totalDebt - d.completedCount).coerceAtLeast(0)
            val pct = if (d.totalDebt > 0) (d.completedCount.toFloat() / d.totalDebt.toFloat()).coerceIn(0f, 1f) else 0f
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.clickable { editingDebt = d }) {
                            Text("${d.prayerName} Kazası", style = MaterialTheme.typography.titleMedium)
                            Text("Toplam: ${d.totalDebt} • Kalan: $rem • Hedef: ${d.dailyGoal}/gün", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { proVm.markKazaCompleted(d, -1) }) { Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Geri Al") }
                            Text("${d.completedCount}", fontWeight = FontWeight.Bold, color = OrangePrimary)
                            IconButton(onClick = { proVm.markKazaCompleted(d, 1) }) { Icon(Icons.Rounded.AddCircle, contentDescription = "Kılındı", tint = OrangePrimary) }
                            IconButton(onClick = { editingDebt = d }) { Icon(Icons.Rounded.Edit, contentDescription = "Düzenle") }
                        }
                    }
                    LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item { Text("Son Kaza Kayıtları", style = MaterialTheme.typography.titleMedium) }
        if (logs.isEmpty()) {
            item { Text("Henüz kaza namazı kaydı yok.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(logs.take(25)) { log ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    ListItem(
                        headlineContent = { Text("${log.prayerName} (+${log.count})") },
                        supportingContent = { Text("${log.dateIso} • ${log.note}") },
                        trailingContent = {
                            IconButton(onClick = { proVm.deleteKazaLog(log) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil")
                            }
                        }
                    )
                }
            }
        }
    }

    editingDebt?.let { d ->
        var debtText by remember { mutableStateOf(d.totalDebt.toString()) }
        var dailyText by remember { mutableStateOf(d.dailyGoal.toString()) }
        var weeklyText by remember { mutableStateOf(d.weeklyGoal.toString()) }
        AlertDialog(
            onDismissRequest = { editingDebt = null },
            title = { Text("${d.prayerName} Borcunu Düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = debtText, onValueChange = { debtText = it.filter { c -> c.isDigit() } }, label = { Text("Toplam Kaza Borcu") })
                    OutlinedTextField(value = dailyText, onValueChange = { dailyText = it.filter { c -> c.isDigit() } }, label = { Text("Günlük Hedef") })
                    OutlinedTextField(value = weeklyText, onValueChange = { weeklyText = it.filter { c -> c.isDigit() } }, label = { Text("Haftalık Hedef") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val newTotal = debtText.toIntOrNull() ?: d.totalDebt
                    proVm.saveKazaDebt(
                        d.copy(
                            totalDebt = newTotal,
                            completedCount = d.completedCount.coerceAtMost(newTotal),
                            dailyGoal = dailyText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            weeklyGoal = weeklyText.toIntOrNull()?.coerceAtLeast(1) ?: 7
                        )
                    )
                    editingDebt = null
                }) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { editingDebt = null }) { Text("İptal") } }
        )
    }
}

@Composable
fun MemorizationScreen(
    mainVm: MainViewModel,
    proVm: ProViewModel,
    onBack: () -> Unit
) {
    val items by proVm.memorizationItems.collectAsState()
    var hideArabic by remember { mutableStateOf(false) }
    var hideMeaning by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val memorizedCount = items.count { it.isMemorized }
    val dueForReview = items.count { it.isMemorized && it.nextReviewEpochDay <= todayEpoch }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Hafızlık ve Ezber", style = MaterialTheme.typography.headlineMedium)
            }
            FloatingActionButton(onClick = { showAddDialog = true }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Ayet Ekle")
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Toplam", style = MaterialTheme.typography.labelMedium)
                    Text("${items.size}", style = MaterialTheme.typography.titleLarge)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Ezberlenen", style = MaterialTheme.typography.labelMedium)
                    Text("$memorizedCount", style = MaterialTheme.typography.titleLarge, color = SuccessGreen)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Tekrar Vakti", style = MaterialTheme.typography.labelMedium)
                    Text("$dueForReview", style = MaterialTheme.typography.titleLarge, color = OrangePrimary)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = hideArabic, onClick = { hideArabic = !hideArabic }, label = { Text("Arapça Gizle (Test)") })
            FilterChip(selected = hideMeaning, onClick = { hideMeaning = !hideMeaning }, label = { Text("Meal Gizle") })
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (items.isEmpty()) {
                item {
                    Text("Henüz ezber listesine ayet eklenmedi. Sağ üstteki + butonuyla Fâtiha, İhlâs veya dilediğiniz sure/ayeti ekleyebilirsiniz.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(items) { item ->
                val sName = SurahCatalog.getByNumber(item.surahNumber).turkishName
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$sName • ${item.ayahNumber}. Ayet", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
                            Row {
                                IconButton(onClick = { mainVm.openSurah(item.surahNumber); mainVm.playAyah(item.ayahNumber) }) {
                                    Icon(Icons.Rounded.PlayCircle, contentDescription = "Dinle")
                                }
                                IconButton(onClick = { proVm.deleteMemorization(item) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil")
                                }
                            }
                        }
                        if (!hideArabic) {
                            Text(item.arabicText, fontSize = 22.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        } else {
                            Text("••• Arapça metin gizlendi (hatırlamaya çalışın) •••", style = MaterialTheme.typography.labelMedium, fontStyle = FontStyle.Italic)
                        }
                        if (!hideMeaning) {
                            Text(item.turkishText, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tekrar: ${item.repeatCount}/${item.targetRepeats} • Aralık: ${item.intervalDays} gün", style = MaterialTheme.typography.labelMedium)
                            Row {
                                TextButton(onClick = { proVm.addOrUpdateMemorization(item.copy(repeatCount = item.repeatCount + 1)) }) {
                                    Text("+1 Tekrar")
                                }
                                FilterChip(
                                    selected = item.isMemorized,
                                    onClick = { proVm.markMemorized(item, !item.isMemorized) },
                                    label = { Text(if (item.isMemorized) "Ezberlendi" else "İşaretle") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Hazır Sure/Ayet Ekle") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    val sampleAyahs = listOf(1, 103, 108, 112, 113, 114).flatMap { StaticIslamicData.offlineFallbackVerses(it) }
                    items(sampleAyahs) { v ->
                        val name = SurahCatalog.getByNumber(v.surahNumber).turkishName
                        ListItem(
                            headlineContent = { Text("$name • ${v.ayahNumber}. Ayet") },
                            supportingContent = { Text(v.turkishText, maxLines = 1) },
                            modifier = Modifier.clickable {
                                proVm.addOrUpdateMemorization(
                                    MemorizationItemEntity(
                                        surahNumber = v.surahNumber,
                                        ayahNumber = v.ayahNumber,
                                        arabicText = v.arabicText,
                                        turkishText = v.turkishText,
                                        nextReviewEpochDay = LocalDate.now().toEpochDay()
                                    )
                                )
                                showAddDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddDialog = false }) { Text("Kapat") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordByWordQuranScreen(
    proVm: ProViewModel,
    onBack: () -> Unit
) {
    val favWords by proVm.favoriteWords.collectAsState()
    var fontScale by remember { mutableFloatStateOf(1.0f) }
    var selectedWord by remember { mutableStateOf<Triple<Int, Int, WordByWordItem>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Kelime Kelime Meal", style = MaterialTheme.typography.headlineMedium)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Yazı Boyutu:", style = MaterialTheme.typography.labelMedium)
            Slider(value = fontScale, onValueChange = { fontScale = it }, valueRange = 0.85f..1.45f, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
        }

        Text(
            "Doğrulanmış kelime kelime veri seti (Fâtiha, İhlâs, Kevser). Kelimeye dokunarak okunuş/kök bilgisini görebilir ve favorilere ekleyebilirsiniz.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ProIslamicCatalogs.wordByWordAyahs) { ayah ->
                val sName = SurahCatalog.getByNumber(ayah.surahNumber).turkishName
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$sName • ${ayah.ayahNumber}. Ayet", style = MaterialTheme.typography.labelMedium, color = OrangePrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ayah.words.forEach { w ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable { selectedWord = Triple(ayah.surahNumber, ayah.ayahNumber, w) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(w.arabic, fontSize = (20 * fontScale).sp, fontWeight = FontWeight.Bold)
                                        Text(w.meaning, fontSize = (11 * fontScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        Text(ayah.fullTurkish, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (favWords.isNotEmpty()) {
                item { Text("Favori Kelimeler (${favWords.size})", style = MaterialTheme.typography.titleMedium, color = OrangePrimary) }
                items(favWords) { fw ->
                    Card(shape = RoundedCornerShape(12.dp)) {
                        ListItem(
                            headlineContent = { Text("${fw.arabicWord} — ${fw.turkishMeaning}") },
                            supportingContent = { Text("Okunuş: ${fw.transliteration}${if (fw.rootInfo.isNotBlank()) " • Kök: ${fw.rootInfo}" else ""}") },
                            trailingContent = {
                                IconButton(onClick = { proVm.deleteFavoriteWord(fw) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    selectedWord?.let { (surah, ayah, w) ->
        AlertDialog(
            onDismissRequest = { selectedWord = null },
            title = { Text("Kelime Detayı") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(w.arabic, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = OrangePrimary)
                    Text("Okunuş: ${w.transliteration}", style = MaterialTheme.typography.titleMedium)
                    Text("Anlam: ${w.meaning}", style = MaterialTheme.typography.bodyLarge)
                    if (w.root.isNotBlank()) {
                        Text("Kök Bilgisi: ${w.root}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    proVm.saveFavoriteWord(surah, ayah, w)
                    selectedWord = null
                }) { Text("Favorilere Kaydet") }
            },
            dismissButton = { TextButton(onClick = { selectedWord = null }) { Text("Kapat") } }
        )
    }
}

@Composable
fun SleepModeScreen(
    proVm: ProViewModel,
    onBack: () -> Unit
) {
    val secondsLeft by proVm.sleepSecondsLeft.collectAsState()
    var customMinutes by remember { mutableStateOf("20") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Uyku Modu & Zamanlayıcı", style = MaterialTheme.typography.headlineMedium)
        }

        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(44.dp))
                val mm = secondsLeft / 60
                val ss = secondsLeft % 60
                Text(
                    text = if (secondsLeft > 0) String.format("%02d:%02d", mm, ss) else "Kapalı",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (secondsLeft > 0) "Süre dolduğunda Kur'an sesi yavaşça kısılarak kapatılır."
                    else "Bir süre seçerek otomatik ses kapatmayı başlatın.",
                    color = Color(0xFFB8C4D4),
                    textAlign = TextAlign.Center
                )
                if (secondsLeft > 0) {
                    OutlinedButton(onClick = { proVm.cancelSleepTimer() }) {
                        Text("Zamanlayıcıyı İptal Et", color = OrangePrimary)
                    }
                }
            }
        }

        Text("Hızlı Süre Seçimi", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 30, 45, 60, 90).forEach { m ->
                FilterChip(
                    selected = false,
                    onClick = { proVm.startSleepTimer(m) },
                    label = { Text("${m} dk") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Özel Süre", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customMinutes,
                        onValueChange = { customMinutes = it.filter { c -> c.isDigit() } },
                        label = { Text("Dakika") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { proVm.startSleepTimer(customMinutes.toIntOrNull()?.coerceAtLeast(1) ?: 15) }) {
                        Text("Başlat")
                    }
                }
            }
        }
    }
}
