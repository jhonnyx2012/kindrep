package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.service.MediaAssetLocator

class FakeMediaAssetLocator(
    private val videoPathByMediaKey: Map<String, String> = emptyMap(),
) : MediaAssetLocator {
    private val queriedMediaKeys = mutableListOf<String>()

    val requestedMediaKeys: List<String>
        get() = queriedMediaKeys.toList()

    override fun resolveLocalVideoPath(mediaKey: String): String? {
        queriedMediaKeys += mediaKey
        return videoPathByMediaKey[mediaKey]
    }
}
