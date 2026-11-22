package com.abhiek.ezrecipes.ui.login

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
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
import androidx.compose.ui.platform.LocalResources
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
import com.abhiek.ezrecipes.data.chef.Provider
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
import com.abhiek.ezrecipes.ui.util.CheckboxRow
import com.abhiek.ezrecipes.ui.util.ErrorAlert
import com.abhiek.ezrecipes.ui.util.OAuthButton
import com.abhiek.ezrecipes.ui.util.PasskeyButton

@Composable
fun LoginForm(
    profileViewModel: ProfileViewModel,
    // For step-up authentication, only the login screen is needed
    isStepUp: Boolean = false,
    onLogin: () -> Unit = {},
    onSignup: () -> Unit = {},
    onForgotPassword: () -> Unit = {},
    onVerifyEmail: (email: String) -> Unit = {}
) {
    val username = rememberTextFieldState(profileViewModel.savedUsername ?: "")
    val password = rememberTextFieldState()
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    // Focus
    var usernameTouched by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }

    // Errors
    val usernameEmpty = username.text.isEmpty()
    val passwordEmpty = password.text.isEmpty()

    val context = LocalContext.current
    val resources = LocalResources.current

    LaunchedEffect(Unit) {
        profileViewModel.getAuthUrls()
        profileViewModel.getUsername()
    }

    LaunchedEffect(profileViewModel.savedUsername) {
        profileViewModel.savedUsername?.let { username.setTextAndPlaceCursorAtEnd(it) }
    }

    LaunchedEffect(profileViewModel.chef) {
        // Check if the user signed up, but didn't verify their email yet
        if (profileViewModel.chef?.emailVerified == false) {
            profileViewModel.sendVerificationEmail()
            onVerifyEmail(profileViewModel.chef!!.email)
        } else if (profileViewModel.chef != null && rememberMe) {
            // Autofill the username to make it easier to login in the future
            profileViewModel.saveUsername(profileViewModel.chef?.email)
        }
    }

    LaunchedEffect(profileViewModel.openLoginDialog) {
        if (isStepUp && !profileViewModel.openLoginDialog) {
            onLogin()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = stringResource(R.string.sign_in_header),
            style = MaterialTheme.typography.headlineLarge
        )
        if (isStepUp) {
            Text(
                text = stringResource(R.string.change_email_login_again),
                style = MaterialTheme.typography.titleLarge
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.sign_in_sub_header),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f, false)
                )
                TextButton(
                    onClick = {
                        onSignup()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.sign_up_header),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
        TextField(
            state = username,
            label = {
                Text(stringResource(R.string.username_field))
            },
            supportingText = {
                if (usernameTouched && usernameEmpty) {
                    Text(stringResource(R.string.field_required, "Username"))
                }
            },
            isError = usernameTouched && usernameEmpty,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .semantics {
                    contentType = ContentType.Username + ContentType.EmailAddress
                }
                .onFocusChanged {
                    if (it.isFocused) usernameTouched = true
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
                }
            },
            isError = passwordTouched && passwordEmpty,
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
                .semantics { contentType = ContentType.Password }
                .onFocusChanged {
                    if (it.isFocused) passwordTouched = true
                }
        )
        CheckboxRow(
            stringId = R.string.remember_me,
            checked = rememberMe,
            onCheckedChange = {
                rememberMe = it
            },
            modifier = Modifier.width(220.dp)
        )
        if (!isStepUp) {
            TextButton(
                onClick = {
                    onForgotPassword()
                }
            ) {
                Text(
                    text = stringResource(R.string.password_forget),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        HorizontalDivider()
        Text(
            text = stringResource(R.string.oauth_header),
            style = MaterialTheme.typography.titleLarge
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (provider in Provider.entries) {
                key(provider.name) {
                    OAuthButton(
                        provider = provider,
                        authUrl = profileViewModel.authUrls[provider],
                        profileViewModel = profileViewModel
                    )
                }
            }
        }
        PasskeyButton(
            text = stringResource(R.string.passkey_sign_in),
            enabled = username.text.isNotEmpty(),
            onClick = {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                    Toast.makeText(
                        context,
                        resources.getString(R.string.passkey_unsupported),
                        Toast.LENGTH_LONG
                    ).show()
                    return@PasskeyButton
                }

                profileViewModel.loginWithPasskey(username.text.toString())
            }
        )
        if (username.text.isEmpty()) {
            Text(
                text = stringResource(R.string.passkey_hint),
                style = MaterialTheme.typography.bodyMedium
            )
        }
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
                    profileViewModel.login(username.text.toString(), password.text.toString())
                },
                enabled = !usernameEmpty && !passwordEmpty && !profileViewModel.isLoading,
                modifier = Modifier.testTag("login_dialog_button")
            ) {
                Text(stringResource(R.string.login))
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

private data class LoginFormState(
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val showAlert: Boolean = false,
    val isStepUp: Boolean = false
)

private class LoginFormPreviewParameterProvider: PreviewParameterProvider<LoginFormState> {
    override val values = sequenceOf(
        LoginFormState(),
        LoginFormState(rememberMe = true),
        LoginFormState(isLoading = true),
        LoginFormState(showAlert = true),
        LoginFormState(isStepUp = true)
    )
}

@DevicePreviews
@DisplayPreviews
@FontPreviews
@OrientationPreviews
@Composable
private fun LoginFormPreview(
    @PreviewParameter(LoginFormPreviewParameterProvider::class) state: LoginFormState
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
    if (state.rememberMe) {
        profileViewModel.savedUsername = chefService.chef.email
    }
    profileViewModel.isLoading = state.isLoading
    profileViewModel.showAlert = state.showAlert
    val isStepUp = state.isStepUp

    EZRecipesTheme {
        Surface {
            LoginForm(profileViewModel, isStepUp)
        }
    }
}
