package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogItem
import com.example.data.ContentType
import com.example.ui.AvOttPosterCard
import com.example.ui.AvOttTopBar
import com.example.ui.PosterArtwork
import com.example.ui.SubScreenTopBar
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftWhite

@Composable
fun MoviesScreen(
    movies: List<CatalogItem>,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onItemClick: (CatalogItem) -> Unit
) {
    CatalogGridScreen(
        heading = "Movies",
        subtitle = "Cinema crafted for the obsidian screen",
        items = movies,
        isSquare = false,
        unreadNotifications = unreadNotifications,
        onSearchClick = onSearchClick,
        onNotificationsClick = onNotificationsClick,
        onItemClick = onItemClick
    )
}

@Composable
fun SeriesScreen(
    series: List<CatalogItem>,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onItemClick: (CatalogItem) -> Unit
) {
    CatalogGridScreen(
        heading = "Web Series",
        subtitle = "Serialized prestige drama & originals",
        items = series,
        isSquare = false,
        unreadNotifications = unreadNotifications,
        onSearchClick = onSearchClick,
        onNotificationsClick = onNotificationsClick,
        onItemClick = onItemClick
    )
}

@Composable
private fun CatalogGridScreen(
    heading: String,
    subtitle: String,
    items: List<CatalogItem>,
    isSquare: Boolean,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onItemClick: (CatalogItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        AvOttTopBar(
            unreadNotifications = unreadNotifications,
            onSearchClick = onSearchClick,
            onNotificationsClick = onNotificationsClick
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(text = heading, style = MaterialTheme.typography.headlineLarge, color = SoftWhite)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.id }) { item ->
                AvOttPosterCard(
                    title = item.title,
                    posterKey = item.posterKey,
                    isSquare = isSquare,
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}

@Composable
fun MusicScreen(
    tracks: List<CatalogItem>,
    currentTrackId: String?,
    isPlaying: Boolean,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPlayTrack: (CatalogItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        AvOttTopBar(
            unreadNotifications = unreadNotifications,
            onSearchClick = onSearchClick,
            onNotificationsClick = onNotificationsClick
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(text = "Music Lounge", style = MaterialTheme.typography.headlineLarge, color = SoftWhite)
            Text(
                text = "Background streaming with synchronized playback controls",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 132.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tracks, key = { it.id }) { track ->
                val isCurrent = track.id == currentTrackId
                Surface(
                    color = if (isCurrent) DeepEmerald.copy(alpha = 0.4f) else DarkSurface,
                    border = BorderStroke(1.dp, if (isCurrent) EmeraldGlow else DarkBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayTrack(track) }
                        .testTag("music_track_${track.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PosterArtwork(
                            posterKey = track.posterKey,
                            contentDescription = track.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCurrent) GoldLight else SoftWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artistOrDirector.ifBlank { "AV OTT Studio" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onPlayTrack(track) },
                            modifier = Modifier.testTag("play_track_button_${track.id}")
                        ) {
                            Icon(
                                imageVector = if (isCurrent && isPlaying) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                                contentDescription = "Play track",
                                tint = if (isCurrent) EmeraldGlow else ChampagneGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    catalog: List<CatalogItem>,
    onBack: () -> Unit,
    onItemClick: (CatalogItem) -> Unit
) {
    BackHandler(onBack = onBack)

    var query by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf<ContentType?>(null) }

    val results = remember(catalog, query, filterType) {
        catalog.filter { item ->
            val matchesType = filterType == null || item.contentType == filterType
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.artistOrDirector.contains(q, ignoreCase = true) ||
                item.section.contains(q, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        SubScreenTopBar(title = "Search", onBack = onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search movies, web series, music...", color = MutedText) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = MutedText)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChampagneGold,
                unfocusedBorderColor = DarkBorder,
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedTextColor = SoftWhite,
                unfocusedTextColor = SoftWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("search_input_field")
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(null to "All", ContentType.MOVIE to "Movies", ContentType.SERIES to "Series", ContentType.MUSIC to "Music").forEach { (type, label) ->
                FilterChip(
                    selected = filterType == type,
                    onClick = { filterType = type },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepEmerald,
                        selectedLabelColor = GoldLight,
                        containerColor = DarkSurface,
                        labelColor = MutedText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filterType == type,
                        borderColor = DarkBorder,
                        selectedBorderColor = EmeraldGlow
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (results.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No matching titles found.", color = MutedText, style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { it.id }) { item ->
                    AvOttPosterCard(
                        title = item.title,
                        posterKey = item.posterKey,
                        isSquare = item.contentType == ContentType.MUSIC,
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}
