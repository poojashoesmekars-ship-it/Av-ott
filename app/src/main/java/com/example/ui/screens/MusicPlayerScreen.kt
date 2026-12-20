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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogItem
import com.example.ui.MusicPlayerState
import com.example.ui.PosterArtwork
import com.example.ui.SubScreenTopBar
import com.example.ui.formatDurationSeconds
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
fun MusicPlayerScreen(
    state: MusicPlayerState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onPlayTrack: (CatalogItem) -> Unit
) {
    BackHandler(onBack = onBack)

    val track = state.currentTrack
    val safeDuration = state.durationMs.coerceAtLeast(1L)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepEmerald.copy(alpha = 0.55f), ObsidianBlack, ObsidianBlack)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
            item {
                SubScreenTopBar(title = "Now Playing", onBack = onBack)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (track == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Select a track from Music Lounge to begin.", color = MutedText)
                    }
                }
            } else {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                            color = DarkSurface,
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .aspectRatio(1f)
                        ) {
                            PosterArtwork(
                                posterKey = track.posterKey,
                                contentDescription = track.title,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = SoftWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = track.artistOrDirector.ifBlank { "AV OTT Music Lounge" },
                            style = MaterialTheme.typography.bodyLarge,
                            color = ChampagneGold
                        )

                        if (state.playbackError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.playbackError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Slider(
                            value = (state.positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction -> onSeek((fraction * safeDuration).toLong()) },
                            colors = SliderDefaults.colors(
                                thumbColor = ChampagneGold,
                                activeTrackColor = EmeraldGlow,
                                inactiveTrackColor = DarkBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatDurationSeconds(state.positionMs / 1000L), style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text(formatDurationSeconds(state.durationMs / 1000L), style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onToggleShuffle) {
                                Icon(
                                    imageVector = Icons.Default.Shuffle,
                                    contentDescription = "Shuffle",
                                    tint = if (state.shuffleEnabled) EmeraldGlow else MutedText
                                )
                            }
                            IconButton(onClick = onPrev) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous track", tint = SoftWhite, modifier = Modifier.size(34.dp))
                            }
                            Surface(
                                shape = CircleShape,
                                color = ChampagneGold,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clickable(onClick = onTogglePlayPause)
                                    .testTag("full_music_play_pause")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (state.isBuffering) {
                                        CircularProgressIndicator(color = ObsidianBlack, modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                                    } else {
                                        Icon(
                                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play or pause",
                                            tint = ObsidianBlack,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = onNext) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Next track", tint = SoftWhite, modifier = Modifier.size(34.dp))
                            }
                            IconButton(onClick = onToggleRepeat) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Repeat",
                                    tint = if (state.repeatEnabled) EmeraldGlow else MutedText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = "Up Next",
                        style = MaterialTheme.typography.titleLarge,
                        color = SoftWhite,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                items(state.queue, key = { it.id }) { qTrack ->
                    val current = qTrack.id == track.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayTrack(qTrack) }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PosterArtwork(
                            posterKey = qTrack.posterKey,
                            contentDescription = qTrack.title,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = qTrack.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (current) GoldLight else SoftWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = qTrack.artistOrDirector,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText,
                                maxLines = 1
                            )
                        }
                        if (current) {
                            Text("PLAYING", style = MaterialTheme.typography.labelSmall, color = EmeraldGlow)
                        }
                    }
                }
            }
        }
    }
}
