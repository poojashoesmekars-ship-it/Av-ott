package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AccessTier
import com.example.data.AdBanner
import com.example.data.CatalogItem
import com.example.data.ContentType
import com.example.data.PlanTier
import com.example.data.SupportTicket
import com.example.data.UserProfile
import com.example.ui.SubScreenTopBar
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftWhite

private enum class AdminTab(val label: String) {
    OVERVIEW("Overview"),
    CATALOG("Catalog"),
    USERS("Users"),
    ADS("Ads"),
    TICKETS("Tickets")
}

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    isBusy: Boolean,
    catalog: List<CatalogItem>,
    users: List<UserProfile>,
    ads: List<AdBanner>,
    tickets: List<SupportTicket>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveCatalogItem: (
        id: String?, title: String, type: ContentType, accessTier: AccessTier,
        posterKey: String, streamUrl: String, artistOrDirector: String, synopsis: String,
        durationMinutes: Int, releaseYear: Int, section: String,
        downloadEligible: Boolean, featured: Boolean, active: Boolean
    ) -> Unit,
    onDeleteCatalogItem: (String) -> Unit,
    onGrantEntitlement: (targetUserId: String, PlanTier, downloadPassActive: Boolean, autoPay: Boolean) -> Unit,
    onSendNotification: (targetUserId: String, title: String, body: String) -> Unit,
    onSaveAd: (title: String, sponsor: String, placement: String, active: Boolean) -> Unit,
    onToggleAd: (AdBanner) -> Unit,
    onResolveTicket: (SupportTicket) -> Unit
) {
    BackHandler(onBack = onBack)

    if (!isAdmin) {
        Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
            SubScreenTopBar(title = "Admin Dashboard", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Admin Role Required", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    Text("Verified in Firestore Security Rules.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
            }
        }
        return
    }

    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }

    // Catalog creation state
    var newTitle by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(ContentType.MOVIE) }
    var newTier by remember { mutableStateOf(AccessTier.FREE) }
    var newStreamUrl by remember { mutableStateOf("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8") }
    var newPosterKey by remember { mutableStateOf("img_poster_midnight_emerald") }
    var newCreator by remember { mutableStateOf("") }
    var newSynopsis by remember { mutableStateOf("") }
    var newDuration by remember { mutableStateOf("110") }
    var newYear by remember { mutableStateOf("2026") }

    // Ad creation state
    var adTitle by remember { mutableStateOf("") }
    var adSponsor by remember { mutableStateOf("AV OTT") }

    // Notification dispatch state
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        SubScreenTopBar(title = "Admin Dashboard", onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AdminTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepEmerald,
                        selectedLabelColor = GoldLight,
                        containerColor = DarkSurface,
                        labelColor = MutedText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = activeTab == tab,
                        borderColor = DarkBorder,
                        selectedBorderColor = EmeraldGlow
                    )
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (activeTab) {
                AdminTab.OVERVIEW -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile("Catalog", "${catalog.size}", Modifier.weight(1f))
                            MetricTile("Users", "${users.size}", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile("Active Ads", "${ads.count { it.active }}", Modifier.weight(1f))
                            MetricTile("Open Tickets", "${tickets.count { it.status == "OPEN" }}", Modifier.weight(1f))
                        }
                    }
                    item {
                        Surface(
                            color = DeepEmerald.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, EmeraldGlow),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Publish Initial Shared Catalog", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Seeds config/platform, movies, web series, episodes, music tracks & free-tier ads into Firestore for both Android and Website.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftWhite.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onSeedCatalog,
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_seed_catalog_button")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Publish Seed Catalog to Firestore", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                AdminTab.CATALOG -> {
                    item {
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Add Catalog Title", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(newTitle, { newTitle = it }, label = { Text("Title") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ContentType.entries.forEach { t ->
                                        FilterChip(selected = newType == t, onClick = { newType = t }, label = { Text(t.wire) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AccessTier.entries.forEach { tier ->
                                        FilterChip(selected = newTier == tier, onClick = { newTier = tier }, label = { Text(tier.wire) })
                                    }
                                }
                                OutlinedTextField(newPosterKey, { newPosterKey = it }, label = { Text("Poster Key or HTTPS URL") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(newStreamUrl, { newStreamUrl = it }, label = { Text("Authorized HLS / MP3 URL") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(newCreator, { newCreator = it }, label = { Text("Director / Artist") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(newSynopsis, { newSynopsis = it }, label = { Text("Synopsis") }, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(newDuration, { newDuration = it }, label = { Text("Minutes") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.weight(1f))
                                    OutlinedTextField(newYear, { newYear = it }, label = { Text("Year") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.weight(1f))
                                }
                                Button(
                                    onClick = {
                                        onSaveCatalogItem(
                                            null, newTitle, newType, newTier, newPosterKey, newStreamUrl,
                                            newCreator, newSynopsis,
                                            newDuration.toIntOrNull() ?: 90,
                                            newYear.toIntOrNull() ?: 2026,
                                            "Originals", true, false, true
                                        )
                                        newTitle = ""
                                        newCreator = ""
                                        newSynopsis = ""
                                    },
                                    enabled = !isBusy && newTitle.isNotBlank() && newStreamUrl.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Publish Title", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(catalog, key = { it.id }) { item ->
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                    Text("${item.type} • ${item.accessTier} • ${if (item.active) "Active" else "Hidden"}", style = MaterialTheme.typography.bodySmall, color = EmeraldGlow)
                                }
                                IconButton(onClick = { onDeleteCatalogItem(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete title", tint = MutedText)
                                }
                            }
                        }
                    }
                }

                AdminTab.USERS -> {
                    item {
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Broadcast Message Fields", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                OutlinedTextField(notifTitle, { notifTitle = it }, label = { Text("Notification Title") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(notifBody, { notifBody = it }, label = { Text("Notification Body") }, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    items(users, key = { it.userId }) { user ->
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(user.displayName, style = MaterialTheme.typography.titleSmall, color = SoftWhite, fontWeight = FontWeight.Bold)
                                Text("${user.email} • UID: ${user.userId.take(10)}…", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onGrantEntitlement(user.userId, PlanTier.PREMIUM_ACTIVE, false, false) },
                                        border = BorderStroke(1.dp, ChampagneGold),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Grant Premium", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                                    }
                                    OutlinedButton(
                                        onClick = { onGrantEntitlement(user.userId, PlanTier.FREE, true, false) },
                                        border = BorderStroke(1.dp, EmeraldGlow),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Grant ₹5 Pass", style = MaterialTheme.typography.labelSmall, color = EmeraldGlow)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onGrantEntitlement(user.userId, PlanTier.FREE, false, false) },
                                        border = BorderStroke(1.dp, DarkBorder),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Reset Free", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            if (notifTitle.isNotBlank() && notifBody.isNotBlank()) {
                                                onSendNotification(user.userId, notifTitle, notifBody)
                                            }
                                        },
                                        border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldGlow)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Notify", style = MaterialTheme.typography.labelSmall, color = SoftWhite)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.ADS -> {
                    item {
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Create Free-Tier Ad Placement", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                OutlinedTextField(adTitle, { adTitle = it }, label = { Text("Headline") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(adSponsor, { adSponsor = it }, label = { Text("Sponsor") }, singleLine = true, colors = avOttFieldColors(), modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onSaveAd(adTitle, adSponsor, "HOME_INLINE", true)
                                        adTitle = ""
                                    },
                                    enabled = !isBusy && adTitle.isNotBlank() && adSponsor.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Publish Ad", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(ads, key = { it.id }) { ad ->
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ad.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                    Text("${ad.sponsor} • ${ad.placement}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                Switch(
                                    checked = ad.active,
                                    onCheckedChange = { onToggleAd(ad) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = EmeraldGlow)
                                )
                            }
                        }
                    }
                }

                AdminTab.TICKETS -> {
                    if (tickets.isEmpty()) {
                        item { Text("No support tickets yet.", color = MutedText) }
                    }
                    items(tickets, key = { it.id }) { ticket ->
                        Surface(
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = SoftWhite, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        ticket.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ticket.status == "RESOLVED") EmeraldGlow else AmberWarning
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onResolveTicket(ticket) },
                                    border = BorderStroke(1.dp, EmeraldGlow),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (ticket.status == "RESOLVED") "Reopen Ticket" else "Mark Resolved", color = EmeraldGlow)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
        }
    }
}
