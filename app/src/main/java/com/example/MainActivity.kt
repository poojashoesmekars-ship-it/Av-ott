package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AvOttRepository
import com.example.data.ContentType
import com.example.data.SubscriptionRules
import com.example.data.VideoQuality
import com.example.ui.AppDestination
import com.example.ui.AuthScreen
import com.example.ui.MainViewModel
import com.example.ui.MiniMusicPlayerBar
import com.example.ui.PrimaryTab
import com.example.ui.attemptAutoSignIn
import com.example.ui.performSignOut
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DownloadManagerScreen
import com.example.ui.screens.DownloadPassScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.MusicPlayerScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ParityReportScreen
import com.example.ui.screens.PaymentHistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SeriesDetailScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.StaticInfoScreen
import com.example.ui.screens.SubscriptionPlansScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.AVOTTTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianBlack
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AVOTTTheme {
                AvOttRoot()
            }
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
private fun AvOttRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val viewModel: MainViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        MainViewModel(
                            repository = AvOttRepository(db, auth),
                            currentUser = user,
                            appContext = app.applicationContext
                        )
                    }
                }
            )
            AvOttAuthenticatedApp(
                viewModel = viewModel,
                currentUser = user,
                onSignOut = {
                    performSignOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun AvOttAuthenticatedApp(
    viewModel: MainViewModel,
    currentUser: FirebaseUser,
    onSignOut: () -> Unit
) {
    val backStack by viewModel.backStack.collectAsStateWithLifecycle()
    val destination = backStack.lastOrNull() ?: AppDestination.Tab(PrimaryTab.HOME)

    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val config by viewModel.platformConfig.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val entitlement by viewModel.entitlement.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val myTickets by viewModel.myTickets.collectAsStateWithLifecycle()
    val activeAds by viewModel.activeAds.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val watchlistIds = remember(watchlist) { watchlist.map { it.catalogItemId }.toSet() }
    val unreadCount = remember(notifications) { notifications.count { !it.readFlag } }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val isFullScreenMedia = destination is AppDestination.VideoPlayer || destination is AppDestination.MusicPlayer
    val showMiniPlayer = musicState.currentTrack != null && !isFullScreenMedia
    val activeTab = (destination as? AppDestination.Tab)?.tab

    fun openCatalogItem(item: com.example.data.CatalogItem) {
        when (item.contentType) {
            ContentType.MOVIE -> viewModel.navigate(AppDestination.MovieDetail(item.id))
            ContentType.SERIES -> viewModel.navigate(AppDestination.SeriesDetail(item.id))
            ContentType.MUSIC -> {
                viewModel.playTrack(item)
                viewModel.navigate(AppDestination.MusicPlayer)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useRail = maxWidth >= 700.dp && !isFullScreenMedia

        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = if (isFullScreenMedia) WindowInsets(0) else WindowInsets.statusBars,
            bottomBar = {
                if (!isFullScreenMedia) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        if (showMiniPlayer) {
                            val track = musicState.currentTrack!!
                            val fraction = if (musicState.durationMs > 0) {
                                musicState.positionMs.toFloat() / musicState.durationMs.toFloat()
                            } else 0f
                            MiniMusicPlayerBar(
                                track = track,
                                isPlaying = musicState.isPlaying,
                                progressFraction = fraction,
                                onTogglePlay = viewModel::toggleMusicPlayPause,
                                onNext = viewModel::skipNextTrack,
                                onOpenFullPlayer = { viewModel.navigate(AppDestination.MusicPlayer) }
                            )
                        }
                        if (!useRail && activeTab != null) {
                            NavigationBar(
                                containerColor = DarkSurface,
                                tonalElevation = 0.dp
                            ) {
                                PrimaryTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.switchTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ChampagneGold,
                                            selectedTextColor = GoldLight,
                                            indicatorColor = DeepEmerald,
                                            unselectedIconColor = MutedText,
                                            unselectedTextColor = MutedText
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && activeTab != null) {
                    NavigationRail(
                        containerColor = DarkSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        PrimaryTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.switchTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = GoldLight,
                                    indicatorColor = DeepEmerald,
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (destination) {
                        is AppDestination.Tab -> when (destination.tab) {
                            PrimaryTab.HOME -> HomeScreen(
                                catalog = catalog,
                                history = history,
                                watchlistIds = watchlistIds,
                                entitlement = entitlement,
                                activeAds = activeAds,
                                unreadNotifications = unreadCount,
                                onSearchClick = { viewModel.navigate(AppDestination.Search) },
                                onNotificationsClick = { viewModel.navigate(AppDestination.Notifications) },
                                onItemClick = ::openCatalogItem,
                                onWatchHero = { hero ->
                                    viewModel.pauseMusicForVideo()
                                    viewModel.navigate(AppDestination.VideoPlayer(hero.id))
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist,
                                onOpenSubscriptions = { viewModel.navigate(AppDestination.Subscriptions) },
                                onSeeAllTab = viewModel::switchTab
                            )
                            PrimaryTab.MOVIES -> MoviesScreen(
                                movies = catalog.filter { it.contentType == ContentType.MOVIE },
                                unreadNotifications = unreadCount,
                                onSearchClick = { viewModel.navigate(AppDestination.Search) },
                                onNotificationsClick = { viewModel.navigate(AppDestination.Notifications) },
                                onItemClick = ::openCatalogItem
                            )
                            PrimaryTab.SERIES -> SeriesScreen(
                                series = catalog.filter { it.contentType == ContentType.SERIES },
                                unreadNotifications = unreadCount,
                                onSearchClick = { viewModel.navigate(AppDestination.Search) },
                                onNotificationsClick = { viewModel.navigate(AppDestination.Notifications) },
                                onItemClick = ::openCatalogItem
                            )
                            PrimaryTab.MUSIC -> MusicScreen(
                                tracks = catalog.filter { it.contentType == ContentType.MUSIC },
                                currentTrackId = musicState.currentTrack?.id,
                                isPlaying = musicState.isPlaying,
                                unreadNotifications = unreadCount,
                                onSearchClick = { viewModel.navigate(AppDestination.Search) },
                                onNotificationsClick = { viewModel.navigate(AppDestination.Notifications) },
                                onPlayTrack = { track ->
                                    viewModel.playTrack(track)
                                    viewModel.navigate(AppDestination.MusicPlayer)
                                }
                            )
                            PrimaryTab.ACCOUNT -> AccountScreen(
                                userEmail = currentUser.email.orEmpty(),
                                userDisplayName = currentUser.displayName ?: "AV Member",
                                profile = profile,
                                entitlement = entitlement,
                                isAdmin = isAdmin,
                                unreadNotifications = unreadCount,
                                onNavigate = viewModel::navigate,
                                onSignOut = onSignOut
                            )
                        }

                        AppDestination.Search -> SearchScreen(
                            catalog = catalog,
                            onBack = viewModel::popBack,
                            onItemClick = ::openCatalogItem
                        )

                        is AppDestination.MovieDetail -> {
                            val item = viewModel.findItem(destination.itemId)
                            if (item != null) {
                                MovieDetailScreen(
                                    item = item,
                                    inWatchlist = item.id in watchlistIds,
                                    history = history.firstOrNull { it.catalogItemId == item.id },
                                    entitlement = entitlement,
                                    onBack = viewModel::popBack,
                                    onWatch = {
                                        viewModel.pauseMusicForVideo()
                                        viewModel.navigate(AppDestination.VideoPlayer(item.id))
                                    },
                                    onUpgrade = { viewModel.navigate(AppDestination.Subscriptions) },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(item) },
                                    onDownload = { viewModel.requestDownload(item, VideoQuality.fromWire(profile?.preferredQuality)) }
                                )
                            }
                        }

                        is AppDestination.SeriesDetail -> {
                            val item = viewModel.findItem(destination.itemId)
                            if (item != null) {
                                val episodes by viewModel.observeEpisodes(item.id)
                                    .collectAsStateWithLifecycle(initialValue = emptyList())
                                SeriesDetailScreen(
                                    item = item,
                                    episodes = episodes,
                                    inWatchlist = item.id in watchlistIds,
                                    history = history.firstOrNull { it.catalogItemId == item.id },
                                    entitlement = entitlement,
                                    onBack = viewModel::popBack,
                                    onPlayEpisode = { ep ->
                                        viewModel.pauseMusicForVideo()
                                        viewModel.navigate(
                                            AppDestination.VideoPlayer(
                                                itemId = item.id,
                                                episodeTitle = ep?.title,
                                                episodeStreamUrl = ep?.streamUrl,
                                                episodeNumber = ep?.episodeNumber
                                            )
                                        )
                                    },
                                    onUpgrade = { viewModel.navigate(AppDestination.Subscriptions) },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(item) },
                                    onDownload = { viewModel.requestDownload(item, VideoQuality.fromWire(profile?.preferredQuality)) }
                                )
                            }
                        }

                        is AppDestination.VideoPlayer -> {
                            val item = viewModel.findItem(destination.itemId)
                            if (item != null) {
                                val hist = history.firstOrNull { it.catalogItemId == item.id }
                                VideoPlayerScreen(
                                    item = item,
                                    episodeTitle = destination.episodeTitle,
                                    episodeStreamUrl = destination.episodeStreamUrl,
                                    episodeNumber = destination.episodeNumber,
                                    initialResumeSeconds = hist?.progressSeconds ?: 0L,
                                    initialQuality = VideoQuality.fromWire(profile?.preferredQuality),
                                    initialSubtitlesEnabled = profile?.subtitlesEnabled ?: true,
                                    onSaveProgress = { progressSec, durationSec, epNum ->
                                        viewModel.saveVideoProgress(item, progressSec, durationSec, epNum)
                                    },
                                    onBack = viewModel::popBack
                                )
                            }
                        }

                        AppDestination.MusicPlayer -> MusicPlayerScreen(
                            state = musicState,
                            onBack = viewModel::popBack,
                            onTogglePlayPause = viewModel::toggleMusicPlayPause,
                            onNext = viewModel::skipNextTrack,
                            onPrev = viewModel::skipPrevTrack,
                            onSeek = viewModel::seekMusicTo,
                            onToggleShuffle = viewModel::toggleShuffle,
                            onToggleRepeat = viewModel::toggleRepeat,
                            onPlayTrack = viewModel::playTrack
                        )

                        AppDestination.Profile -> ProfileScreen(
                            profile = profile,
                            fallbackName = currentUser.displayName ?: "AV Member",
                            fallbackEmail = currentUser.email.orEmpty(),
                            isBusy = isBusy,
                            onBack = viewModel::popBack,
                            onSave = viewModel::updateProfile
                        )

                        AppDestination.Watchlist -> WatchlistScreen(
                            items = watchlist,
                            onBack = viewModel::popBack,
                            onOpenItem = { w ->
                                val item = viewModel.findItem(w.catalogItemId)
                                if (item != null) openCatalogItem(item)
                            }
                        )

                        AppDestination.Subscriptions -> SubscriptionPlansScreen(
                            config = config,
                            entitlement = entitlement,
                            isBusy = isBusy,
                            onBack = viewModel::popBack,
                            onToggleAutoPay = viewModel::updateAutoPayConsent,
                            onStartPremiumOrder = viewModel::requestPremiumOrder,
                            onCancelSubscription = viewModel::cancelSubscription,
                            onOpenDownloadPass = { viewModel.navigate(AppDestination.DownloadPass) },
                            onOpenPaymentHistory = { viewModel.navigate(AppDestination.PaymentHistory) }
                        )

                        AppDestination.PaymentHistory -> PaymentHistoryScreen(
                            payments = payments,
                            onBack = viewModel::popBack,
                            onCancelPending = viewModel::cancelPendingOrder
                        )

                        AppDestination.DownloadPass -> DownloadPassScreen(
                            config = config,
                            entitlement = entitlement,
                            isBusy = isBusy,
                            onBack = viewModel::popBack,
                            onPurchasePassOrder = viewModel::requestDownloadPassOrder,
                            onOpenDownloads = { viewModel.navigate(AppDestination.DownloadManager) }
                        )

                        AppDestination.DownloadManager -> DownloadManagerScreen(
                            downloads = downloads,
                            hasDownloadPass = entitlement.downloadPassActive,
                            onBack = viewModel::popBack,
                            onOpenPassScreen = { viewModel.navigate(AppDestination.DownloadPass) },
                            onRemoveDownload = viewModel::deleteDownload
                        )

                        AppDestination.Notifications -> NotificationsScreen(
                            notifications = notifications,
                            onBack = viewModel::popBack,
                            onMarkRead = viewModel::markNotificationRead,
                            onDelete = viewModel::deleteNotification
                        )

                        AppDestination.Support -> SupportScreen(
                            tickets = myTickets,
                            isBusy = isBusy,
                            onBack = viewModel::popBack,
                            onSubmitTicket = viewModel::submitTicket
                        )

                        AppDestination.About -> StaticInfoScreen(
                            title = "About AV OTT",
                            sections = listOf(
                                "AV OTT — Your World of Entertainment" to "One unified OTT and Music Streaming ecosystem crafted in Obsidian Black, Deep Emerald, and Champagne Gold.",
                                "Shared Architecture" to "Android (Kotlin + Jetpack Compose + Media3) connected to Cloud Firestore and Firebase Auth so accounts, watchlists, history, and entitlements stay synchronized."
                            ),
                            onBack = viewModel::popBack
                        )

                        AppDestination.PrivacyPolicy -> StaticInfoScreen(
                            title = "Privacy Policy",
                            sections = listOf(
                                "Data Isolation" to "Your profile, email, phone, watchlist, history, and payment records are isolated under /users/{uid} and enforced by zero-trust Firestore Security Rules.",
                                "Authentication" to "Sign-in is handled securely via Google Identity Credential Manager and Firebase Authentication."
                            ),
                            onBack = viewModel::popBack
                        )

                        AppDestination.Terms -> StaticInfoScreen(
                            title = "Terms & Conditions",
                            sections = listOf(
                                "Premium Membership (₹59)" to "60-day initial offer with first 7 days free. First charge of ₹59 applies on Day 8 covering the remaining 53 days. Thereafter ₹59 every 30 days. AutoPay is enabled only after explicit consent.",
                                "Download Pass (₹5)" to "Separate one-time ₹5 purchase valid for 30 days enabling eligible offline downloads. Not included with Premium Membership.",
                                "Free Membership" to "Authorized free movies, series, and music supported by advertisements."
                            ),
                            onBack = viewModel::popBack
                        )

                        AppDestination.ParityReport -> ParityReportScreen(onBack = viewModel::popBack)

                        AppDestination.AdminDashboard -> {
                            val adminCatalog by viewModel.adminCatalog.collectAsStateWithLifecycle()
                            val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
                            val adminAds by viewModel.adminAds.collectAsStateWithLifecycle()
                            val adminTickets by viewModel.adminTickets.collectAsStateWithLifecycle()
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                catalog = adminCatalog,
                                users = adminUsers,
                                ads = adminAds,
                                tickets = adminTickets,
                                onBack = viewModel::popBack,
                                onSeedCatalog = viewModel::adminSeedCatalog,
                                onSaveCatalogItem = viewModel::adminSaveCatalogItem,
                                onDeleteCatalogItem = viewModel::adminDeleteCatalogItem,
                                onGrantEntitlement = viewModel::adminGrantEntitlement,
                                onSendNotification = viewModel::adminSendNotification,
                                onSaveAd = viewModel::adminSaveAd,
                                onToggleAd = viewModel::adminToggleAd,
                                onResolveTicket = viewModel::adminResolveTicket
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: PrimaryTab, selected: Boolean) = when (tab) {
    PrimaryTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    PrimaryTab.MOVIES -> if (selected) Icons.Filled.Movie else Icons.Outlined.Movie
    PrimaryTab.SERIES -> if (selected) Icons.Filled.LiveTv else Icons.Outlined.LiveTv
    PrimaryTab.MUSIC -> if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote
    PrimaryTab.ACCOUNT -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
