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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AccessTier
import com.example.data.CatalogItem
import com.example.data.Episode
import com.example.data.PlaybackHistory
import com.example.data.UserEntitlement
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
fun MovieDetailScreen(
    item: CatalogItem,
    inWatchlist: Boolean,
    history: PlaybackHistory?,
    entitlement: UserEntitlement,
    onBack: () -> Unit,
    onWatch: () -> Unit,
    onUpgrade: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: () -> Unit
) {
    BackHandler(onBack = onBack)

    val lockedByPremium = item.tier == AccessTier.PREMIUM && !entitlement.hasPremiumAccess
    val resumeLabel = if (history != null && history.progressSeconds > 5L) {
        "Resume (${formatDurationSeconds(history.progressSeconds)})"
    } else "Watch Now"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            DetailBackdropHeader(
                item = item,
                onBack = onBack
            )
        }
        item {
            DetailInfoBlock(
                item = item,
                lockedByPremium = lockedByPremium,
                hasDownloadPass = entitlement.downloadPassActive,
                primaryLabel = if (lockedByPremium) "Unlock with Premium (₹59)" else resumeLabel,
                inWatchlist = inWatchlist,
                onPrimaryAction = if (lockedByPremium) onUpgrade else onWatch,
                onToggleWatchlist = onToggleWatchlist,
                onDownload = onDownload
            )
        }
    }
}

@Composable
fun SeriesDetailScreen(
    item: CatalogItem,
    episodes: List<Episode>,
    inWatchlist: Boolean,
    history: PlaybackHistory?,
    entitlement: UserEntitlement,
    onBack: () -> Unit,
    onPlayEpisode: (Episode?) -> Unit,
    onUpgrade: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: () -> Unit
) {
    BackHandler(onBack = onBack)

    val lockedByPremium = item.tier == AccessTier.PREMIUM && !entitlement.hasPremiumAccess

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            DetailBackdropHeader(
                item = item,
                onBack = onBack
            )
        }
        item {
            DetailInfoBlock(
                item = item,
                lockedByPremium = lockedByPremium,
                hasDownloadPass = entitlement.downloadPassActive,
                primaryLabel = if (lockedByPremium) "Unlock with Premium (₹59)" else {
                    if (history?.episodeNumber != null) "Resume Episode ${history.episodeNumber}" else "Play Episode 1"
                },
                inWatchlist = inWatchlist,
                onPrimaryAction = if (lockedByPremium) onUpgrade else { { onPlayEpisode(episodes.firstOrNull()) } },
                onToggleWatchlist = onToggleWatchlist,
                onDownload = onDownload
            )
        }
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Episodes (${episodes.size})",
                style = MaterialTheme.typography.titleLarge,
                color = SoftWhite,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(episodes, key = { it.id }) { ep ->
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable {
                        if (lockedByPremium) onUpgrade() else onPlayEpisode(ep)
                    }
                    .testTag("episode_card_${ep.episodeNumber}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = DeepEmerald.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "E${ep.episodeNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ep.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (ep.synopsis.isNotBlank()) {
                            Text(
                                text = ep.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText,
                                maxLines = 2
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Season ${ep.seasonNumber} • ${ep.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGlow
                        )
                    }
                    IconButton(onClick = { if (lockedByPremium) onUpgrade() else onPlayEpisode(ep) }) {
                        Icon(
                            imageVector = if (lockedByPremium) Icons.Default.Lock else Icons.Default.PlayArrow,
                            contentDescription = "Play episode",
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailBackdropHeader(
    item: CatalogItem,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
    ) {
        PosterArtwork(
            posterKey = item.backdropKey.ifBlank { item.posterKey },
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBlack.copy(alpha = 0.6f),
                            ObsidianBlack.copy(alpha = 0.2f),
                            ObsidianBlack
                        )
                    )
                )
        )
        SubScreenTopBar(
            title = "",
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}

@Composable
private fun DetailInfoBlock(
    item: CatalogItem,
    lockedByPremium: Boolean,
    hasDownloadPass: Boolean,
    primaryLabel: String,
    inWatchlist: Boolean,
    onPrimaryAction: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (item.tier == AccessTier.PREMIUM) ChampagneGold.copy(alpha = 0.16f) else DeepEmerald.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, if (item.tier == AccessTier.PREMIUM) ChampagneGold else EmeraldGlow),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = if (item.tier == AccessTier.PREMIUM) "PREMIUM" else "FREE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.tier == AccessTier.PREMIUM) GoldLight else EmeraldGlow,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "${item.releaseYear} • ${item.durationMinutes} min",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )
            if (item.subtitleLabel.isNotBlank()) {
                Icon(
                    imageVector = Icons.Default.Subtitles,
                    contentDescription = null,
                    tint = MutedText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = item.subtitleLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.headlineLarge,
            color = SoftWhite
        )
        if (item.artistOrDirector.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.artistOrDirector,
                style = MaterialTheme.typography.bodyMedium,
                color = ChampagneGold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (item.synopsis.isNotBlank()) {
            Text(
                text = item.synopsis,
                style = MaterialTheme.typography.bodyLarge,
                color = SoftWhite.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        Button(
            onClick = onPrimaryAction,
            colors = ButtonDefaults.buttonColors(
                containerColor = ChampagneGold,
                contentColor = ObsidianBlack
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("detail_primary_action_button")
        ) {
            Icon(
                imageVector = if (lockedByPremium) Icons.Default.WorkspacePremium else Icons.Default.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(primaryLabel, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onToggleWatchlist,
                border = BorderStroke(1.dp, if (inWatchlist) EmeraldGlow else DarkBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (inWatchlist) EmeraldGlow else SoftWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_watchlist_button")
            ) {
                Icon(
                    imageVector = if (inWatchlist) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (inWatchlist) "In Watchlist" else "Watchlist")
            }

            OutlinedButton(
                onClick = onDownload,
                border = BorderStroke(1.dp, if (hasDownloadPass) ChampagneGold else DarkBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (hasDownloadPass) GoldLight else MutedText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_download_button")
            ) {
                Icon(
                    imageVector = if (hasDownloadPass) Icons.Default.Download else Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (hasDownloadPass) "Download" else "Pass ₹5")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (hasDownloadPass) {
                "Download Pass active — eligible offline downloads enabled."
            } else {
                "Offline downloads require the separate ₹5 Download Pass (30 days)."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MutedText
        )
    }
}
