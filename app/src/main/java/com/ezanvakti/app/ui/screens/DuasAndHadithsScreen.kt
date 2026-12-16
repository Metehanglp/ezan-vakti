package com.ezanvakti.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.local.StaticIslamicData
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.viewmodel.MainViewModel

@Composable
fun DuasAndHadithsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val favDuas by viewModel.favoriteDuas.collectAsState()
    var mainTab by remember { mutableIntStateOf(0) } // 0: Dualar, 1: Hadisler, 2: Favoriler
    var selectedCategory by remember { mutableStateOf("Tümü") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Dualar ve Hadisler", style = MaterialTheme.typography.headlineMedium)
        }

        TabRow(selectedTabIndex = mainTab) {
            Tab(selected = mainTab == 0, onClick = { mainTab = 0 }, text = { Text("Dualar") })
            Tab(selected = mainTab == 1, onClick = { mainTab = 1 }, text = { Text("Hadisler") })
            Tab(selected = mainTab == 2, onClick = { mainTab = 2 }, text = { Text("Favoriler (${favDuas.size})") })
        }

        when (mainTab) {
            0 -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Tümü") + StaticIslamicData.duaCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                val filtered = remember(selectedCategory) {
                    if (selectedCategory == "Tümü") StaticIslamicData.duas
                    else StaticIslamicData.duas.filter { it.category == selectedCategory }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered) { dua ->
                        val isFav = favDuas.any { it.duaId == dua.id }
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dua.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Text(dua.title, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Row {
                                        IconButton(onClick = { viewModel.toggleFavoriteDua(dua, isFav) }) {
                                            Icon(
                                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Favori",
                                                tint = if (isFav) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = {
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${dua.title}\n\n${dua.arabic}\n${dua.transliteration}\n\nAnlamı: ${dua.meaning}\n(${dua.source})")
                                            }
                                            context.startActivity(Intent.createChooser(send, "Duayı Paylaş"))
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = "Paylaş")
                                        }
                                    }
                                }
                                Text(dua.arabic, fontSize = 20.sp, lineHeight = 32.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                Text(dua.transliteration, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(dua.meaning, style = MaterialTheme.typography.bodyLarge)
                                Text("Kaynak: ${dua.source}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(StaticIslamicData.hadiths) { h ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(h.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${h.title}\n\n${h.arabic}\n\n${h.turkish}\n(${h.source})")
                                        }
                                        context.startActivity(Intent.createChooser(send, "Hadisi Paylaş"))
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Paylaş")
                                    }
                                }
                                Text(h.arabic, fontSize = 20.sp, lineHeight = 32.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                Text(h.turkish, style = MaterialTheme.typography.bodyLarge)
                                Text("Kaynak: ${h.source}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            2 -> {
                if (favDuas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Henüz favori dua eklenmedi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(favDuas) { fd ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(fd.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(fd.arabicText, fontSize = 19.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                    Text(fd.meaning, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
