package com.jhonnyb.recoveroo.platform

import android.content.Context
import com.jhonnyb.recoveroo.domain.service.MediaAssetLocator

class AndroidMediaAssetLocator(
    private val context: Context,
) : MediaAssetLocator {

    private val availableVideoFileNames: Set<String> by lazy {
        runCatching {
            context.assets.list(VIDEOS_ASSET_DIRECTORY)?.toSet().orEmpty()
        }.getOrDefault(emptySet())
    }

    override fun resolveLocalVideoPath(mediaKey: String): String? {
        val normalizedKey = mediaKey.trim()
        if (normalizedKey.isEmpty()) return null

        val candidateFileName = "$normalizedKey.$VIDEO_EXTENSION"
        return if (candidateFileName in availableVideoFileNames) {
            "asset:///$VIDEOS_ASSET_DIRECTORY/$candidateFileName"
        } else {
            null
        }
    }

    private companion object {
        const val VIDEOS_ASSET_DIRECTORY = "videos"
        const val VIDEO_EXTENSION = "mp4"
    }
}
