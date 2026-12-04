package com.jhonnyb.recoveroo.ui.screens.welcome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.welcome_accept_button
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_heading
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_point_clinician_plan
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_point_no_prescription
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_point_stop_on_pain
import com.jhonnyb.recoveroo.generated.resources.welcome_privacy_note
import com.jhonnyb.recoveroo.generated.resources.welcome_subtitle
import com.jhonnyb.recoveroo.generated.resources.welcome_title
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.ResponsiveScrollableColumn
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun WelcomeDisclaimerScreen(
    onAccept: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current

    ResponsiveScrollableColumn(
        modifier = modifier.background(palette.canvas),
        maxContentWidth = if (adaptiveLayout.useHorizontalHeroLayout) 960.dp else CompactFormMaxContentWidth,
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
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WelcomeHeroHeader(modifier = Modifier.weight(0.46f))
                Column(
                    modifier = Modifier.weight(0.54f),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    DisclaimerSummaryCard()
                    WelcomeActionFooter(onAccept = onAccept)
                }
            }
        } else {
            WelcomeHeroHeader()
            DisclaimerSummaryCard()
            WelcomeActionFooter(onAccept = onAccept)
        }
    }
}

@Composable
private fun WelcomeHeroHeader(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompanionFigure(
            pose = CompanionPose.Welcome,
            modifier = Modifier.size(width = 216.dp, height = 174.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.welcome_title),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DisclaimerSummaryCard() {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.welcome_disclaimer_heading),
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondary,
            )
            DisclaimerBulletItem(Res.string.welcome_disclaimer_point_no_prescription)
            DisclaimerBulletItem(Res.string.welcome_disclaimer_point_clinician_plan)
            DisclaimerBulletItem(Res.string.welcome_disclaimer_point_stop_on_pain)
        }
    }
}

@Composable
private fun DisclaimerBulletItem(textResource: StringResource) {
    Text(
        text = stringResource(textResource),
        style = MaterialTheme.typography.bodyMedium,
        color = LocalAppPalette.current.textPrimary,
    )
}

@Composable
private fun WelcomeActionFooter(onAccept: () -> Unit) {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onAccept,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(
                text = stringResource(Res.string.welcome_accept_button),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.welcome_privacy_note),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(widthDp = 1024, heightDp = 768)
@Composable
private fun WelcomeDisclaimerScreenPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                WelcomeDisclaimerScreen(onAccept = {})
            }
        }
    }
}
