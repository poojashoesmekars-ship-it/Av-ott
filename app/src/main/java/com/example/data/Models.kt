package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ContentType(val wire: String) {
    MOVIE("MOVIE"),
    SERIES("SERIES"),
    MUSIC("MUSIC");

    companion object {
        fun fromWire(raw: String?): ContentType =
            entries.firstOrNull { it.wire == raw } ?: MOVIE
    }
}

enum class AccessTier(val wire: String) {
    FREE("FREE"),
    PREMIUM("PREMIUM");

    companion object {
        fun fromWire(raw: String?): AccessTier =
            entries.firstOrNull { it.wire == raw } ?: FREE
    }
}

enum class PlanTier(val wire: String) {
    FREE("FREE"),
    PREMIUM_TRIAL("PREMIUM_TRIAL"),
    PREMIUM_ACTIVE("PREMIUM_ACTIVE"),
    CANCELLED("CANCELLED");

    companion object {
        fun fromWire(raw: String?): PlanTier =
            entries.firstOrNull { it.wire == raw } ?: FREE
    }
}

enum class VideoQuality(val wire: String, val label: String, val maxHeight: Int) {
    AUTO("AUTO", "Auto (Adaptive)", Int.MAX_VALUE),
    Q1080("1080P", "Full HD 1080p", 1080),
    Q720("720P", "HD 720p", 720),
    Q480("480P", "SD 480p", 480);

    companion object {
        fun fromWire(raw: String?): VideoQuality =
            entries.firstOrNull { it.wire == raw } ?: AUTO
    }
}

/**
 * Single source of truth for AV OTT subscription & Download Pass pricing rules.
 * Mirrors /config/platform and Firestore security rule constraints.
 */
object SubscriptionRules {
    const val BRAND_NAME = "AV OTT"
    const val TAGLINE = "YOUR WORLD OF ENTERTAINMENT"
    const val PREMIUM_PRICE_INR = 59
    const val INITIAL_OFFER_DAYS = 60
    const val TRIAL_DAYS = 7
    const val FIRST_CHARGE_DAY = 8
    const val FIRST_CHARGE_COVERAGE_DAYS = 53
    const val RENEWAL_CYCLE_DAYS = 30
    const val DOWNLOAD_PASS_PRICE_INR = 5
    const val DOWNLOAD_PASS_DURATION_DAYS = 30
    const val ADMIN_EMAIL = "ambelaxmi7@gmail.com"
}

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "platform",
    val brandName: String = SubscriptionRules.BRAND_NAME,
    val tagline: String = SubscriptionRules.TAGLINE,
    val premiumPriceInr: Long = SubscriptionRules.PREMIUM_PRICE_INR.toLong(),
    val initialOfferDays: Long = SubscriptionRules.INITIAL_OFFER_DAYS.toLong(),
    val trialDays: Long = SubscriptionRules.TRIAL_DAYS.toLong(),
    val firstChargeDay: Long = SubscriptionRules.FIRST_CHARGE_DAY.toLong(),
    val firstChargeCoverageDays: Long = SubscriptionRules.FIRST_CHARGE_COVERAGE_DAYS.toLong(),
    val renewalCycleDays: Long = SubscriptionRules.RENEWAL_CYCLE_DAYS.toLong(),
    val downloadPassPriceInr: Long = SubscriptionRules.DOWNLOAD_PASS_PRICE_INR.toLong(),
    val downloadPassDurationDays: Long = SubscriptionRules.DOWNLOAD_PASS_DURATION_DAYS.toLong(),
    val freeTierAdsEnabled: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val type: String = ContentType.MOVIE.wire,
    val accessTier: String = AccessTier.FREE.wire,
    val posterKey: String = "img_poster_midnight_emerald",
    val backdropKey: String = "img_hero_emerald_crown",
    val streamUrl: String = "",
    val subtitleLabel: String = "English",
    val artistOrDirector: String = "",
    val synopsis: String = "",
    val durationMinutes: Long = 0L,
    val releaseYear: Long = 2026L,
    val section: String = "Originals",
    val downloadEligible: Boolean = true,
    val featured: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val contentType: ContentType get() = ContentType.fromWire(type)
    val tier: AccessTier get() = AccessTier.fromWire(accessTier)
}

@Keep
@IgnoreExtraProperties
data class Episode(
    @DocumentId val id: String = "",
    val episodeNumber: Long = 1L,
    val seasonNumber: Long = 1L,
    val title: String = "",
    val synopsis: String = "",
    val durationMinutes: Long = 42L,
    val streamUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val phoneVerified: Boolean = false,
    val preferredLanguage: String = "English",
    val preferredQuality: String = VideoQuality.AUTO.wire,
    val subtitlesEnabled: Boolean = true,
    val musicGenres: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserEntitlement(
    @DocumentId val id: String = "current",
    val userId: String = "",
    val planTier: String = PlanTier.FREE.wire,
    val autoPayAuthorized: Boolean = false,
    val premiumPriceInr: Long = SubscriptionRules.PREMIUM_PRICE_INR.toLong(),
    val initialOfferDays: Long = SubscriptionRules.INITIAL_OFFER_DAYS.toLong(),
    val trialDays: Long = SubscriptionRules.TRIAL_DAYS.toLong(),
    val firstChargeDay: Long = SubscriptionRules.FIRST_CHARGE_DAY.toLong(),
    val renewalCycleDays: Long = SubscriptionRules.RENEWAL_CYCLE_DAYS.toLong(),
    val downloadPassActive: Boolean = false,
    val downloadPassPriceInr: Long = SubscriptionRules.DOWNLOAD_PASS_PRICE_INR.toLong(),
    val downloadPassDays: Long = SubscriptionRules.DOWNLOAD_PASS_DURATION_DAYS.toLong(),
    val downloadPassExpiresAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tier: PlanTier get() = PlanTier.fromWire(planTier)
    val hasPremiumAccess: Boolean
        get() = tier == PlanTier.PREMIUM_TRIAL || tier == PlanTier.PREMIUM_ACTIVE
    val shouldShowAds: Boolean get() = !hasPremiumAccess
}

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val catalogItemId: String = "",
    val title: String = "",
    val contentType: String = ContentType.MOVIE.wire,
    val posterKey: String = "img_poster_midnight_emerald",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlaybackHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val catalogItemId: String = "",
    val title: String = "",
    val contentType: String = ContentType.MOVIE.wire,
    val posterKey: String = "img_poster_midnight_emerald",
    val progressSeconds: Long = 0L,
    val durationSeconds: Long = 0L,
    val episodeNumber: Long? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DownloadRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val catalogItemId: String = "",
    val title: String = "",
    val contentType: String = ContentType.MOVIE.wire,
    val posterKey: String = "img_poster_midnight_emerald",
    val quality: String = VideoQuality.Q720.wire,
    val status: String = "QUEUED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderType: String = "PREMIUM_TRIAL",
    val amountInr: Long = SubscriptionRules.PREMIUM_PRICE_INR.toLong(),
    val status: String = "PENDING_GATEWAY",
    val autoPayAuthorized: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val placement: String = "HOME_INLINE",
    val sponsor: String = "",
    val targetUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
