package com.abhiek.ezrecipes.ui.login

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abhiek.ezrecipes.R
import com.abhiek.ezrecipes.data.chef.ChefRepository
import com.abhiek.ezrecipes.data.chef.MockChefService
import com.abhiek.ezrecipes.data.recipe.MockRecipeService
import com.abhiek.ezrecipes.data.recipe.RecipeRepository
import com.abhiek.ezrecipes.data.storage.DataStoreService
import com.abhiek.ezrecipes.ui.previews.DevicePreviews
import com.abhiek.ezrecipes.ui.previews.DisplayPreviews
import com.abhiek.ezrecipes.ui.previews.FontPreviews
import com.abhiek.ezrecipes.ui.previews.OrientationPreviews
import com.abhiek.ezrecipes.ui.profile.PasskeyManager
import com.abhiek.ezrecipes.ui.profile.ProfileViewModel
import com.abhiek.ezrecipes.ui.profile.RestoreKeyManager
import com.abhiek.ezrecipes.ui.theme.EZRecipesTheme
import com.abhiek.ezrecipes.ui.util.ErrorAlert
import com.abhiek.ezrecipes.utils.Constants

@Composable
fun SignUpForm(
    profileViewModel: ProfileViewModel,
    onLogin: () -> Unit = {},
    onVerifyEmail: (email: String) -> Unit = {}
) {
    val email = rememberTextFieldState()
    val password = rememberTextFieldState()
    val passwordConfirm = rememberTextFieldState()
    var showPassword by remember { mutableStateOf(false) }

    // Focus
    var emailTouched by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }
    var passwordConfirmTouched by remember { mutableStateOf(false) }

    // Errors
    val emailEmpty = email.text.isEmpty()
    val emailInvalid = !Patterns.EMAIL_ADDRESS.matcher(email.text).matches()
    val passwordEmpty = password.text.isEmpty()
    val passwordTooShort = password.text.length < Constants.PASSWORD_MIN_LENGTH
    val passwordsDoNotMatch = password.text != passwordConfirm.text

    LaunchedEffect(profileViewModel.chef) {
        if (profileViewModel.chef?.emailVerified == false) {
            profileViewModel.sendVerificationEmail()
            onVerifyEmail(email.text.toString())
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = stringResource(R.string.sign_up_header),
            style = MaterialTheme.typography.headlineLarge
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.sign_up_sub_header),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f, false)
            )
            TextButton(
                onClick = {
                    onLogin()
                }
            ) {
                Text(
                    text = stringResource(R.string.sign_in_header),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        TextField(
            state = email,
            label = {
                Text(stringResource(R.string.email_field))
            },
            supportingText = {
                if (emailTouched && emailEmpty) {
                    Text(stringResource(R.string.field_required, "Email"))
                } else if (emailTouched && emailInvalid) {
                    Text(stringResource(R.string.email_invalid))
                }
            },
            isError = emailTouched && (emailEmpty || emailInvalid),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .semantics {
                    contentType = ContentType.NewUsername + ContentType.EmailAddress
                }
                .onFocusChanged {
                    if (it.isFocused) emailTouched = true
                }
        )
        SecureTextField(
            state = password,
            label = {
                Text(stringResource(R.string.password_field))
            },
            trailingIcon = {
                IconButton(
                    onClick = { showPassword = !showPassword }
                ) {
                    Icon(
                        imageVector = if (showPassword) Icons.Filled.Visibility
                            else Icons.Filled.VisibilityOff,
                        contentDescription = if (showPassword) {
                            stringResource(R.string.password_hide)
                        } else {
                            stringResource(R.string.password_show)
                        }
                    )
                }
            },
            supportingText = {
                if (passwordTouched && passwordEmpty) {
                    Text(stringResource(R.string.field_required, "Password"))
                } else if (passwordTouched && passwordTooShort) {
                    Text(stringResource(R.string.password_min_length_error))
                }
            },
            isError = passwordTouched && (passwordEmpty || passwordTooShort),
            textObfuscationMode = if (showPassword) TextObfuscationMode.Visible
                else TextObfuscationMode.Hidden,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = if (showPassword) KeyboardType.PasswordVisible
                    else KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .semantics { contentType = ContentType.NewPassword }
                .onFocusChanged {
                    if (it.isFocused) passwordTouched = true
                }
        )
        SecureTextField(
            state = passwordConfirm,
            label = {
                Text(stringResource(R.string.password_confirm_field))
            },
            trailingIcon = {
                IconButton(
                    onClick = { showPassword = !showPassword }
                ) {
                    Icon(
                        imageVector = if (showPassword) Icons.Filled.Visibility
                            else Icons.Filled.VisibilityOff,
                        contentDescription = if (showPassword) {
                            stringResource(R.string.password_hide)
                        } else {
                            stringResource(R.string.password_show)
                        }
                    )
                }
            },
            supportingText = {
                if (passwordConfirmTouched && passwordsDoNotMatch) {
                    Text(stringResource(R.string.password_match))
                } else {
                    Text(stringResource(R.string.password_min_length_info))
                }
            },
            isError = passwordConfirmTouched && passwordsDoNotMatch,
            textObfuscationMode = if (showPassword) TextObfuscationMode.Visible
                else TextObfuscationMode.Hidden,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = if (showPassword) KeyboardType.PasswordVisible
                    else KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier
                .semantics { contentType = ContentType.NewPassword }
                .onFocusChanged {
                    if (it.isFocused) passwordConfirmTouched = true
                }
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.End)
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .alpha(if (profileViewModel.isLoading) 1f else 0f)
            )
            Button(
                onClick = {
                    profileViewModel.createAccount(
                        email.text.toString(),
                        password.text.toString()
                    )
                },
                enabled = !emailEmpty && !emailInvalid && !passwordEmpty && !passwordTooShort &&
                        !passwordsDoNotMatch && !profileViewModel.isLoading,
                modifier = Modifier.testTag("sign_up_button")
            ) {
                Text(stringResource(R.string.sign_up_header))
            }
        }
        if (profileViewModel.showAlert) {
            ErrorAlert(
                message = profileViewModel.recipeError?.error,
                onDismiss = {
                    profileViewModel.showAlert = false
                }
            )
        }
    }
}

private data class SignUpFormState(
    val isLoading: Boolean,
    val showAlert: Boolean
)

private class SignUpFormPreviewParameterProvider: PreviewParameterProvider<SignUpFormState> {
    override val values = sequenceOf(
        SignUpFormState(isLoading = false, showAlert = false),
        SignUpFormState(isLoading = true, showAlert = false),
        SignUpFormState(isLoading = false, showAlert = true)
    )
}

@DevicePreviews
@DisplayPreviews
@FontPreviews
@OrientationPreviews
@Composable
private fun SignUpFormPreview(
    @PreviewParameter(SignUpFormPreviewParameterProvider::class) state: SignUpFormState
) {
    val context = LocalContext.current

    val chefService = MockChefService
    val recipeService = MockRecipeService
    val profileViewModel = viewModel {
        ProfileViewModel(
            chefRepository = ChefRepository(chefService),
            recipeRepository = RecipeRepository(recipeService),
            dataStoreService = DataStoreService(context),
            passkeyManager = PasskeyManager(context),
            restoreKeyManager = RestoreKeyManager(context)
        )
    }
    profileViewModel.isLoading = state.isLoading
    profileViewModel.showAlert = state.showAlert

    EZRecipesTheme {
        Surface {
            SignUpForm(profileViewModel)
        }
    }
}
