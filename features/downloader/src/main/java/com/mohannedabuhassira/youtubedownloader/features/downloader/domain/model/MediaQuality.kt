package com.mohannedabuhassira.youtubedownloader.features.downloader.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class VideoQuality(
    val label: String,
    val height: Int
) {
    P144("144p", 144),
    P240("240p", 240),
    P360("360p", 360),
    P480("480p", 480),
    P720("720p", 720),
    P1080("1080p", 1080),
    P1440("2K HQ", 1440),
    P2160("4K HD", 2160),
    P4320("8K UHD", 4320);

    val formatNoteQuery: String get() = "${height}p"
}

@Serializable
enum class AudioQuality(val kbps: Int) {
    K64(64),
    K128(128),
    K192(192),
    K256(256),
    K320(320);

    val label: String get() = "${kbps}kbps"
}

data class VideoQualityInfo(
    val quality: VideoQuality,
    val sizeBytes: Long? = null
)

data class AudioQualityInfo(
    val quality: AudioQuality,
    val sizeBytes: Long? = null
)
