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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ContentType
import com.example.data.PlanTier
import com.example.data.SubscriptionRules
import com.example.data.SupportTicket
import com.example.data.UserEntitlement
import com.example.data.UserNotification
import com.example.data.UserProfile
import com.example.data.VideoQuality
import com.example.data.WatchlistItem
import com.example.ui.AppDestination
import com.example.ui.AvOttPosterCard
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

@Composable
fun AccountScreen(
    userEmail: String,
    userDisplayName: String,
    profile: UserProfile?,
    entitlement: UserEntitlement,
    isAdmin: Boolean,
    unreadNotifications: Int,
    onNavigate: (AppDestination) -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("My Account", style = MaterialTheme.typography.headlineLarge, color = SoftWhite)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DeepEmerald,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = GoldLight, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = SoftWhite
                        )
                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MutedText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (entitlement.tier) {
                                PlanTier.PREMIUM_ACTIVE -> "Premium Active • Ad-Free"
                                PlanTier.PREMIUM_TRIAL -> "Premium Trial • 7 Days Free"
                                PlanTier.CANCELLED -> "Cancelled • Free Tier"
                                PlanTier.FREE -> "Free Membership"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (entitlement.hasPremiumAccess) EmeraldGlow else ChampagneGold
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                AccountMenuRow(
                    icon = Icons.Default.AdminPanelSettings,
                    title = "Admin Dashboard",
                    subtitle = "Catalog, users, entitlements, ads & tickets",
                    highlight = true,
                    onClick = { onNavigate(AppDestination.AdminDashboard) },
                    testTag = "account_admin_dashboard"
                )
            }
        }

        item {
            Text("Library & Membership", style = MaterialTheme.typography.labelMedium, color = MutedText)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    AccountMenuRow(Icons.Default.Person, "User Profile & Preferences", "Name, phone OTP status, language & quality", onClick = { onNavigate(AppDestination.Profile) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.Bookmark, "Watchlist", "Synced across Android & Website", onClick = { onNavigate(AppDestination.Watchlist) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.WorkspacePremium, "Subscription Plans", "₹59 Premium • 60-day offer (7 days free)", onClick = { onNavigate(AppDestination.Subscriptions) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.Download, "Download Pass & Manager", if (entitlement.downloadPassActive) "Pass active" else "₹5 one-time / 30 days", onClick = { onNavigate(AppDestination.DownloadPass) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.ReceiptLong, "Payment History", "Order ledger & pending gateway status", onClick = { onNavigate(AppDestination.PaymentHistory) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(
                        Icons.Default.Notifications,
                        "Notifications",
                        if (unreadNotifications > 0) "$unreadNotifications unread" else "All caught up",
                        onClick = { onNavigate(AppDestination.Notifications) }
                    )
                }
            }
        }

        item {
            Text("Support & Platform", style = MaterialTheme.typography.labelMedium, color = MutedText)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    AccountMenuRow(Icons.Default.Checklist, "Cross-Platform Parity Report", "Live Android / Backend / Web checklist", onClick = { onNavigate(AppDestination.ParityReport) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.AutoMirrored.Filled.Help, "Help & Support", "Submit and track support tickets", onClick = { onNavigate(AppDestination.Support) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.Info, "About AV OTT", SubscriptionRules.TAGLINE, onClick = { onNavigate(AppDestination.About) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.Policy, "Privacy Policy", "Data handling & account isolation", onClick = { onNavigate(AppDestination.PrivacyPolicy) })
                    HorizontalDivider(color = DarkBorder)
                    AccountMenuRow(Icons.Default.Description, "Terms & Conditions", "Subscription, trial & AutoPay terms", onClick = { onNavigate(AppDestination.Terms) })
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlight: Boolean = false,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Surface(
        color = if (highlight) DeepEmerald.copy(alpha = 0.45f) else DarkSurface,
        border = if (highlight) BorderStroke(1.dp, EmeraldGlow) else null,
        shape = if (highlight) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlight) GoldLight else ChampagneGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = SoftWhite, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MutedText)
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSave: (String, String, String, VideoQuality, Boolean, List<String>) -> Unit
) {
    BackHandler(onBack = onBack)

    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName?.ifBlank { fallbackName } ?: fallbackName) }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
    var language by remember(profile?.preferredLanguage) { mutableStateOf(profile?.preferredLanguage?.ifBlank { "English" } ?: "English") }
    var quality by remember(profile?.preferredQuality) { mutableStateOf(VideoQuality.fromWire(profile?.preferredQuality)) }
    var subtitles by remember(profile?.subtitlesEnabled) { mutableStateOf(profile?.subtitlesEnabled ?: true) }
    var selectedGenres by remember(profile?.musicGenres) { mutableStateOf(profile?.musicGenres ?: listOf("Cinematic", "Jazz")) }

    val genres = listOf("Cinematic", "Jazz", "Classical", "Ambient", "Indie", "Pop")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenTopBar(title = "User Profile", onBack = onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = avOttFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fallbackEmail,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Account Email (Google Sign-In)") },
                    colors = avOttFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Number") },
                    singleLine = true,
                    colors = avOttFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = AmberWarning.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (profile?.phoneVerified == true) {
                            "OTP Status: Verified"
                        } else {
                            "OTP Status: Pending setup — Enable Firebase Phone Auth (SMS) in the Firebase Console to activate live OTP verification."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Preferred Audio / UI Language") },
                    singleLine = true,
                    colors = avOttFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Default Streaming Quality", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoQuality.entries.forEach { q ->
                        FilterChip(
                            selected = quality == q,
                            onClick = { quality = q },
                            label = { Text(q.wire) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepEmerald,
                                selectedLabelColor = GoldLight,
                                containerColor = DarkSurface,
                                labelColor = MutedText
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Subtitles by Default", style = MaterialTheme.typography.bodyLarge, color = SoftWhite)
                    Switch(
                        checked = subtitles,
                        onCheckedChange = { subtitles = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = EmeraldGlow)
                    )
                }

                Text("Music Preferences", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    genres.take(3).forEach { g ->
                        val sel = g in selectedGenres
                        FilterChip(
                            selected = sel,
                            onClick = {
                                selectedGenres = if (sel) selectedGenres - g else selectedGenres + g
                            },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepEmerald,
                                selectedLabelColor = GoldLight,
                                containerColor = DarkSurface,
                                labelColor = MutedText
                            )
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    genres.drop(3).forEach { g ->
                        val sel = g in selectedGenres
                        FilterChip(
                            selected = sel,
                            onClick = {
                                selectedGenres = if (sel) selectedGenres - g else selectedGenres + g
                            },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepEmerald,
                                selectedLabelColor = GoldLight,
                                containerColor = DarkSurface,
                                labelColor = MutedText
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onSave(name, phone, language, quality, subtitles, selectedGenres) },
                    enabled = !isBusy && name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_profile_button")
                ) {
                    Text("Save & Sync Profile", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WatchlistScreen(
    items: List<WatchlistItem>,
    onBack: () -> Unit,
    onOpenItem: (WatchlistItem) -> Unit
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        SubScreenTopBar(title = "My Watchlist", onBack = onBack)
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Your synchronized Watchlist is empty.", color = MutedText)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.catalogItemId }) { item ->
                    AvOttPosterCard(
                        title = item.title,
                        posterKey = item.posterKey,
                        isSquare = item.contentType == ContentType.MUSIC.wire,
                        onClick = { onOpenItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<UserNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        SubScreenTopBar(title = "Notifications", onBack = onBack)
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notifications right now.", color = MutedText)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Surface(
                        color = if (notif.readFlag) DarkSurface else DeepEmerald.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, if (notif.readFlag) DarkBorder else EmeraldGlow),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!notif.readFlag) onMarkRead(notif.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.category, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MutedText)
                            }
                            IconButton(onClick = { onDelete(notif.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete notification", tint = MutedText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportScreen(
    tickets: List<SupportTicket>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitTicket: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenTopBar(title = "Help & Support", onBack = onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Submit a Request", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    colors = avOttFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("How can we help?") },
                    minLines = 3,
                    colors = avOttFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSubmitTicket(subject, message)
                        subject = ""
                        message = ""
                    },
                    enabled = !isBusy && subject.trim().length >= 2 && message.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Send Support Ticket", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (tickets.isNotEmpty()) {
            item {
                Text(
                    "Your Tickets",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftWhite,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(tickets, key = { it.id }) { ticket ->
                Surface(
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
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
                    }
                }
            }
        }
    }
}

@Composable
fun StaticInfoScreen(
    title: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenTopBar(title = title, onBack = onBack) }
        items(sections) { (heading, body) ->
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(heading, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = SoftWhite.copy(alpha = 0.88f))
                }
            }
        }
    }
}

@Composable
fun ParityReportScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val rows = listOf(
        Triple("Shared Firebase Backend (Firestore + Security Rules)", "READY", "Provisioned database + rules deployed & isolated per user."),
        Triple("Android Design System (Obsidian / Emerald / Gold)", "READY", "Cinzel + Plus Jakarta Sans, poster-only cards, adaptive layout."),
        Triple("Google Sign-In via Credential Manager", "READY", "Real Firebase Auth session across app launches."),
        Triple("HLS Video Player + Subtitles + Quality + Resume", "READY", "Media3 ExoPlayer with adaptive tracks & Firestore history sync."),
        Triple("Music Lounge + Background ExoPlayer + Mini Bar", "READY", "Real streaming audio queue with persistent mini-player."),
        Triple("Subscription Rules (₹59 / 60-day / 7-day free / Day 8)", "READY", "Single source of truth in config/platform + rules + UI."),
        Triple("Separate ₹5 Download Pass (30 days)", "READY", "Enforced server-side inside Firestore download rules."),
        Triple("Admin Dashboard (Catalog, Users, Ads, Tickets)", "READY", "Role-gated via Firestore admins/ & verified admin email."),
        Triple("Live Payment Gateway Capture (Razorpay / UPI)", "PENDING", "Requires external Cloud Function webhook; creates PENDING_GATEWAY orders."),
        Triple("SMS Phone OTP Verification", "PENDING", "Requires enabling Phone Auth provider in Firebase Console."),
        Triple("Next.js Responsive Website Client", "PENDING", "Separate web repo needed; connects to same Firebase project & schema."),
        Triple("Signed Release APK/AAB Keystore", "PENDING", "Requires production upload keystore in AI Studio export settings.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SubScreenTopBar(title = "Parity Checklist", onBack = onBack) }
        items(rows) { (feature, status, detail) ->
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, if (status == "READY") EmeraldGlow.copy(alpha = 0.5f) else AmberWarning.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (status == "READY") EmeraldGlow else AmberWarning,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(feature, style = MaterialTheme.typography.titleSmall, color = SoftWhite, fontWeight = FontWeight.SemiBold)
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Text(
                        status,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (status == "READY") EmeraldGlow else AmberWarning
                    )
                }
            }
        }
    }
}

@Composable
fun avOttFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = DarkBorder,
    focusedLabelColor = GoldLight,
    unfocusedLabelColor = MutedText,
    focusedContainerColor = DarkSurface,
    unfocusedContainerColor = DarkSurface,
    focusedTextColor = SoftWhite,
    unfocusedTextColor = SoftWhite,
    disabledTextColor = MutedText,
    disabledBorderColor = DarkBorder,
    disabledContainerColor = DarkSurface.copy(alpha = 0.5f)
)
