package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.local.EsmaCatalog
import com.ezanvakti.app.data.local.EsmaItem
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.viewmodel.MainViewModel

@Composable
fun EsmaScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val favEsma by viewModel.favoriteEsma.collectAsState()
    var query by remember { mutableStateOf("") }
    var onlyFavs by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<EsmaItem?>(null) }

    val favSet = remember(favEsma) { favEsma.map { it.number }.toSet() }
    val filtered = remember(query, onlyFavs, favSet) {
        EsmaCatalog.allNames.filter {
            val matchQuery = it.nameTr.contains(query, ignoreCase = true) || it.meaning.contains(query, ignoreCase = true)
            val matchFav = !onlyFavs || it.number in favSet
            matchQuery && matchFav
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Esmâü'l Hüsnâ (99 İsim)", style = MaterialTheme.typography.titleLarge)
            }
            FilterChip(
                selected = onlyFavs,
                onClick = { onlyFavs = !onlyFavs },
                label = { Text("Favoriler") }
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("İsim veya anlam ara...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 155.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered) { item ->
                val isFav = item.number in favSet
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.clickable { selectedItem = item }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#${item.number}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            IconButton(
                                onClick = { viewModel.toggleFavoriteEsma(item.number, isFav) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favori",
                                    tint = if (isFav) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(item.arabic, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(item.nameTr, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        Text(item.meaning, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        val isFav = item.number in favSet
        AlertDialog(
            onDismissRequest = { selectedItem = null },
            title = { Text("${item.number}. ${item.nameTr}") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.arabic, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = OrangePrimary)
                    Text(item.meaning, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text(item.detail, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.toggleFavoriteEsma(item.number, isFav) }) {
                    Text(if (isFav) "Favoriden Çıkar" else "Favoriye Ekle")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItem = null }) { Text("Kapat") }
            }
        )
    }
}
