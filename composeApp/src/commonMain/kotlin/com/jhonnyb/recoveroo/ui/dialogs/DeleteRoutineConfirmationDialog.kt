package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_body
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_cancel
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun DeleteRoutineConfirmationDialog(
    routineName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalAppPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        containerColor = palette.surface,
        title = {
            Text(
                text = stringResource(Res.string.routine_editor_delete_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
            )
        },
        text = {
            Text(
                text = stringResource(Res.string.routine_editor_delete_dialog_body, routineName),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.routine_editor_delete_dialog_cancel),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.secondary,
                    contentColor = palette.onPrimary,
                ),
            ) {
                Text(
                    text = stringResource(Res.string.routine_editor_delete_dialog_confirm),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        },
    )
}

@Preview
@Composable
private fun DeleteRoutineConfirmationDialogPreview() {
    AppTheme {
        DeleteRoutineConfirmationDialog(
            routineName = "Lower Back Recovery",
            onDismiss = {},
            onConfirm = {},
        )
    }
}
