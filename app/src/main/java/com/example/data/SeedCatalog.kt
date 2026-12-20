package com.example.data

/**
 * Authorized public sample streams (Mux official test HLS streams & SoundHelix royalty-free MP3s)
 * used as initial seed catalog entries. Admins can publish, edit, or replace every entry in Firestore.
 */
object SeedCatalog {

    private const val HLS_BIG_BUCK = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val HLS_SINTEL = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
    private const val HLS_TEARS = "https://test-streams.mux.dev/test_001/stream.m3u8"
    private const val AUDIO_TRACK_1 = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
    private const val AUDIO_TRACK_2 = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
    private const val AUDIO_TRACK_3 = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
    private const val AUDIO_TRACK_4 = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"

    val items: List<CatalogItem> = listOf(
        // Movies
        CatalogItem(
            id = "mov_emerald_crown",
            title = "The Emerald Crown",
            type = ContentType.MOVIE.wire,
            accessTier = AccessTier.FREE.wire,
            posterKey = "img_hero_emerald_crown",
            backdropKey = "img_hero_emerald_crown",
            streamUrl = HLS_BIG_BUCK,
            subtitleLabel = "English / Hindi",
            artistOrDirector = "Dir. Vikram Sen",
            synopsis = "In a neon-draped sovereign metropolis, a former intelligence architect returns to reclaim a vault holding the city's energy ledger before midnight.",
            durationMinutes = 128,
            releaseYear = 2026,
            section = "Originals",
            downloadEligible = true,
            featured = true,
            active = true
        ),
        CatalogItem(
            id = "mov_midnight_cipher",
            title = "Midnight Cipher",
            type = ContentType.MOVIE.wire,
            accessTier = AccessTier.PREMIUM.wire,
            posterKey = "img_poster_midnight_emerald",
            backdropKey = "img_hero_emerald_crown",
            streamUrl = HLS_SINTEL,
            subtitleLabel = "English",
            artistOrDirector = "Dir. Meera Kapoor",
            synopsis = "Under torrential rain, an encrypted courier ledger binds two rival agents across five global harbors in a race to stop an orbital blackout.",
            durationMinutes = 114,
            releaseYear = 2026,
            section = "Trending",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "mov_golden_mirage",
            title = "Golden Mirage",
            type = ContentType.MOVIE.wire,
            accessTier = AccessTier.FREE.wire,
            posterKey = "img_poster_golden_horizon",
            backdropKey = "img_poster_golden_horizon",
            streamUrl = HLS_TEARS,
            subtitleLabel = "Hindi / English",
            artistOrDirector = "Dir. Kabir Malhotra",
            synopsis = "Crossing obsidian desert dunes under a relentless crescent sky, a lone scholar unlocks the ancient citadel that guards forgotten star maps.",
            durationMinutes = 136,
            releaseYear = 2025,
            section = "Cinema",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "mov_velvet_nocturne",
            title = "Velvet Nocturne",
            type = ContentType.MOVIE.wire,
            accessTier = AccessTier.PREMIUM.wire,
            posterKey = "img_poster_velvet_echo",
            backdropKey = "img_poster_velvet_echo",
            streamUrl = HLS_BIG_BUCK,
            subtitleLabel = "English",
            artistOrDirector = "Dir. Ananya Rao",
            synopsis = "A prodigy pianist discovers an unreleased vinyl acetate inside a shuttered jazz lounge, unraveling a thirty-year mystery of lost symphonies.",
            durationMinutes = 102,
            releaseYear = 2026,
            section = "Cinema",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        // Web Series
        CatalogItem(
            id = "ser_shadow_republic",
            title = "Shadow Republic",
            type = ContentType.SERIES.wire,
            accessTier = AccessTier.FREE.wire,
            posterKey = "img_poster_midnight_emerald",
            backdropKey = "img_hero_emerald_crown",
            streamUrl = HLS_BIG_BUCK,
            subtitleLabel = "English / Hindi",
            artistOrDirector = "Created by Arjun Nair",
            synopsis = "Six razor-sharp episodes following an investigative broadcast desk confronting silent power brokers across modern capitals.",
            durationMinutes = 48,
            releaseYear = 2026,
            section = "Originals",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "ser_citadel_of_sand",
            title = "Citadel of Sand",
            type = ContentType.SERIES.wire,
            accessTier = AccessTier.PREMIUM.wire,
            posterKey = "img_poster_golden_horizon",
            backdropKey = "img_poster_golden_horizon",
            streamUrl = HLS_SINTEL,
            subtitleLabel = "Hindi / English",
            artistOrDirector = "Created by Rohan Deshmukh",
            synopsis = "Dynasties collide over trade routes, astronomical treaties, and forbidden gold in this sweeping prestige drama.",
            durationMinutes = 52,
            releaseYear = 2026,
            section = "Trending",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "ser_midnight_sessions",
            title = "Midnight Sessions",
            type = ContentType.SERIES.wire,
            accessTier = AccessTier.FREE.wire,
            posterKey = "img_poster_velvet_echo",
            backdropKey = "img_poster_velvet_echo",
            streamUrl = HLS_TEARS,
            subtitleLabel = "English",
            artistOrDirector = "Created by Priya Iyer",
            synopsis = "An intimate anthology documenting late-night composers, acoustic masters, and stage producers in obsidian studios.",
            durationMinutes = 36,
            releaseYear = 2025,
            section = "Series",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        // Music Tracks
        CatalogItem(
            id = "mus_velvet_echoes",
            title = "Velvet Echoes",
            type = ContentType.MUSIC.wire,
            accessTier = AccessTier.FREE.wire,
            posterKey = "img_poster_velvet_echo",
            backdropKey = "img_poster_velvet_echo",
            streamUrl = AUDIO_TRACK_1,
            subtitleLabel = "Studio Master",
            artistOrDirector = "Aarav Quartet",
            synopsis = "Warm nocturnal piano and brushed percussion recorded live in velvet acoustics.",
            durationMinutes = 6,
            releaseYear = 2026,
            section = "Music",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "mus_emerald_rain",
            title = "Emerald Rain",
            type = ContentType.MUSIC.wire,
            accessTier = AccessTier.FREE.wire,
            posterKey = "img_poster_midnight_emerald",
            backdropKey = "img_poster_midnight_emerald",
            streamUrl = AUDIO_TRACK_2,
            subtitleLabel = "Lossless Mix",
            artistOrDirector = "Nisha Verma",
            synopsis = "Ambient synth pulse blended with midnight strings and deep cinema bass.",
            durationMinutes = 7,
            releaseYear = 2026,
            section = "Music",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "mus_champagne_dawn",
            title = "Champagne Dawn",
            type = ContentType.MUSIC.wire,
            accessTier = AccessTier.PREMIUM.wire,
            posterKey = "img_poster_golden_horizon",
            backdropKey = "img_poster_golden_horizon",
            streamUrl = AUDIO_TRACK_3,
            subtitleLabel = "Spatial Audio",
            artistOrDirector = "Dev & Ensemble",
            synopsis = "Sweeping orchestral brass rising over serene acoustic desert motifs.",
            durationMinutes = 5,
            releaseYear = 2026,
            section = "Music",
            downloadEligible = true,
            featured = false,
            active = true
        ),
        CatalogItem(
            id = "mus_obsidian_suite",
            title = "Obsidian Suite",
            type = ContentType.MUSIC.wire,
            accessTier = AccessTier.PREMIUM.wire,
            posterKey = "img_hero_emerald_crown",
            backdropKey = "img_hero_emerald_crown",
            streamUrl = AUDIO_TRACK_4,
            subtitleLabel = "HD Audio",
            artistOrDirector = "Karan Mehta",
            synopsis = "Signature cinematic score crafted exclusively for The Emerald Crown.",
            durationMinutes = 5,
            releaseYear = 2026,
            section = "Music",
            downloadEligible = true,
            featured = false,
            active = true
        )
    )

    val seriesEpisodes: Map<String, List<Episode>> = mapOf(
        "ser_shadow_republic" to listOf(
            Episode("ep_1", 1, 1, "Static on Channel Nine", "An anonymous drive reveals encrypted transmissions across three ministries.", 46, HLS_BIG_BUCK),
            Episode("ep_2", 2, 1, "Glass Corridor", "A late-night press briefing spirals into a citywide surveillance alert.", 48, HLS_SINTEL),
            Episode("ep_3", 3, 1, "The Obsidian Ledger", "Two journalists decode the maritime shell network behind the power shift.", 51, HLS_TEARS)
        ),
        "ser_citadel_of_sand" to listOf(
            Episode("ep_1", 1, 1, "Gate of Gold", "Envoys arrive at the desert ridge for the centennial trade pact.", 54, HLS_SINTEL),
            Episode("ep_2", 2, 1, "Crescent Meridian", "A missing astrolabe threatens peace between rival oasis houses.", 50, HLS_BIG_BUCK)
        ),
        "ser_midnight_sessions" to listOf(
            Episode("ep_1", 1, 1, "Room Tone in D Minor", "A solo grand piano improvises under a single golden spotlight.", 34, HLS_TEARS),
            Episode("ep_2", 2, 1, "Emerald Acoustics", "Sound engineers sculpt an unforgettable nocturnal quartet session.", 38, HLS_BIG_BUCK)
        )
    )

    val defaultAds: List<AdBanner> = listOf(
        AdBanner(
            id = "ad_upgrade_banner",
            title = "Go Ad-Free with AV OTT Premium",
            placement = "HOME_INLINE",
            sponsor = "AV OTT",
            targetUrl = "internal://subscriptions",
            active = true
        )
    )
}
