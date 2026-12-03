package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.today_companion_all_done_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_companion_all_done_title
import com.jhonnyb.recoveroo.generated.resources.today_companion_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_companion_title
import com.jhonnyb.recoveroo.generated.resources.today_companion_title_plural
import com.jhonnyb.recoveroo.generated.resources.weekday_friday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_monday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_saturday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_sunday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_thursday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_tuesday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_wednesday_short
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val WeekDayShortLabels: List<StringResource> = listOf(
    Res.string.weekday_monday_short,
    Res.string.weekday_tuesday_short,
    Res.string.weekday_wednesday_short,
    Res.string.weekday_thursday_short,
    Res.string.weekday_friday_short,
    Res.string.weekday_saturday_short,
    Res.string.weekday_sunday_short,
)

@Composable
fun CompanionStreakCard(
    remainingSessionsToday: Int,
    isAllDoneToday: Boolean,
    weekDayStatuses: List<WeekDayStatus>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CompanionMessageRow(
                remainingSessionsToday = remainingSessionsToday,
                isAllDoneToday = isAllDoneToday,
            )
            if (weekDayStatuses.size == WeekDayShortLabels.size) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.border),
                )
                WeeklyConsistencyDotRow(weekDayStatuses = weekDayStatuses)
            }
        }
    }
}

@Composable
private fun CompanionMessageRow(
    remainingSessionsToday: Int,
    isAllDoneToday: Boolean,
) {
    val palette = LocalAppPalette.current
    val titleText = when {
        isAllDoneToday -> stringResource(Res.string.today_companion_all_done_title)
        remainingSessionsToday <= 1 -> stringResource(Res.string.today_companion_title)
        else -> stringResource(Res.string.today_companion_title_plural, remainingSessionsToday)
    }
    val subtitleText = stringResource(
        if (isAllDoneToday) {
            Res.string.today_companion_all_done_subtitle
        } else {
            Res.string.today_companion_subtitle
        },
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CompanionFigure(
            pose = CompanionPose.TodayCompanion,
            modifier = Modifier.size(width = 96.dp, height = 72.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun WeeklyConsistencyDotRow(weekDayStatuses: List<WeekDayStatus>) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        WeekDayShortLabels.forEachIndexed { index, labelRes ->
            val status = weekDayStatuses[index]
            val dotColor = when (status) {
                WeekDayStatus.COMPLETED -> palette.primary
                WeekDayStatus.TODAY -> palette.secondary
                WeekDayStatus.INCOMPLETE -> palette.border
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = palette.textMuted,
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
        }
    }
}

@Preview
@Composable
private fun CompanionStreakCardPreview() {
    AppTheme {
        CompanionStreakCard(
            remainingSessionsToday = 1,
            isAllDoneToday = false,
            weekDayStatuses = listOf(
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.TODAY,
                WeekDayStatus.INCOMPLETE,
                WeekDayStatus.INCOMPLETE,
            ),
        )
    }
}
