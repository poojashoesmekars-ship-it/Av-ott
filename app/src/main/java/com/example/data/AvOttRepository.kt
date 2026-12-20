package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class AvOttRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google.")

    private fun <T> Flow<T>.logFirestoreErrors(
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- Bootstrap user profile & default entitlement on first login ---
    suspend fun ensureUserBootstrapped(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "AV Member").take(80)
                val email = user.email?.takeIf { it.isNotBlank() }?.take(160)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", displayName)
                    if (email != null) put("email", email)
                    put("phoneVerified", false)
                    put("preferredLanguage", "English")
                    put("preferredQuality", VideoQuality.AUTO.wire)
                    put("subtitlesEnabled", true)
                    put("musicGenres", listOf("Cinematic", "Jazz"))
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(payload).await()
            }

            val entRef = userRef.collection("entitlement").document("current")
            val entSnap = entRef.get().await()
            if (!entSnap.exists()) {
                val entPayload = mapOf(
                    "userId" to uid,
                    "planTier" to PlanTier.FREE.wire,
                    "autoPayAuthorized" to false,
                    "premiumPriceInr" to SubscriptionRules.PREMIUM_PRICE_INR,
                    "initialOfferDays" to SubscriptionRules.INITIAL_OFFER_DAYS,
                    "trialDays" to SubscriptionRules.TRIAL_DAYS,
                    "firstChargeDay" to SubscriptionRules.FIRST_CHARGE_DAY,
                    "renewalCycleDays" to SubscriptionRules.RENEWAL_CYCLE_DAYS,
                    "downloadPassActive" to false,
                    "downloadPassPriceInr" to SubscriptionRules.DOWNLOAD_PASS_PRICE_INR,
                    "downloadPassDays" to SubscriptionRules.DOWNLOAD_PASS_DURATION_DAYS,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                entRef.set(entPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    // --- Admin role detection ---
    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        val emailMatch = user.email.equals(SubscriptionRules.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
        if (emailMatch) return true
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    // --- Platform Config ---
    fun observePlatformConfig(uid: String): Flow<PlatformConfig> =
        db.collection("config").document("platform")
            .snapshots()
            .map { snap ->
                snap.toObject(PlatformConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: PlatformConfig()
            }
            .logFirestoreErrors(OperationType.GET, "config/platform", uid)

    // --- Shared Catalog (aligned with rules: active == true for standard users) ---
    fun observeActiveCatalog(uid: String): Flow<List<CatalogItem>> =
        db.collection("catalog")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(CatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.featured }
            }
            .logFirestoreErrors(OperationType.LIST, "catalog", uid)

    fun observeAllCatalogForAdmin(uid: String): Flow<List<CatalogItem>> =
        db.collection("catalog")
            .snapshots()
            .map { snap ->
                snap.toObjects(CatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.title }
            }
            .logFirestoreErrors(OperationType.LIST, "catalog", uid)

    fun observeEpisodes(catalogItemId: String, uid: String): Flow<List<Episode>> =
        db.collection("catalog").document(catalogItemId).collection("episodes")
            .orderBy("seasonNumber", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(Episode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
            }
            .logFirestoreErrors(OperationType.LIST, "catalog/$catalogItemId/episodes", uid)

    // --- Active Free-Tier Ads ---
    fun observeActiveAds(uid: String): Flow<List<AdBanner>> =
        db.collection("ads")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(AdBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "ads", uid)

    fun observeAllAdsForAdmin(uid: String): Flow<List<AdBanner>> =
        db.collection("ads")
            .snapshots()
            .map { snap ->
                snap.toObjects(AdBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "ads", uid)

    // --- User Profile ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    suspend fun updateProfile(
        displayName: String,
        phone: String,
        preferredLanguage: String,
        preferredQuality: VideoQuality,
        subtitlesEnabled: Boolean,
        musicGenres: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val cleanPhone = phone.trim().take(24)
            val payload = buildMap<String, Any> {
                put("displayName", cleanName)
                if (cleanPhone.isNotEmpty()) put("phone", cleanPhone)
                put("preferredLanguage", preferredLanguage.trim().ifEmpty { "English" }.take(40))
                put("preferredQuality", preferredQuality.wire)
                put("subtitlesEnabled", subtitlesEnabled)
                put("musicGenres", musicGenres.take(10))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Entitlement ---
    fun observeEntitlement(uid: String): Flow<UserEntitlement> =
        db.collection("users").document(uid).collection("entitlement").document("current")
            .snapshots()
            .map { snap ->
                snap.toObject(UserEntitlement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserEntitlement(userId = uid)
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid/entitlement/current", uid)

    suspend fun updateAutoPayConsent(authorized: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/entitlement/current"
        return try {
            db.document(path).update(
                mapOf(
                    "autoPayAuthorized" to authorized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelSubscription(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/entitlement/current"
        return try {
            db.document(path).update(
                mapOf(
                    "planTier" to PlanTier.CANCELLED.wire,
                    "autoPayAuthorized" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Watchlist ---
    fun observeWatchlist(uid: String): Flow<List<WatchlistItem>> = flow {
        emitAll(
            db.collection("users").document(uid).collection("watchlist")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WatchlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "users/$uid/watchlist", uid)
        )
    }

    suspend fun toggleWatchlist(item: CatalogItem, currentlyInWatchlist: Boolean): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/watchlist/${item.id}"
        return try {
            val docRef = db.collection("users").document(uid).collection("watchlist").document(item.id)
            if (currentlyInWatchlist) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "catalogItemId" to item.id,
                    "title" to item.title.take(120),
                    "contentType" to item.contentType.wire,
                    "posterKey" to item.posterKey.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Playback History / Resume ---
    fun observeHistory(uid: String): Flow<List<PlaybackHistory>> =
        db.collection("users").document(uid).collection("history")
            .snapshots()
            .map { snap ->
                snap.toObjects(PlaybackHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/history", uid)

    suspend fun savePlaybackProgress(
        item: CatalogItem,
        progressSeconds: Long,
        durationSeconds: Long,
        episodeNumber: Long? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/history/${item.id}"
        return try {
            val safeProgress = progressSeconds.coerceIn(0L, 86400L)
            val safeDuration = durationSeconds.coerceIn(0L, 86400L)
            val docRef = db.collection("users").document(uid).collection("history").document(item.id)
            val exists = docRef.get().await().exists()
            val payload = buildMap<String, Any> {
                put("title", item.title.take(120))
                put("contentType", item.contentType.wire)
                put("posterKey", item.posterKey.take(500))
                put("progressSeconds", safeProgress)
                put("durationSeconds", safeDuration)
                if (episodeNumber != null && episodeNumber in 1L..500L) {
                    put("episodeNumber", episodeNumber)
                }
                put("updatedAt", FieldValue.serverTimestamp())
                if (!exists) {
                    put("userId", uid)
                    put("catalogItemId", item.id)
                }
            }
            if (exists) docRef.update(payload).await() else docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Downloads (enforced server-side by Download Pass rule) ---
    fun observeDownloads(uid: String): Flow<List<DownloadRecord>> =
        db.collection("users").document(uid).collection("downloads")
            .snapshots()
            .map { snap ->
                snap.toObjects(DownloadRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/downloads", uid)

    suspend fun queueDownload(item: CatalogItem, quality: VideoQuality): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/downloads/${item.id}"
        return try {
            val payload = mapOf(
                "userId" to uid,
                "catalogItemId" to item.id,
                "title" to item.title.take(120),
                "contentType" to item.contentType.wire,
                "posterKey" to item.posterKey.take(500),
                "quality" to quality.wire,
                "status" to "QUEUED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDownload(itemId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/downloads/$itemId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Payment Ledger (creates honest PENDING_GATEWAY order; no fake success) ---
    fun observePayments(uid: String): Flow<List<PaymentRecord>> =
        db.collection("users").document(uid).collection("payments")
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/payments", uid)

    suspend fun createCheckoutOrder(
        orderType: String,
        amountInr: Int,
        autoPayAuthorized: Boolean,
        notes: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val ref = db.collection("users").document(uid).collection("payments").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "orderType" to orderType,
                "amountInr" to amountInr,
                "status" to "PENDING_GATEWAY",
                "autoPayAuthorized" to autoPayAuthorized,
                "notes" to notes.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingOrder(paymentId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/payments/$paymentId"
        return try {
            db.document(path).update(
                mapOf("status" to "CANCELLED", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Notifications ---
    fun observeNotifications(uid: String): Flow<List<UserNotification>> =
        db.collection("users").document(uid).collection("notifications")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/notifications", uid)

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/notifications/$notifId"
        return try {
            db.document(path).update(
                mapOf("readFlag" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notifId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/notifications/$notifId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Support Tickets ---
    fun observeMyTickets(uid: String): Flow<List<SupportTicket>> =
        db.collection("support_tickets")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "support_tickets", uid)

    fun observeAllTicketsForAdmin(uid: String): Flow<List<SupportTicket>> =
        db.collection("support_tickets")
            .snapshots()
            .map { snap ->
                snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "support_tickets", uid)

    suspend fun submitSupportTicket(subject: String, message: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val ref = db.collection("support_tickets").document()
        return try {
            val s = subject.trim().take(120)
            val m = message.trim().take(1500)
            require(s.length >= 2) { "Subject must be at least 2 characters." }
            require(m.length >= 5) { "Message must be at least 5 characters." }
            val payload = mapOf(
                "userId" to uid,
                "subject" to s,
                "message" to m,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // --- Admin Operations (protected server-side by isAdmin() in firestore.rules) ---
    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users", uid)

    suspend fun adminSeedPlatformAndCatalog(): Result<Unit> {
        return try {
            requireUserId()
            val configPayload = mapOf(
                "brandName" to SubscriptionRules.BRAND_NAME,
                "tagline" to SubscriptionRules.TAGLINE,
                "premiumPriceInr" to SubscriptionRules.PREMIUM_PRICE_INR,
                "initialOfferDays" to SubscriptionRules.INITIAL_OFFER_DAYS,
                "trialDays" to SubscriptionRules.TRIAL_DAYS,
                "firstChargeDay" to SubscriptionRules.FIRST_CHARGE_DAY,
                "firstChargeCoverageDays" to SubscriptionRules.FIRST_CHARGE_COVERAGE_DAYS,
                "renewalCycleDays" to SubscriptionRules.RENEWAL_CYCLE_DAYS,
                "downloadPassPriceInr" to SubscriptionRules.DOWNLOAD_PASS_PRICE_INR,
                "downloadPassDurationDays" to SubscriptionRules.DOWNLOAD_PASS_DURATION_DAYS,
                "freeTierAdsEnabled" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("config").document("platform").set(configPayload).await()

            SeedCatalog.items.forEach { item ->
                val payload = mapOf(
                    "title" to item.title,
                    "type" to item.type,
                    "accessTier" to item.accessTier,
                    "posterKey" to item.posterKey,
                    "backdropKey" to item.backdropKey,
                    "streamUrl" to item.streamUrl,
                    "subtitleLabel" to item.subtitleLabel,
                    "artistOrDirector" to item.artistOrDirector,
                    "synopsis" to item.synopsis,
                    "durationMinutes" to item.durationMinutes.toInt(),
                    "releaseYear" to item.releaseYear.toInt(),
                    "section" to item.section,
                    "downloadEligible" to item.downloadEligible,
                    "featured" to item.featured,
                    "active" to item.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("catalog").document(item.id).set(payload).await()
            }

            SeedCatalog.seriesEpisodes.forEach { (seriesId, eps) ->
                eps.forEach { ep ->
                    val epPayload = mapOf(
                        "episodeNumber" to ep.episodeNumber.toInt(),
                        "seasonNumber" to ep.seasonNumber.toInt(),
                        "title" to ep.title,
                        "synopsis" to ep.synopsis,
                        "durationMinutes" to ep.durationMinutes.toInt(),
                        "streamUrl" to ep.streamUrl,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("catalog").document(seriesId)
                        .collection("episodes").document(ep.id)
                        .set(epPayload).await()
                }
            }

            SeedCatalog.defaultAds.forEach { ad ->
                db.collection("ads").document(ad.id).set(
                    mapOf(
                        "title" to ad.title,
                        "placement" to ad.placement,
                        "sponsor" to ad.sponsor,
                        "targetUrl" to ad.targetUrl,
                        "active" to ad.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog")
            Result.failure(e)
        }
    }

    suspend fun adminUpsertCatalogItem(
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
    ): Result<Unit> {
        val docRef = if (id.isNullOrBlank()) db.collection("catalog").document()
        else db.collection("catalog").document(id)
        return try {
            requireUserId()
            val exists = docRef.get().await().exists()
            val payload = buildMap<String, Any> {
                put("title", title.trim().take(120))
                put("type", type.wire)
                put("accessTier", accessTier.wire)
                put("posterKey", posterKey.trim().ifEmpty { "img_poster_midnight_emerald" }.take(500))
                put("backdropKey", posterKey.trim().ifEmpty { "img_hero_emerald_crown" }.take(500))
                put("streamUrl", streamUrl.trim().take(800))
                put("subtitleLabel", "English")
                if (artistOrDirector.isNotBlank()) put("artistOrDirector", artistOrDirector.trim().take(120))
                if (synopsis.isNotBlank()) put("synopsis", synopsis.trim().take(1500))
                put("durationMinutes", durationMinutes.coerceIn(0, 600))
                put("releaseYear", releaseYear.coerceIn(1900, 2100))
                put("section", section.trim().ifEmpty { "Originals" }.take(40))
                put("downloadEligible", downloadEligible)
                put("featured", featured)
                put("active", active)
                put("updatedAt", FieldValue.serverTimestamp())
                if (!exists) put("createdAt", FieldValue.serverTimestamp())
            }
            if (exists) docRef.update(payload).await() else docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteCatalogItem(itemId: String): Result<Unit> {
        val path = "catalog/$itemId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminGrantEntitlement(
        targetUserId: String,
        planTier: PlanTier,
        downloadPassActive: Boolean,
        autoPayAuthorized: Boolean
    ): Result<Unit> {
        val path = "users/$targetUserId/entitlement/current"
        return try {
            requireUserId()
            val ref = db.document(path)
            val exists = ref.get().await().exists()
            val expiresAt = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000))
            val payload = buildMap<String, Any> {
                put("userId", targetUserId)
                put("planTier", planTier.wire)
                put("autoPayAuthorized", autoPayAuthorized)
                put("premiumPriceInr", SubscriptionRules.PREMIUM_PRICE_INR)
                put("initialOfferDays", SubscriptionRules.INITIAL_OFFER_DAYS)
                put("trialDays", SubscriptionRules.TRIAL_DAYS)
                put("firstChargeDay", SubscriptionRules.FIRST_CHARGE_DAY)
                put("renewalCycleDays", SubscriptionRules.RENEWAL_CYCLE_DAYS)
                put("downloadPassActive", downloadPassActive)
                put("downloadPassPriceInr", SubscriptionRules.DOWNLOAD_PASS_PRICE_INR)
                put("downloadPassDays", SubscriptionRules.DOWNLOAD_PASS_DURATION_DAYS)
                if (downloadPassActive) put("downloadPassExpiresAt", expiresAt)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSendNotification(
        targetUserId: String,
        title: String,
        body: String,
        category: String = "SYSTEM"
    ): Result<Unit> {
        val ref = db.collection("users").document(targetUserId).collection("notifications").document()
        return try {
            requireUserId()
            ref.set(
                mapOf(
                    "userId" to targetUserId,
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(600),
                    "category" to category,
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminUpsertAd(
        id: String?,
        title: String,
        sponsor: String,
        placement: String,
        active: Boolean
    ): Result<Unit> {
        val ref = if (id.isNullOrBlank()) db.collection("ads").document() else db.collection("ads").document(id)
        return try {
            requireUserId()
            ref.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "sponsor" to sponsor.trim().take(80),
                    "placement" to placement.trim().ifEmpty { "HOME_INLINE" }.take(40),
                    "targetUrl" to "internal://subscriptions",
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveTicket(ticketId: String, resolved: Boolean): Result<Unit> {
        val path = "support_tickets/$ticketId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to if (resolved) "RESOLVED" else "OPEN",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdatePaymentStatus(
        targetUserId: String,
        paymentId: String,
        status: String
    ): Result<Unit> {
        val path = "users/$targetUserId/payments/$paymentId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
