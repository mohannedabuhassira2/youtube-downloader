package com.mohannedabuhassira.youtubedownloader.features.downloader.data.mapper

import com.mohannedabuhassira.youtubedownloader.core.network.client.NetworkFormatResource
import com.mohannedabuhassira.youtubedownloader.core.network.client.NetworkVideoResource
import com.mohannedabuhassira.youtubedownloader.features.downloader.domain.model.*

internal fun NetworkVideoResource.toVideoModel(): VideoModel {
    val bestAudioSize = formats.findBestAudioSize()

    return VideoModel(
        id = id,
        title = title,
        thumbnail = thumbnail,
        duration = durationSeconds,
        uploader = uploader,
        qualities = mapVideoQualities(formats, bestAudioSize),
        audioQualities = mapAudioQualities(durationSeconds)
    )
}

private fun List<NetworkFormatResource>.findBestAudioSize(): Long {
    return filter { it.vcodec == "none" && it.acodec != "none" }
        .maxByOrNull { it.abr }
        ?.fileSize ?: 0L
}

private fun mapVideoQualities(
    formats: List<NetworkFormatResource>,
    bestAudioSize: Long
): List<VideoQualityInfo> {
    return VideoQuality.entries.mapNotNull { quality ->
        val candidates = formats.filter { format ->
            format.vcodec != "none" && format.formatNote?.contains(quality.formatNoteQuery) == true
        }

        val bestFormat = selectBestVideoFormat(candidates)

        bestFormat?.let {
            val totalSize = it.fileSize + bestAudioSize
            VideoQualityInfo(quality, totalSize.takeIf { size -> size > 0L })
        }
    }
}

private fun selectBestVideoFormat(
    candidates: List<NetworkFormatResource>
): NetworkFormatResource? {
    return candidates.maxWithOrNull(
        compareBy<NetworkFormatResource> { format ->
            // Prefer mp4 extension matching `-S ext:mp4`
            if (format.ext.equals("mp4", ignoreCase = true)) 1 else 0
        }.thenBy { format ->
            // Match YT-DLP codec priority (AV1 > VP9 > AVC1)
            val vcodec = format.vcodec?.lowercase() ?: ""
            when {
                vcodec.startsWith("av01") || vcodec.startsWith("av1") -> 3
                vcodec.startsWith("vp09") || vcodec.startsWith("vp9") -> 2
                vcodec.startsWith("avc1") || vcodec.startsWith("h264") -> 1
                else -> 0
            }
        }.thenBy { format ->
            format.fileSize
        }
    )
}

private fun mapAudioQualities(durationSeconds: Int): List<AudioQualityInfo> {
    return AudioQuality.entries.map { audioQuality ->
        val estimatedSizeBytes = if (durationSeconds > 0) {
            (audioQuality.kbps * 1000L * durationSeconds) / 8
        } else null

        AudioQualityInfo(audioQuality, estimatedSizeBytes)
    }
}
