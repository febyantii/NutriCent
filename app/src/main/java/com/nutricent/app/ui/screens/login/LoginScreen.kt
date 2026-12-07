package com.nutricent.app.ui.screens.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutricent.app.R
import com.nutricent.app.ui.theme.NutriCentTheme
import com.nutricent.app.ui.theme.loginBackground
import com.nutricent.app.ui.theme.loginBorder
import com.nutricent.app.ui.theme.loginDarkGreen
import com.nutricent.app.ui.theme.loginDecoration
import com.nutricent.app.ui.theme.loginDecorationBottom
import com.nutricent.app.ui.theme.loginDecorationLight
import com.nutricent.app.ui.theme.loginDecorationPale
import com.nutricent.app.ui.theme.loginGreen
import com.nutricent.app.ui.theme.loginSoftGreen
import com.nutricent.app.viewmodel.AuthMode
import com.nutricent.app.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onAuthSuccess: () -> Unit,
    onGoogleAuthResult: (email: String, profileComplete: Boolean) -> Unit,
    onNavigateToRegister: (String) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.loginBackground)
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-48).dp, y = 75.dp)
                .size(125.dp)
                .clip(CircleShape)
                .background(colors.loginDecorationLight)
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 35.dp, y = 150.dp)
                .size(100.dp)
                .clip(CircleShape)
                .background(colors.loginDecorationPale)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-22).dp, y = (-210).dp)
                .size(58.dp)
                .rotate(-35f)
                .clip(RoundedCornerShape(50))
                .background(colors.loginDecoration)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 35.dp, y = (-40).dp)
                .size(105.dp)
                .rotate(40f)
                .clip(RoundedCornerShape(50))
                .background(colors.loginDecorationBottom)
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_nutricent),
                    contentDescription = "Logo NutriCent",
                    modifier = Modifier
                        .width(220.dp)
                        .height(60.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(6.dp))

                Image(
                    painter = painterResource(id = R.drawable.maskot_nutricent),
                    contentDescription = "Maskot NutriCent",
                    modifier = Modifier.size(210.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = buildAnnotatedString {
                        pushStyle(SpanStyle(color = colors.onBackground))
                        append("Happy Meals,\n")
                        pop()

                        pushStyle(SpanStyle(color = colors.tertiary))
                        append("Happy Wallet")
                        pop()
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    lineHeight = MaterialTheme.typography.headlineSmall.lineHeight
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = viewModel.email,
                    onValueChange = viewModel::onEmailChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            viewModel.onEmailFocusChange(it.isFocused)
                        },
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !viewModel.isLoading,
                    isError = viewModel.emailError != null,
                    supportingText = viewModel.emailError?.let { error ->
                        { Text(error) }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = colors.loginBorder,
                        focusedBorderColor = colors.loginGreen,
                        unfocusedContainerColor = colors.surface,
                        focusedContainerColor = colors.surface,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        focusedLabelColor = colors.loginGreen,
                        unfocusedLabelColor = colors.onSurfaceVariant,
                        cursorColor = colors.primary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.password,
                    onValueChange = viewModel::onPasswordChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            viewModel.onPasswordFocusChange(it.isFocused)
                        },
                    label = { Text("Password") },
                    singleLine = true,
                    enabled = !viewModel.isLoading,
                    isError = viewModel.passwordError != null,
                    supportingText = viewModel.passwordError?.let { error ->
                        { Text(error) }
                    },
                    visualTransformation = if (viewModel.passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            viewModel.submit(
                                mode = AuthMode.LOGIN,
                                context = context,
                                onSuccess = onAuthSuccess
                            )
                        }
                    ),
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisible) {
                            Icon(
                                imageVector = if (viewModel.passwordVisible) {
                                    Icons.Filled.Visibility // Mata kebuka saat password terlihat
                                } else {
                                    Icons.Filled.VisibilityOff // Mata ketutup saat password disembunyikan
                                },
                                contentDescription = if (viewModel.passwordVisible) {
                                    "Sembunyikan password"
                                } else {
                                    "Tampilkan password"
                                }
                            )
                        }
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = colors.loginBorder,
                        focusedBorderColor = colors.loginGreen,
                        unfocusedContainerColor = colors.surface,
                        focusedContainerColor = colors.surface,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        focusedLabelColor = colors.loginGreen,
                        unfocusedLabelColor = colors.onSurfaceVariant,
                        cursorColor = colors.primary
                    )
                )

                viewModel.authError?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                viewModel.authMessage?.let { message ->
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.submit(
                            mode = AuthMode.LOGIN,
                            context = context,
                            onSuccess = onAuthSuccess
                        )
                    },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    if (viewModel.isLoading && viewModel.activeMode == AuthMode.LOGIN) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary
                        )
                    } else {
                        Text(
                            text = "Log In",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        onNavigateToRegister(viewModel.email.trim())
                    },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.loginDarkGreen
                    ),
                    border = BorderStroke(1.dp, colors.loginBorder)
                ) {
                    Text(
                        text = "Sign Up",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = colors.loginBorder
                    )

                    Text(
                        text = "atau",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.loginDarkGreen
                    )

                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = colors.loginBorder
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.signInWithGoogle(
                            context = context,
                            onSuccess = onGoogleAuthResult
                        )
                    },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.loginSoftGreen,
                        contentColor = colors.loginDarkGreen
                    ),
                    border = null
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )

                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    NutriCentTheme {
        LoginScreen(
            onAuthSuccess = {},
            onGoogleAuthResult = { _, _ -> },
            onNavigateToRegister = {}
        )
    }
}
