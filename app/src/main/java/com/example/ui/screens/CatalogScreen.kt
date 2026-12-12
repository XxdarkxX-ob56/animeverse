package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.SeedCatalog
import com.example.data.model.CatalogCategoryFilter
import com.example.data.model.GridDensityPreset
import com.example.data.model.SortOption
import com.example.ui.components.AnimePosterCard
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.StarlightWhite
import com.example.ui.viewmodel.AnimeVerseViewModel

@Composable
fun CatalogScreen(
    initialGenre: String?,
    viewModel: AnimeVerseViewModel,
    onOpenAnime: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    val customization by viewModel.effectiveCustomization.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedGenre by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedFranchise by viewModel.selectedFranchise.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val items by viewModel.filteredCatalog.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    LaunchedEffect(initialGenre) {
        if (initialGenre != null) {
            viewModel.selectGenre(initialGenre)
        }
    }

    val densityPreset = GridDensityPreset.fromKey(customization.gridColumnsMode)
    val gridCells = when (densityPreset) {
        GridDensityPreset.COMPACT -> GridCells.Fixed(3)
        GridDensityPreset.LARGE -> GridCells.Fixed(2)
        GridDensityPreset.AUTO -> GridCells.Adaptive(minSize = 152.dp)
    }
    val cardWidth = when (densityPreset) {
        GridDensityPreset.COMPACT -> 114.dp
        GridDensityPreset.LARGE -> 178.dp
        GridDensityPreset.AUTO -> 170.dp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
            .padding(top = 12.dp)
    ) {
        Text(
            text = "Catálogo AnimeVerse",
            style = MaterialTheme.typography.headlineLarge,
            color = StarlightWhite,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.updateSearch(it) },
            placeholder = { Text("Buscar título, Dragon Ball, Los Simpson, género...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = style.secondaryAccent) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearch("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda", tint = StarlightWhite)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(style.cardCornerDp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = style.surfaceCard,
                unfocusedContainerColor = style.surfaceCard,
                focusedBorderColor = style.secondaryAccent,
                unfocusedBorderColor = style.borderGlow,
                focusedTextColor = StarlightWhite,
                unfocusedTextColor = StarlightWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("catalog_search_input")
        )

        Spacer(Modifier.height(8.dp))

        // Catalog categories & franchise filter row (Populares, Recientes, Clásicos, Películas, Temporadas, Series, OVAs, Especiales)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CatalogCategoryFilter.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.selectCatalogCategory(cat) },
                    label = { Text(cat.labelEs) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = style.secondaryAccent,
                        selectedLabelColor = Color(0xFF110A1E),
                        containerColor = style.surfaceCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("category_chip_${cat.key}")
                )
            }
            items(listOf("Dragon Ball", "Los Simpson")) { franchise ->
                val isSelected = selectedFranchise == franchise
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        viewModel.selectFranchise(if (isSelected) null else franchise)
                    },
                    label = { Text(franchise) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = style.tertiaryAccent,
                        selectedLabelColor = Color(0xFF110A1E),
                        containerColor = style.surfaceCard,
                        labelColor = style.secondaryAccent
                    ),
                    border = BorderStroke(1.dp, style.tertiaryAccent.copy(alpha = 0.6f))
                )
            }
        }

        // Genres filter row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedGenre == null,
                    onClick = { viewModel.selectGenre(null) },
                    label = { Text("Todos los géneros") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = style.primaryAccent,
                        selectedLabelColor = Color(0xFF110A1E),
                        containerColor = style.surfaceCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            items(SeedCatalog.allGenresEs) { genre ->
                FilterChip(
                    selected = selectedGenre == genre,
                    onClick = { viewModel.selectGenre(if (selectedGenre == genre) null else genre) },
                    label = { Text(genre) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = style.primaryAccent,
                        selectedLabelColor = Color(0xFF110A1E),
                        containerColor = style.surfaceCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Sort chips (includes Cronológico)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SortOption.entries) { opt ->
                FilterChip(
                    selected = sortOption == opt,
                    onClick = { viewModel.selectSort(opt) },
                    label = { Text(opt.labelEs, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = style.secondaryAccent.copy(alpha = 0.25f),
                        selectedLabelColor = style.secondaryAccent,
                        containerColor = style.surfaceCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, if (sortOption == opt) style.secondaryAccent else style.borderGlow)
                )
            }
        }

        if (isSearching) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                color = style.secondaryAccent
            )
        }

        if (items.isEmpty() && !isSearching) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No se encontraron títulos con esos filtros.",
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Prueba limpiando la búsqueda, cambiando la categoría o seleccionando otro género.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = gridCells,
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (densityPreset == GridDensityPreset.COMPACT) 8.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { anime ->
                    AnimePosterCard(
                        anime = anime,
                        onClick = { onOpenAnime(anime.id) },
                        cardWidth = cardWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
