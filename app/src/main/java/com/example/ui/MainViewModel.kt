package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.AccessTier
import com.example.data.AdBanner
import com.example.data.AvOttRepository
import com.example.data.CatalogItem
import com.example.data.ContentType
import com.example.data.DownloadRecord
import com.example.data.Episode
import com.example.data.PaymentRecord
import com.example.data.PlanTier
import com.example.data.PlatformConfig
import com.example.data.PlaybackHistory
import com.example.data.SeedCatalog
import com.example.data.SubscriptionRules
import com.example.data.SupportTicket
import com.example.data.UserEntitlement
import com.example.data.UserNotification
import com.example.data.UserProfile
import com.example.data.VideoQuality
import com.example.data.WatchlistItem
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PrimaryTab(val label: String) {
    HOME("Home"),
    MOVIES("Movies"),
    SERIES("Series"),
    MUSIC("Music"),
    ACCOUNT("Account")
}

sealed interface AppDestination {
    data class Tab(val tab: PrimaryTab) : AppDestination
    data object Search : AppDestination
    data class MovieDetail(val itemId: String) : AppDestination
    data class SeriesDetail(val itemId: String) : AppDestination
    data class VideoPlayer(
        val itemId: String,
        val episodeTitle: String? = null,
        val episodeStreamUrl: String? = null,
        val episodeNumber: Long? = null
    ) : AppDestination
    data object MusicPlayer : AppDestination
    data object Profile : AppDestination
    data object Watchlist : AppDestination
    data object Subscriptions : AppDestination
    data object PaymentHistory : AppDestination
    data object DownloadPass : AppDestination
    data object DownloadManager : AppDestination
    data object Notifications : AppDestination
    data object Support : AppDestination
    data object About : AppDestination
    data object PrivacyPolicy : AppDestination
    data object Terms : AppDestination
    data object ParityReport : AppDestination
    data object AdminDashboard : AppDestination
}

data class MusicPlayerState(
    val currentTrack: CatalogItem? = null,
    val queue: List<CatalogItem> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatEnabled: Boolean = false,
    val isBuffering: Boolean = false,
    val playbackError: String? = null
)

