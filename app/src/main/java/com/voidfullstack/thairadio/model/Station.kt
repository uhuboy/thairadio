package com.voidfullstack.thairadio.model

enum class StreamType(val label: String) {
    MP3("MP3"),
    AAC("AAC"),
    HLS("HLS"),
}

enum class StationCategory(val displayName: String) {
    POPULAR("ยอดนิยม"),
    LUKTHUNG("ลูกทุ่ง"),
    NEWS_TALK("ข่าว/ทอล์ก"),
    REGIONAL("ภูมิภาค"),
    ONLINE("ออนไลน์"),
}

enum class StationFilter(val label: String) {
    ALL("ทั้งหมด"),
    POPULAR("ยอดนิยม"),
    LUKTHUNG("ลูกทุ่ง"),
    NEWS_TALK("ข่าว/ทอล์ก"),
    REGIONAL("ภูมิภาค"),
    ONLINE("ออนไลน์"),
    HLS("HLS"),
}

enum class AppTab(val label: String) {
    EXPLORE("สำรวจ"),
    FAVORITES("รายการโปรด"),
}

data class Station(
    val id: String,
    val name: String,
    val freq: String,
    val streamUrl: String,
    val type: StreamType,
    val logoPath: String,
    val category: StationCategory,
) {
    val localLogoAssetPath: String
        get() = "station_logos/$id.png"

    val localLogoUri: String
        get() = "file:///android_asset/$localLogoAssetPath"

    val logoUrl: String
        get() = "https://static.mytuner.mobi/media/tvos_radios/$logoPath"
}

sealed interface PlaybackStatus {
    data object Idle : PlaybackStatus
    data object Buffering : PlaybackStatus
    data object Playing : PlaybackStatus
    data object Paused : PlaybackStatus
    data object Stopped : PlaybackStatus
    data object Ended : PlaybackStatus
    data class Error(val message: String? = null) : PlaybackStatus
}
