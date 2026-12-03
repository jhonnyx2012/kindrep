package com.jhonnyb.recoveroo.domain.service

interface MediaAssetLocator {
    fun resolveLocalVideoPath(mediaKey: String): String?
}
