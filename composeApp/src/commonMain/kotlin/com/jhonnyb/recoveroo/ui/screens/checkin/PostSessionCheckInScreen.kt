package com.jhonnyb.recoveroo.ui.screens.checkin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.check_in_back_to_today
import com.jhonnyb.recoveroo.generated.resources.check_in_subtitle
import com.jhonnyb.recoveroo.generated.resources.check_in_title
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.ResponsiveScrollableColumn
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

@Composable
fun PostSessionCheckInScreen(
    routineName: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current

    ResponsiveScrollableColumn(
        modifier = modifier.background(palette.canvas),
        maxContentWidth = if (adaptiveLayout.useHorizontalHeroLayout) 840.dp else CompactFormMaxContentWidth,
        applySafeDrawingInsets = true,
        contentPadding = PaddingValues(
            horizontal = adaptiveLayout.horizontalScreenPadding,
            vertical = adaptiveLayout.verticalScreenPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (adaptiveLayout.useHorizontalHeroLayout) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CheckInCelebrationHeader(
                    routineName = routineName,
                    modifier = Modifier.weight(0.55f),
                )
                CheckInPrimaryButton(
                    onClick = onDone,
                    modifier = Modifier.weight(0.45f),
                )
            }
        } else {
            CheckInCelebrationHeader(routineName = routineName)
            CheckInPrimaryButton(onClick = onDone)
        }
    }
}

@Composable
private fun CheckInCelebrationHeader(
    routineName: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompanionFigure(
            pose = CompanionPose.Celebration,
            modifier = Modifier.size(width = 216.dp, height = 174.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.check_in_title),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.check_in_subtitle, routineName),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CheckInPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        Text(
            text = stringResource(Res.string.check_in_back_to_today),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Preview(widthDp = 1024, heightDp = 768)
@Composable
private fun PostSessionCheckInScreenPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                PostSessionCheckInScreen(
                    routineName = RoutineOverview.sampleLowerBackRecovery().name,
                    onDone = {},
                )
            }
        }
    }
}
