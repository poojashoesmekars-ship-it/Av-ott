package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdBanner
import com.example.data.CatalogItem
import com.example.data.ContentType
import com.example.data.PlaybackHistory
import com.example.data.SubscriptionRules
import com.example.data.UserEntitlement
import com.example.ui.AvOttPosterCard
import com.example.ui.AvOttTopBar
import com.example.ui.FreeTierAdBanner
import com.example.ui.PosterArtwork
import com.example.ui.PrimaryTab
import com.example.ui.SectionHeading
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
fun HomeScreen(
    catalog: List<CatalogItem>,
    history: List<PlaybackHistory>,
    watchlistIds: Set<String>,
    entitlement: UserEntitlement,
    activeAds: List<AdBanner>,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onItemClick: (CatalogItem) -> Unit,
    onWatchHero: (CatalogItem) -> Unit,
    onToggleWatchlist: (CatalogItem) -> Unit,
    onOpenSubscriptions: () -> Unit,
    onSeeAllTab: (PrimaryTab) -> Unit
) {
    val featured = catalog.firstOrNull { it.featured } ?: catalog.firstOrNull()
    val movies = catalog.filter { it.contentType == ContentType.MOVIE }
    val series = catalog.filter { it.contentType == ContentType.SERIES }
    val music = catalog.filter { it.contentType == ContentType.MUSIC }
    val trending = catalog.filter { it.section.equals("Trending", ignoreCase = true) || it.featured }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            AvOttTopBar(
                unreadNotifications = unreadNotifications,
                onSearchClick = onSearchClick,
                onNotificationsClick = onNotificationsClick
            )
        }

        // Featured Hero Banner
        if (featured != null) {
            item {
                HeroBanner(
                    item = featured,
                    inWatchlist = featured.id in watchlistIds,
                    onWatchClick = { onWatchHero(featured) },
                    onWatchlistClick = { onToggleWatchlist(featured) },
                    onDetailClick = { onItemClick(featured) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Free Tier Membership Callout + Ad Banner (hidden for Premium members)
        if (entitlement.shouldShowAds) {
            activeAds.firstOrNull()?.let { ad ->
                item {
                    FreeTierAdBanner(
                        ad = ad,
                        onUpgradeClick = onOpenSubscriptions,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } else {
            item {
                Surface(
                    color = DeepEmerald.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AV OTT Premium Active • Ad-Free Experience",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLight
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Continue Watching (poster + title only)
        if (history.isNotEmpty()) {
            item {
                SectionHeading(title = "Continue Watching")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(history.take(8), key = { it.catalogItemId }) { record ->
                        AvOttPosterCard(
                            title = record.title,
                            posterKey = record.posterKey,
                            isSquare = record.contentType == ContentType.MUSIC.wire,
                            onClick = {
                                val found = catalog.firstOrNull { it.id == record.catalogItemId }
                                if (found != null) onItemClick(found)
                            },
                            modifier = Modifier.width(126.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Trending Now
        if (trending.isNotEmpty()) {
            item {
                SectionHeading(title = "Trending Now")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trending, key = { it.id }) { item ->
                        AvOttPosterCard(
                            title = item.title,
                            posterKey = item.posterKey,
                            isSquare = item.contentType == ContentType.MUSIC,
                            onClick = { onItemClick(item) },
                            modifier = Modifier.width(132.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Movies Row
        item {
            SectionHeading(
                title = "Movies",
                actionLabel = "See all",
                onActionClick = { onSeeAllTab(PrimaryTab.MOVIES) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(movies, key = { it.id }) { item ->
                    AvOttPosterCard(
                        title = item.title,
                        posterKey = item.posterKey,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.width(132.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Web Series Row
        item {
            SectionHeading(
                title = "Web Series",
                actionLabel = "See all",
                onActionClick = { onSeeAllTab(PrimaryTab.SERIES) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(series, key = { it.id }) { item ->
                    AvOttPosterCard(
                        title = item.title,
                        posterKey = item.posterKey,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.width(132.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Music Row
        item {
            SectionHeading(
                title = "Music Lounge",
                actionLabel = "See all",
                onActionClick = { onSeeAllTab(PrimaryTab.MUSIC) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(music, key = { it.id }) { item ->
                    AvOttPosterCard(
                        title = item.title,
                        posterKey = item.posterKey,
                        isSquare = true,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.width(132.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HeroBanner(
    item: CatalogItem,
    inWatchlist: Boolean,
    onWatchClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onDetailClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .aspectRatio(16f / 11f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onDetailClick)
            .testTag("home_hero_banner")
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
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.08f),
                            ObsidianBlack.copy(alpha = 0.35f),
                            ObsidianBlack.copy(alpha = 0.94f)
                        )
                    )
                )
        )
        Surface(
            color = ObsidianBlack.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
        ) {
            Text(
                text = "AV OTT ORIGINAL",
                style = MaterialTheme.typography.labelSmall,
                color = GoldLight,
                letterSpacing = 1.6.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineLarge,
                color = SoftWhite,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = SubscriptionRules.TAGLINE,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldGlow,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onWatchClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_watch_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Watch Now", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onWatchlistClick,
                    border = BorderStroke(1.dp, if (inWatchlist) EmeraldGlow else DarkBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ObsidianBlack.copy(alpha = 0.6f),
                        contentColor = if (inWatchlist) EmeraldGlow else SoftWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_watchlist_button")
                ) {
                    Icon(
                        imageVector = if (inWatchlist) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (inWatchlist) "Saved" else "Watchlist")
                }
            }
        }
    }
}
