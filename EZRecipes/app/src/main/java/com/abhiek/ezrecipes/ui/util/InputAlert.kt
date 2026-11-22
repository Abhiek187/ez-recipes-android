package com.abhiek.ezrecipes.ui.util

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abhiek.ezrecipes.R
import com.abhiek.ezrecipes.ui.previews.DevicePreviews
import com.abhiek.ezrecipes.ui.previews.DisplayPreviews
import com.abhiek.ezrecipes.ui.previews.FontPreviews
import com.abhiek.ezrecipes.ui.previews.OrientationPreviews
import com.abhiek.ezrecipes.ui.theme.EZRecipesTheme

@Composable
fun InputAlert(
    inputLabel: String,
    initialInput: String,
    onConfirm: (input: String) -> Unit,
    onDismiss: () -> Unit
) {
    val input = rememberTextFieldState(initialInput)

    val inputEmpty = input.text.isEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            TextField(
                state = input,
                label = {
                    Text(text = inputLabel)
                },
                isError = inputEmpty
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(input.text.toString())
                    onDismiss()
                },
                enabled = !inputEmpty
            ) {
                Text(
                    text = stringResource(R.string.ok_button)
                )
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text(
                    text = stringResource(R.string.cancel_button)
                )
            }
        },
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

@DevicePreviews
@DisplayPreviews
@FontPreviews
@OrientationPreviews
@Composable
private fun InputAlertPreview() {
    EZRecipesTheme {
        Surface {
            InputAlert(
                inputLabel = "Name",
                initialInput = "Atul Shah",
                onConfirm = {},
                onDismiss = {}
            )
        }
    }
}
