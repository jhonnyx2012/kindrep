package com.jhonnyb.kindrep.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun LoopingExerciseVideo(
    videoPath: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
)
