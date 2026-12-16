package com.ezanvakti.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.local.QuranVerseCacheEntity
import com.ezanvakti.app.data.local.SurahCatalog
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.theme.SuccessGreen
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun QuranScreen(viewModel: MainViewModel) {
    val prefs by viewModel.prefs.collectAsState()
    val selectedSurah by viewModel.selectedSurahNumber.collectAsState()
    val verses by viewModel.surahVerses.collectAsState()
    val loading by viewModel.quranLoading.collectAsState()
    val error by viewModel.quranError.collectAsState()
    val favorites by viewModel.favoriteVerses.collectAsState()
    val history by viewModel.readingHistory.collectAsState()
    val audioState by viewModel.audioState.collectAsState()

    var mode by remember { mutableStateOf("LIST") } // LIST, READER
    var listTab by remember { mutableIntStateOf(0) } // 0: Sureler, 1: Cüzler, 2: Sayfalar, 3: Favoriler, 4: Geçmiş
    var searchQuery by remember { mutableStateOf("") }
    var horizontalMode by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var verseSearchResults by remember { mutableStateOf<List<QuranVerseCacheEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    if (mode == "LIST") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Kur'an-ı Kerim", style = MaterialTheme.typography.headlineMedium)
                Row {
                    IconButton(onClick = { showJumpDialog = true }) {
                        Icon(Icons.Rounded.FastForward, contentDescription = "Sure/Ayete Git")
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Okuma Ayarları")
                    }
                }
            }

            // Continue Reading Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable {
                        viewModel.openSurah(prefs.lastReadSurah)
                        mode = "READER"
                    }
            ) {
                val lastInfo = SurahCatalog.getByNumber(prefs.lastReadSurah)
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kaldığın Yerden Devam Et", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("${lastInfo.number}. ${lastInfo.turkishName} • ${prefs.lastReadAyah}. Ayet", style = MaterialTheme.typography.titleMedium)
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { q ->
                    searchQuery = q
                    if (q.length >= 3) {
                        scope.launch { verseSearchResults = viewModel.searchQuranVerses(q) }
                    } else {
                        verseSearchResults = emptyList()
                    }
                },
                placeholder = { Text("Sure veya mealde ayet ara...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            ScrollableTabRow(selectedTabIndex = listTab, edgePadding = 0.dp) {
                Tab(selected = listTab == 0, onClick = { listTab = 0 }, text = { Text("Sureler (114)") })
                Tab(selected = listTab == 1, onClick = { listTab = 1 }, text = { Text("Cüzler (30)") })
                Tab(selected = listTab == 2, onClick = { listTab = 2 }, text = { Text("Sayfalar") })
                Tab(selected = listTab == 3, onClick = { listTab = 3 }, text = { Text("Favoriler") })
                Tab(selected = listTab == 4, onClick = { listTab = 4 }, text = { Text("Geçmiş") })
            }

            Spacer(Modifier.height(8.dp))

            if (verseSearchResults.isNotEmpty()) {
                Text("Önbellekteki Ayet Eşleşmeleri", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                LazyColumn(modifier = Modifier.heightIn(max = 160.dp)) {
                    items(verseSearchResults) { v ->
                        val sName = SurahCatalog.getByNumber(v.surahNumber).turkishName
                        ListItem(
                            headlineContent = { Text("$sName ${v.ayahNumber}. Ayet") },
                            supportingContent = { Text(v.turkishText, maxLines = 2) },
                            modifier = Modifier.clickable {
                                viewModel.openSurah(v.surahNumber)
                                mode = "READER"
                            }
                        )
                    }
                }
                HorizontalDivider()
            }

            when (listTab) {
                0 -> {
                    val filtered = remember(searchQuery) {
                        SurahCatalog.allSurahs.filter {
                            it.turkishName.contains(searchQuery, ignoreCase = true) ||
                                it.number.toString() == searchQuery.trim()
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered) { surah ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.openSurah(surah.number)
                                        mode = "READER"
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    "${surah.number}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(surah.turkishName, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${surah.ayahCount} Ayet • ${surah.revelationType} • Cüz ${surah.startJuz}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = surah.arabicName,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items((1..30).toList()) { juz ->
                            val firstSurah = SurahCatalog.allSurahs.firstOrNull { it.startJuz == juz }
                                ?: SurahCatalog.allSurahs.last { it.startJuz <= juz }
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    viewModel.openSurah(firstSurah.number)
                                    mode = "READER"
                                }
                            ) {
                                ListItem(
                                    headlineContent = { Text("$juz. Cüz") },
                                    supportingContent = { Text("${firstSurah.turkishName} Suresi'nden başlar (Sayfa ${firstSurah.startPage})") },
                                    trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..604).toList()) { page ->
                            val surahOnPage = SurahCatalog.allSurahs.lastOrNull { it.startPage <= page } ?: SurahCatalog.allSurahs.first()
                            ListItem(
                                headlineContent = { Text("Sayfa $page") },
                                supportingContent = { Text("${surahOnPage.turkishName} Suresi (Cüz ${surahOnPage.startJuz})") },
                                modifier = Modifier.clickable {
                                    viewModel.openSurah(surahOnPage.number)
                                    mode = "READER"
                                }
                            )
                        }
                    }
                }
                3 -> {
                    if (favorites.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Henüz favori ayet eklenmedi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(favorites) { fav ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        viewModel.openSurah(fav.surahNumber)
                                        mode = "READER"
                                    }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            "${fav.surahName} • ${fav.ayahNumber}. Ayet ${if (fav.isBookmark) "(Ayraç)" else ""}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(fav.arabicText, fontSize = 18.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                        Spacer(Modifier.height(4.dp))
                                        Text(fav.turkishText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    if (history.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Okuma geçmişi henüz boş.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(history) { h ->
                                ListItem(
                                    headlineContent = { Text("${h.surahName} Suresi") },
                                    supportingContent = { Text("${h.ayahNumber}. Ayet") },
                                    modifier = Modifier.clickable {
                                        viewModel.openSurah(h.surahNumber)
                                        mode = "READER"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // READER MODE
        val surahInfo = SurahCatalog.getByNumber(selectedSurah)
        val context = LocalContext.current
        val clipboard = LocalClipboardManager.current
        val isDownloaded = selectedSurah in audioState.downloadedSurahs

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Top Reader Bar
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { mode = "LIST" }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri")
                        }
                        Column {
                            Text("${surahInfo.number}. ${surahInfo.turkishName}", style = MaterialTheme.typography.titleMedium)
                            Text("${surahInfo.ayahCount} Ayet • ${surahInfo.arabicName}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Row {
                        IconButton(onClick = { horizontalMode = !horizontalMode }) {
                            Icon(
                                if (horizontalMode) Icons.Rounded.ViewAgenda else Icons.Rounded.MenuBook,
                                contentDescription = "Yatay/Dikey Mod"
                            )
                        }
                        IconButton(onClick = { viewModel.downloadCurrentSurahAudio() }) {
                            Icon(
                                if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                contentDescription = "Çevrimdışı İndir",
                                tint = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { showSettingsDialog = true }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Ayarlar")
                        }
                    }
                }
            }

            if (audioState.downloadProgress != null) {
                LinearProgressIndicator(
                    progress = { audioState.downloadProgress ?: 0f },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (loading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(error ?: "", textAlign = TextAlign.Center)
                        Button(onClick = { viewModel.openSurah(selectedSurah) }) { Text("Tekrar Dene") }
                    }
                }
            } else if (horizontalMode && verses.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { verses.size })
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { idx ->
                    val v = verses[idx]
                    val isFav = favorites.any { it.surahNumber == v.surahNumber && it.ayahNumber == v.ayahNumber }
                    val isPlayingThis = audioState.isPlaying && audioState.currentSurah == v.surahNumber && audioState.currentAyah == v.ayahNumber
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        AyahCard(
                            verse = v,
                            surahName = surahInfo.turkishName,
                            arabicScale = prefs.arabicFontScale,
                            showTajweed = prefs.showTajweedColors,
                            isFavorite = isFav,
                            isPlaying = isPlayingThis,
                            onPlay = { viewModel.playAyah(v.ayahNumber) },
                            onFav = { viewModel.toggleFavoriteVerse(v, isFav) },
                            onBookmark = { viewModel.bookmarkVerse(v) },
                            onCopy = {
                                clipboard.setText(AnnotatedString("${v.arabicText}\n\n${v.turkishText} (${surahInfo.turkishName} ${v.ayahNumber})"))
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${v.arabicText}\n\n${v.turkishText}\n— ${surahInfo.turkishName} Suresi, ${v.ayahNumber}. Ayet")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Ayeti Paylaş"))
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(verses) { v ->
                        val isFav = favorites.any { it.surahNumber == v.surahNumber && it.ayahNumber == v.ayahNumber }
                        val isPlayingThis = audioState.isPlaying && audioState.currentSurah == v.surahNumber && audioState.currentAyah == v.ayahNumber
                        AyahCard(
                            verse = v,
                            surahName = surahInfo.turkishName,
                            arabicScale = prefs.arabicFontScale,
                            showTajweed = prefs.showTajweedColors,
                            isFavorite = isFav,
                            isPlaying = isPlayingThis,
                            onPlay = { viewModel.playAyah(v.ayahNumber) },
                            onFav = { viewModel.toggleFavoriteVerse(v, isFav) },
                            onBookmark = { viewModel.bookmarkVerse(v) },
                            onCopy = {
                                clipboard.setText(AnnotatedString("${v.arabicText}\n\n${v.turkishText} (${surahInfo.turkishName} ${v.ayahNumber})"))
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${v.arabicText}\n\n${v.turkishText}\n— ${surahInfo.turkishName} Suresi, ${v.ayahNumber}. Ayet")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Ayeti Paylaş"))
                            }
                        )
                    }
                }
            }

            // Audio Player Control Bar
            Surface(color = NavyDark, tonalElevation = 6.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${SurahCatalog.getByNumber(audioState.currentSurah).turkishName} • Ayet ${audioState.currentAyah}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                val nextSpeed = when (audioState.speed) {
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    1.5f -> 0.75f
                                    else -> 1.0f
                                }
                                viewModel.setAudioSpeed(nextSpeed)
                            }) {
                                Text("${audioState.speed}x", color = OrangePrimary)
                            }
                            IconButton(onClick = { viewModel.toggleAudioRepeat() }) {
                                Icon(
                                    Icons.Rounded.RepeatOne,
                                    contentDescription = "Tekrar",
                                    tint = if (audioState.repeatAyah) OrangePrimary else Color.Gray
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(onClick = { viewModel.prevAudioAyah() }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Önceki", tint = Color.White)
                        }
                        FloatingActionButton(
                            onClick = { viewModel.toggleAudioPlayPause() },
                            containerColor = OrangePrimary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Oynat/Duraklat",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { viewModel.nextAudioAyah() }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Sonraki", tint = Color.White)
                        }
                        Slider(
                            value = audioState.volume,
                            onValueChange = { viewModel.setAudioVolume(it) },
                            modifier = Modifier.width(90.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        QuranSettingsDialog(
            arabicScale = prefs.arabicFontScale,
            showTajweed = prefs.showTajweedColors,
            selectedMeal = prefs.selectedMealId,
            reciterId = audioState.reciterId,
            reciters = viewModel.reciters,
            autoNextSurah = audioState.autoNextSurah,
            onUpdateScale = { viewModel.updateFontScales(prefs.fontScale, it) },
            onUpdatePrefs = { tajweed, meal -> viewModel.updateQuranPrefs(tajweed, meal) },
            onUpdateReciter = { viewModel.setReciter(it) },
            onToggleAutoNext = { viewModel.toggleAutoNextSurah() },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showJumpDialog) {
        var surahInput by remember { mutableStateOf(selectedSurah.toString()) }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("Sureye Git (1-114)") },
            text = {
                OutlinedTextField(
                    value = surahInput,
                    onValueChange = { surahInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Sure Numarası") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val num = surahInput.toIntOrNull()?.coerceIn(1, 114) ?: 1
                    viewModel.openSurah(num)
                    mode = "READER"
                    showJumpDialog = false
                }) { Text("Git") }
            },
            dismissButton = { TextButton(onClick = { showJumpDialog = false }) { Text("İptal") } }
        )
    }
}

@Composable
private fun AyahCard(
    verse: QuranVerseCacheEntity,
    surahName: String,
    arabicScale: Float,
    showTajweed: Boolean,
    isFavorite: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onFav: () -> Unit,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "$surahName • ${verse.ayahNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onPlay) {
                        Icon(if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayCircleOutline, contentDescription = "Dinle")
                    }
                    IconButton(onClick = onFav) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (isFavorite) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onBookmark) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Ayraç")
                    }
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Kopyala")
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "Paylaş")
                    }
                }
            }

            Text(
                text = if (showTajweed) applyTajweedColors(verse.arabicText) else AnnotatedString(verse.arabicText),
                fontSize = (24 * arabicScale).sp,
                lineHeight = (38 * arabicScale).sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = verse.turkishText,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

private fun applyTajweedColors(arabic: String): AnnotatedString {
    return buildAnnotatedString {
        arabic.forEach { ch ->
            when (ch) {
                '\u0653', '\u0670' -> withStyle(SpanStyle(color = Color(0xFFD32F2F))) { append(ch) } // Med
                '\u0651' -> withStyle(SpanStyle(color = Color(0xFF2E7D32))) { append(ch) } // Şedde / Gunne
                '\u0652' -> withStyle(SpanStyle(color = Color(0xFF1565C0))) { append(ch) } // Cezim / Kalkale
                else -> append(ch)
            }
        }
    }
}

@Composable
private fun QuranSettingsDialog(
    arabicScale: Float,
    showTajweed: Boolean,
    selectedMeal: String,
    reciterId: String,
    reciters: List<com.ezanvakti.app.service.QuranReciter>,
    autoNextSurah: Boolean,
    onUpdateScale: (Float) -> Unit,
    onUpdatePrefs: (Boolean, String) -> Unit,
    onUpdateReciter: (String) -> Unit,
    onToggleAutoNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val meals = listOf(
        "tr.diyanet" to "Diyanet İşleri Başkanlığı",
        "tr.ates" to "Süleyman Ateş",
        "tr.yazir" to "Elmalılı Hamdi Yazır",
        "tr.vakfi" to "Türkiye Diyanet Vakfı"
    )
    var tajweed by remember { mutableStateOf(showTajweed) }
    var meal by remember { mutableStateOf(selectedMeal) }
    var scale by remember { mutableFloatStateOf(arabicScale) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kur'an Okuma ve Kıraat Ayarları") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text("Arapça Yazı Boyutu (${String.format("%.1fx", scale)})", fontWeight = FontWeight.SemiBold)
                    Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.8f..1.7f)
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tecvid Renklendirme")
                        Switch(checked = tajweed, onCheckedChange = { tajweed = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Otomatik Sonraki Sure")
                        Switch(checked = autoNextSurah, onCheckedChange = { onToggleAutoNext() })
                    }
                }
                item { Text("Meal Seçimi", fontWeight = FontWeight.SemiBold) }
                items(meals) { (id, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { meal = id }
                    ) {
                        RadioButton(selected = meal == id, onClick = { meal = id })
                        Text(label)
                    }
                }
                item { Text("Kıraat (Hafız) Seçimi", fontWeight = FontWeight.SemiBold) }
                items(reciters) { r ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { onUpdateReciter(r.id) }
                    ) {
                        RadioButton(selected = reciterId == r.id, onClick = { onUpdateReciter(r.id) })
                        Text(r.displayName)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onUpdateScale(scale)
                onUpdatePrefs(tajweed, meal)
                onDismiss()
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}
