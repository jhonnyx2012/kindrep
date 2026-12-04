package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppNavigationRail(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    railWidth: Dp = 88.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        modifier = modifier.fillMaxHeight(),
        color = palette.surface,
        tonalElevation = 0.dp,
    ) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Start + WindowInsetsSides.Vertical,
                        ),
                    )
                    .width(railWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationRailItemPill(
                        destination = destination,
                        isSelected = destination == selectedDestination,
                        onSelect = { onSelectDestination(destination) },
                    )
                }
            }
            NavigationRailEndBorder(borderColor = palette.border)
        }
    }
}

@Composable
private fun NavigationRailItemPill(
    destination: TopLevelDestination,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val pillBackgroundColor = if (isSelected) palette.primary else Color.Transparent
    val contentColor = if (isSelected) palette.onPrimary else palette.textMuted

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(pillBackgroundColor)
            .clickable(onClick = onSelect)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        DestinationVectorIcon(
            destination = destination,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = stringResource(destination.labelResource),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NavigationRailEndBorder(borderColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(1.dp)
            .background(borderColor),
    )
}

@Preview(widthDp = 120, heightDp = 640)
@Composable
private fun AppNavigationRailPreview() {
    AppTheme {
        AppNavigationRail(
            selectedDestination = TopLevelDestination.TODAY,
            onSelectDestination = {},
        )
    }
}
