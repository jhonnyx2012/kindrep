package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.service.MediaAssetLocator
import platform.Foundation.NSBundle

class AppleMediaAssetLocator : MediaAssetLocator {

    override fun resolveLocalVideoPath(mediaKey: String): String? {
        val normalizedKey = mediaKey.trim()
        if (normalizedKey.isEmpty()) return null

        val bundle = NSBundle.mainBundle
        return bundle.pathForResource(
            name = normalizedKey,
            ofType = VIDEO_EXTENSION,
            inDirectory = VIDEOS_BUNDLE_DIRECTORY,
        ) ?: bundle.pathForResource(
            name = normalizedKey,
            ofType = VIDEO_EXTENSION,
        )
    }

    private companion object {
        const val VIDEOS_BUNDLE_DIRECTORY = "videos"
        const val VIDEO_EXTENSION = "mp4"
    }
}
