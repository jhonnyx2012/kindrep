package com.jhonnyb.kindrep.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.UIKitView
import com.jhonnyb.kindrep.ui.theme.LocalKindrepPalette
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import platform.AVFoundation.AVLayerVideoGravityResizeAspect
import platform.AVFoundation.AVPlayerActionAtItemEndNone
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.AVPlayerLooper
import platform.AVFoundation.AVQueuePlayer
import platform.AVFoundation.muted
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSURL
import platform.UIKit.UIColor
import platform.UIKit.UIView

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun LoopingExerciseVideo(
    videoPath: String,
    isPlaying: Boolean,
    modifier: Modifier,
) {
    if (LocalInspectionMode.current) {
        Box(modifier = modifier.background(LocalKindrepPalette.current.surfaceVariant))
        return
    }

    val playerSession = remember(videoPath) {
        val queuePlayer = AVQueuePlayer().apply {
            muted = true
            actionAtItemEnd = AVPlayerActionAtItemEndNone
        }
        val fileUrl = NSURL.fileURLWithPath(videoPath)
        val templateItem = AVPlayerItem(uRL = fileUrl)
        val looper = AVPlayerLooper.playerLooperWithPlayer(
            player = queuePlayer,
            templateItem = templateItem,
        )
        AppleLoopingVideoSession(queuePlayer = queuePlayer, playerLooper = looper)
    }

    LaunchedEffect(playerSession, isPlaying) {
        if (isPlaying) {
            playerSession.queuePlayer.play()
        } else {
            playerSession.queuePlayer.pause()
        }
    }

    DisposableEffect(playerSession) {
        onDispose {
            playerSession.release()
        }
    }

    UIKitView(
        factory = {
            PlayerLayerContainerView(player = playerSession.queuePlayer)
        },
        update = { containerView ->
            containerView.attachPlayer(playerSession.queuePlayer)
        },
        onRelease = { containerView ->
            containerView.attachPlayer(null)
        },
        modifier = modifier,
    )
}

private class AppleLoopingVideoSession(
    val queuePlayer: AVQueuePlayer,
    private val playerLooper: AVPlayerLooper,
) {
    fun release() {
        queuePlayer.pause()
        playerLooper.disableLooping()
        queuePlayer.removeAllItems()
    }
}

@OptIn(ExperimentalForeignApi::class)
private class PlayerLayerContainerView(
    player: AVQueuePlayer,
) : UIView(frame = CGRectZero.readValue()) {

    private val playerLayer = AVPlayerLayer.playerLayerWithPlayer(player).apply {
        videoGravity = AVLayerVideoGravityResizeAspect
    }

    init {
        backgroundColor = UIColor.clearColor
        clipsToBounds = true
        layer.addSublayer(playerLayer)
    }

    fun attachPlayer(player: AVQueuePlayer?) {
        playerLayer.player = player
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        playerLayer.frame = bounds
    }
}