class MainViewModel(
    private val repository: AvOttRepository,
    private val currentUser: FirebaseUser,
    appContext: Context
) : ViewModel() {

    val userId: String = currentUser.uid

    // --- Navigation Backstack ---
    private val _backStack = MutableStateFlow<List<AppDestination>>(listOf(AppDestination.Tab(PrimaryTab.HOME)))
    val backStack: StateFlow<List<AppDestination>> = _backStack.asStateFlow()

    val currentDestination: AppDestination
        get() = _backStack.value.lastOrNull() ?: AppDestination.Tab(PrimaryTab.HOME)

    // --- UI Feedback Banner ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // --- Safe Firestore Flow helper (unwraps CancellationException -> FirebaseFirestoreException) ---
    private fun <T> Flow<T>.safeStateIn(initial: T, tag: String): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error in $tag", firestoreError ?: error)
            emit(initial)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initial
        )

    // --- Live Firestore Streams ---
    val platformConfig: StateFlow<PlatformConfig> =
        repository.observePlatformConfig(userId).safeStateIn(PlatformConfig(), "config")

    private val _remoteCatalog = repository.observeActiveCatalog(userId)
        .safeStateIn(emptyList(), "catalog")

    val catalog: StateFlow<List<CatalogItem>> = _remoteCatalog
        .map { list -> list.ifEmpty { SeedCatalog.items } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedCatalog.items)

    val isUsingSeedCatalog: StateFlow<Boolean> = _remoteCatalog
        .map { it.isEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val userProfile: StateFlow<UserProfile?> =
        repository.observeUserProfile(userId).safeStateIn(null, "profile")

    val entitlement: StateFlow<UserEntitlement> =
        repository.observeEntitlement(userId)
            .safeStateIn(UserEntitlement(userId = userId), "entitlement")

    val watchlist: StateFlow<List<WatchlistItem>> =
        repository.observeWatchlist(userId).safeStateIn(emptyList(), "watchlist")

    val history: StateFlow<List<PlaybackHistory>> =
        repository.observeHistory(userId).safeStateIn(emptyList(), "history")

    val downloads: StateFlow<List<DownloadRecord>> =
        repository.observeDownloads(userId).safeStateIn(emptyList(), "downloads")

    val payments: StateFlow<List<PaymentRecord>> =
        repository.observePayments(userId).safeStateIn(emptyList(), "payments")

    val notifications: StateFlow<List<UserNotification>> =
        repository.observeNotifications(userId).safeStateIn(emptyList(), "notifications")

    val myTickets: StateFlow<List<SupportTicket>> =
        repository.observeMyTickets(userId).safeStateIn(emptyList(), "my_tickets")

    val activeAds: StateFlow<List<AdBanner>> =
        repository.observeActiveAds(userId)
            .map { list -> list.ifEmpty { SeedCatalog.defaultAds } }
            .safeStateIn(SeedCatalog.defaultAds, "ads")

    // Admin streams (collected only when AdminDashboard is active)
    val adminCatalog: StateFlow<List<CatalogItem>> =
        repository.observeAllCatalogForAdmin(userId).safeStateIn(emptyList(), "admin_catalog")

    val adminUsers: StateFlow<List<UserProfile>> =
        repository.observeAllUsersForAdmin(userId).safeStateIn(emptyList(), "admin_users")

    val adminAds: StateFlow<List<AdBanner>> =
        repository.observeAllAdsForAdmin(userId).safeStateIn(emptyList(), "admin_ads")

    val adminTickets: StateFlow<List<SupportTicket>> =
        repository.observeAllTicketsForAdmin(userId).safeStateIn(emptyList(), "admin_tickets")

    // --- Shared ExoPlayer for Background Music Playback ---
    private val audioPlayer: ExoPlayer = ExoPlayer.Builder(appContext).build()
    private val _musicState = MutableStateFlow(MusicPlayerState())
    val musicState: StateFlow<MusicPlayerState> = _musicState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserBootstrapped(currentUser)
            _isAdmin.value = repository.checkIsAdmin(currentUser)
        }

        audioPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _musicState.value = _musicState.value.copy(isPlaying = isPlaying)
            }

            override fun onPlaybackStateChanged(state: Int) {
                _musicState.value = _musicState.value.copy(
                    isBuffering = state == Player.STATE_BUFFERING,
                    durationMs = audioPlayer.duration.coerceAtLeast(0L)
                )
                if (state == Player.STATE_ENDED) {
                    if (_musicState.value.repeatEnabled) {
                        audioPlayer.seekTo(0)
                        audioPlayer.play()
                    } else {
                        skipNextTrack()
                    }
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _musicState.value = _musicState.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    playbackError = "Unable to stream track right now."
                )
            }
        })

        viewModelScope.launch {
            while (isActive) {
                if (audioPlayer.isPlaying || _musicState.value.currentTrack != null) {
                    _musicState.value = _musicState.value.copy(
                        positionMs = audioPlayer.currentPosition.coerceAtLeast(0L),
                        durationMs = audioPlayer.duration.coerceAtLeast(0L)
                    )
                }
                delay(500)
            }
        }
    }

    // --- Navigation Helpers ---
    fun navigate(destination: AppDestination) {
        val current = _backStack.value
        if (current.lastOrNull() == destination) return
        _backStack.value = current + destination
    }

    fun switchTab(tab: PrimaryTab) {
        _backStack.value = listOf(AppDestination.Tab(tab))
    }

    fun popBack() {
        val current = _backStack.value
        if (current.size > 1) {
            _backStack.value = current.dropLast(1)
        } else {
            _backStack.value = listOf(AppDestination.Tab(PrimaryTab.HOME))
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    // --- Catalog & Episode Lookups ---
    fun findItem(itemId: String): CatalogItem? =
        catalog.value.firstOrNull { it.id == itemId }
            ?: SeedCatalog.items.firstOrNull { it.id == itemId }

    fun observeEpisodes(itemId: String): Flow<List<Episode>> =
        repository.observeEpisodes(itemId, userId)
            .map { remote -> remote.ifEmpty { SeedCatalog.seriesEpisodes[itemId].orEmpty() } }
            .catch { emit(SeedCatalog.seriesEpisodes[itemId].orEmpty()) }

    fun isItemInWatchlist(itemId: String): Boolean =
        watchlist.value.any { it.catalogItemId == itemId }

    // --- Music Player Controls ---
    fun playTrack(track: CatalogItem, queue: List<CatalogItem> = catalog.value.filter { it.contentType == ContentType.MUSIC }) {
        val safeQueue = queue.ifEmpty { listOf(track) }
        if (track.tier == AccessTier.PREMIUM && !entitlement.value.hasPremiumAccess) {
            showMessage("This track requires AV OTT Premium (₹59).")
            navigate(AppDestination.Subscriptions)
            return
        }
        _musicState.value = _musicState.value.copy(
            currentTrack = track,
            queue = safeQueue,
            playbackError = null,
            isBuffering = true
        )
        audioPlayer.setMediaItem(MediaItem.fromUri(track.streamUrl))
        audioPlayer.prepare()
        audioPlayer.play()
        viewModelScope.launch {
            repository.savePlaybackProgress(track, 0L, track.durationMinutes * 60L)
        }
    }

    fun toggleMusicPlayPause() {
        if (audioPlayer.isPlaying) audioPlayer.pause()
        else if (_musicState.value.currentTrack != null) audioPlayer.play()
    }

    fun pauseMusicForVideo() {
        if (audioPlayer.isPlaying) audioPlayer.pause()
    }

    fun seekMusicTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs.coerceAtLeast(0L))
        _musicState.value = _musicState.value.copy(positionMs = positionMs.coerceAtLeast(0L))
    }

    fun skipNextTrack() {
        val state = _musicState.value
        val queue = state.queue
        val current = state.currentTrack ?: return
        if (queue.isEmpty()) return
        val next = if (state.shuffleEnabled && queue.size > 1) {
            queue.filter { it.id != current.id }.random()
        } else {
            val idx = queue.indexOfFirst { it.id == current.id }
            queue[(idx + 1) % queue.size]
        }
        playTrack(next, queue)
    }

    fun skipPrevTrack() {
        val state = _musicState.value
        val queue = state.queue
        val current = state.currentTrack ?: return
        if (audioPlayer.currentPosition > 4000L) {
            audioPlayer.seekTo(0L)
            return
        }
        if (queue.isEmpty()) return
        val idx = queue.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val prev = queue[(idx - 1 + queue.size) % queue.size]
        playTrack(prev, queue)
    }

    fun toggleShuffle() {
        _musicState.value = _musicState.value.copy(shuffleEnabled = !_musicState.value.shuffleEnabled)
    }

    fun toggleRepeat() {
        _musicState.value = _musicState.value.copy(repeatEnabled = !_musicState.value.repeatEnabled)
    }

    // --- User Actions ---
    fun toggleWatchlist(item: CatalogItem) {
        val currentlySaved = watchlist.value.any { it.catalogItemId == item.id }
        viewModelScope.launch {
            repository.toggleWatchlist(item, currentlySaved)
                .onSuccess { added ->
                    showMessage(if (added) "Added to Watchlist" else "Removed from Watchlist")
                }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update Watchlist") }
        }
    }

    fun saveVideoProgress(item: CatalogItem, progressSec: Long, durationSec: Long, episodeNumber: Long?) {
        viewModelScope.launch {
            repository.savePlaybackProgress(item, progressSec, durationSec, episodeNumber)
        }
    }

    fun requestDownload(item: CatalogItem, quality: VideoQuality = VideoQuality.Q720) {
        if (!item.downloadEligible) {
            showMessage("This title is not eligible for offline download.")
            return
        }
        if (!entitlement.value.downloadPassActive) {
            showMessage("Download Pass (₹5 / 30 days) is required separately from Premium.")
            navigate(AppDestination.DownloadPass)
            return
        }
        viewModelScope.launch {
            repository.queueDownload(item, quality)
                .onSuccess { showMessage("${item.title} queued in Download Manager.") }
                .onFailure { showMessage(it.localizedMessage ?: "Download Pass check failed.") }
        }
    }

    fun deleteDownload(itemId: String) {
        viewModelScope.launch {
            repository.deleteDownload(itemId)
                .onSuccess { showMessage("Download removed.") }
                .onFailure { showMessage(it.localizedMessage ?: "Unable to remove download.") }
        }
    }

    fun updateAutoPayConsent(authorized: Boolean) {
        viewModelScope.launch {
            repository.updateAutoPayConsent(authorized)
                .onSuccess {
                    showMessage(if (authorized) "AutoPay consent recorded." else "AutoPay consent revoked.")
                }
                .onFailure { showMessage(it.localizedMessage ?: "Could not update AutoPay setting.") }
        }
    }

    fun requestPremiumOrder(autoPayAuthorized: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createCheckoutOrder(
                orderType = "PREMIUM_TRIAL",
                amountInr = SubscriptionRules.PREMIUM_PRICE_INR,
                autoPayAuthorized = autoPayAuthorized,
                notes = "60-day initial offer: 7 days free, ₹59 charged on Day 8 (53 days), then ₹59/30 days. Awaiting live gateway webhook."
            ).onSuccess { orderId ->
                showMessage("Order $orderId logged as PENDING_GATEWAY. Live payment capture requires server webhook.")
            }.onFailure {
                showMessage(it.localizedMessage ?: "Could not create checkout order.")
            }
            _isBusy.value = false
        }
    }

    fun requestDownloadPassOrder() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createCheckoutOrder(
                orderType = "DOWNLOAD_PASS",
                amountInr = SubscriptionRules.DOWNLOAD_PASS_PRICE_INR,
                autoPayAuthorized = false,
                notes = "Separate ₹5 one-time Download Pass (30 days validity). Awaiting live gateway webhook."
            ).onSuccess { orderId ->
                showMessage("Download Pass order $orderId logged as PENDING_GATEWAY.")
            }.onFailure {
                showMessage(it.localizedMessage ?: "Could not create Download Pass order.")
            }
            _isBusy.value = false
        }
    }

    fun cancelPendingOrder(paymentId: String) {
        viewModelScope.launch {
            repository.cancelPendingOrder(paymentId)
                .onSuccess { showMessage("Pending order cancelled.") }
                .onFailure { showMessage(it.localizedMessage ?: "Could not cancel order.") }
        }
    }

    fun cancelSubscription() {
        viewModelScope.launch {
            repository.cancelSubscription()
                .onSuccess { showMessage("Membership cancelled & AutoPay revoked.") }
                .onFailure { showMessage(it.localizedMessage ?: "Unable to cancel membership.") }
        }
    }

    fun updateProfile(
        displayName: String,
        phone: String,
        preferredLanguage: String,
        preferredQuality: VideoQuality,
        subtitlesEnabled: Boolean,
        musicGenres: List<String>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfile(displayName, phone, preferredLanguage, preferredQuality, subtitlesEnabled, musicGenres)
                .onSuccess { showMessage("Profile synchronized across devices.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to save profile.") }
            _isBusy.value = false
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch { repository.markNotificationRead(notifId) }
    }

    fun deleteNotification(notifId: String) {
        viewModelScope.launch { repository.deleteNotification(notifId) }
    }

    fun submitTicket(subject: String, message: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitSupportTicket(subject, message)
                .onSuccess { showMessage("Support ticket submitted.") }
                .onFailure { showMessage(it.localizedMessage ?: "Could not submit ticket.") }
            _isBusy.value = false
        }
    }

    // --- Admin Actions ---
    fun adminSeedCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSeedPlatformAndCatalog()
                .onSuccess { showMessage("Catalog, episodes, config & ads published to Firestore.") }
                .onFailure { showMessage(it.localizedMessage ?: "Admin seed failed.") }
            _isBusy.value = false
        }
    }

    fun adminSaveCatalogItem(
        id: String?,
        title: String,
        type: ContentType,
        accessTier: AccessTier,
        posterKey: String,
        streamUrl: String,
        artistOrDirector: String,
        synopsis: String,
        durationMinutes: Int,
        releaseYear: Int,
        section: String,
        downloadEligible: Boolean,
        featured: Boolean,
        active: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminUpsertCatalogItem(
                id, title, type, accessTier, posterKey, streamUrl,
                artistOrDirector, synopsis, durationMinutes, releaseYear,
                section, downloadEligible, featured, active
            ).onSuccess { showMessage("Catalog title saved to Firestore.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to save title.") }
            _isBusy.value = false
        }
    }

    fun adminDeleteCatalogItem(itemId: String) {
        viewModelScope.launch {
            repository.adminDeleteCatalogItem(itemId)
                .onSuccess { showMessage("Title removed from catalog.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to delete title.") }
        }
    }

    fun adminGrantEntitlement(
        targetUserId: String,
        planTier: PlanTier,
        downloadPassActive: Boolean,
        autoPayAuthorized: Boolean
    ) {
        viewModelScope.launch {
            repository.adminGrantEntitlement(targetUserId, planTier, downloadPassActive, autoPayAuthorized)
                .onSuccess { showMessage("Entitlement updated for user.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update entitlement.") }
        }
    }

    fun adminSendNotification(targetUserId: String, title: String, body: String) {
        viewModelScope.launch {
            repository.adminSendNotification(targetUserId, title, body)
                .onSuccess { showMessage("Notification sent.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to send notification.") }
        }
    }

    fun adminSaveAd(title: String, sponsor: String, placement: String, active: Boolean) {
        viewModelScope.launch {
            repository.adminUpsertAd(null, title, sponsor, placement, active)
                .onSuccess { showMessage("Ad placement saved.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to save ad.") }
        }
    }

    fun adminToggleAd(ad: AdBanner) {
        viewModelScope.launch {
            repository.adminUpsertAd(ad.id, ad.title, ad.sponsor, ad.placement, !ad.active)
                .onSuccess { showMessage("Ad status updated.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update ad.") }
        }
    }

    fun adminResolveTicket(ticket: SupportTicket) {
        viewModelScope.launch {
            repository.adminResolveTicket(ticket.id, ticket.status != "RESOLVED")
                .onSuccess { showMessage("Ticket status updated.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update ticket.") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }

    private companion object {
        const val TAG = "AvOttVM"
    }
}
