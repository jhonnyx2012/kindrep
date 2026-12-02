package com.jhonnyb.kindrep.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.kindrep.ui.theme.KindrepTheme
import com.jhonnyb.kindrep.ui.theme.LocalKindrepPalette

@Composable
private fun rememberIconStroke(widthDp: Dp): Stroke {
    val density = LocalDensity.current
    return remember(density, widthDp) {
        Stroke(
            width = with(density) { widthDp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
    }
}

@Composable
internal fun PlayVectorIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val trianglePath = remember { Path() }
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val opticalOffsetX = width * 0.06f
        trianglePath.reset()
        trianglePath.moveTo(width * 0.24f + opticalOffsetX, height * 0.16f)
        trianglePath.lineTo(width * 0.84f + opticalOffsetX, height * 0.50f)
        trianglePath.lineTo(width * 0.24f + opticalOffsetX, height * 0.84f)
        trianglePath.close()
        drawPath(path = trianglePath, color = color)
    }
}

@Composable
internal fun PauseVectorIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val barWidth = width * 0.22f
        val barHeight = height * 0.64f
        val topOffset = (height - barHeight) / 2f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        drawRoundRect(
            color = color,
            topLeft = Offset(width * 0.22f, topOffset),
            size = Size(barWidth, barHeight),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(width * 0.56f, topOffset),
            size = Size(barWidth, barHeight),
            cornerRadius = radius,
        )
    }
}

@Composable
internal fun SkipTransportVectorIcon(
    isNext: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val arrowPath = remember { Path() }
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val barWidth = width * 0.12f
        val barHeight = height * 0.56f
        val barTop = (height - barHeight) / 2f
        val barRadius = CornerRadius(barWidth / 2f, barWidth / 2f)

        arrowPath.reset()
        if (isNext) {
            arrowPath.moveTo(width * 0.20f, height * 0.22f)
            arrowPath.lineTo(width * 0.66f, height * 0.50f)
            arrowPath.lineTo(width * 0.20f, height * 0.78f)
            arrowPath.close()
            drawPath(path = arrowPath, color = color)
            drawRoundRect(
                color = color,
                topLeft = Offset(width * 0.70f, barTop),
                size = Size(barWidth, barHeight),
                cornerRadius = barRadius,
            )
        } else {
            drawRoundRect(
                color = color,
                topLeft = Offset(width * 0.18f, barTop),
                size = Size(barWidth, barHeight),
                cornerRadius = barRadius,
            )
            arrowPath.moveTo(width * 0.80f, height * 0.22f)
            arrowPath.lineTo(width * 0.34f, height * 0.50f)
            arrowPath.lineTo(width * 0.80f, height * 0.78f)
            arrowPath.close()
            drawPath(path = arrowPath, color = color)
        }
    }
}

@Composable
internal fun CloseVectorIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val stroke = rememberIconStroke(2.dp)
    Canvas(modifier = modifier) {
        val inset = size.minDimension * 0.22f
        drawLine(
            color = color,
            start = Offset(inset, inset),
            end = Offset(size.width - inset, size.height - inset),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width - inset, inset),
            end = Offset(inset, size.height - inset),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
internal fun InfoVectorIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val stroke = rememberIconStroke(1.6.dp)
    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val radius = size.minDimension * 0.43f
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(centerX, size.height / 2f),
            style = stroke,
        )
        drawCircle(
            color = color,
            radius = stroke.width * 0.62f,
            center = Offset(centerX, size.height * 0.31f),
        )
        drawLine(
            color = color,
            start = Offset(centerX, size.height * 0.46f),
            end = Offset(centerX, size.height * 0.70f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
internal fun AmbientSoundVectorIcon(
    color: Color,
    isMuted: Boolean,
    modifier: Modifier = Modifier,
) {
    val stroke = rememberIconStroke(1.6.dp)
    val speakerPath = remember { Path() }
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        speakerPath.reset()
        speakerPath.moveTo(width * 0.14f, height * 0.38f)
        speakerPath.lineTo(width * 0.32f, height * 0.38f)
        speakerPath.lineTo(width * 0.54f, height * 0.20f)
        speakerPath.lineTo(width * 0.54f, height * 0.80f)
        speakerPath.lineTo(width * 0.32f, height * 0.62f)
        speakerPath.lineTo(width * 0.14f, height * 0.62f)
        speakerPath.close()
        drawPath(path = speakerPath, color = color, style = stroke)

        if (isMuted) {
            drawLine(
                color = color,
                start = Offset(width * 0.68f, height * 0.36f),
                end = Offset(width * 0.90f, height * 0.64f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(width * 0.90f, height * 0.36f),
                end = Offset(width * 0.68f, height * 0.64f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        } else {
            val innerArcSize = Size(width * 0.24f, height * 0.36f)
            drawArc(
                color = color,
                startAngle = -52f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(width * 0.56f, height * 0.32f),
                size = innerArcSize,
                style = stroke,
            )
            val outerArcSize = Size(width * 0.38f, height * 0.60f)
            drawArc(
                color = color,
                startAngle = -52f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(width * 0.55f, height * 0.20f),
                size = outerArcSize,
                style = stroke,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayerTransportIconsPreview() {
    KindrepTheme(darkTheme = true) {
        val color = LocalKindrepPalette.current.textPrimary
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CloseVectorIcon(color = color, modifier = Modifier.size(20.dp))
            AmbientSoundVectorIcon(color = color, isMuted = false, modifier = Modifier.size(20.dp))
            AmbientSoundVectorIcon(color = color, isMuted = true, modifier = Modifier.size(20.dp))
            InfoVectorIcon(color = color, modifier = Modifier.size(20.dp))
            SkipTransportVectorIcon(isNext = false, color = color, modifier = Modifier.size(28.dp))
            PlayVectorIcon(color = color, modifier = Modifier.size(32.dp))
            PauseVectorIcon(color = color, modifier = Modifier.size(32.dp))
            SkipTransportVectorIcon(isNext = true, color = color, modifier = Modifier.size(28.dp))
        }
    }
}
