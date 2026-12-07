
package com.nutricent.app.ui.screens.register

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.nutricent.app.R
import com.nutricent.app.ui.theme.*
import com.nutricent.app.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    initialEmail: String = "",
    googleSignUp: Boolean = false,
    onBack: () -> Unit,
    onRegistrationSuccess: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {

    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(initialEmail) {
        viewModel.setInitialEmail(initialEmail)
    }

    // ==========================================
    // BACKGROUND
    // ==========================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.loginBackground)
    ) {

        // Dekorasi kiri atas
        Box(
            modifier = Modifier
                .offset(x = (-48).dp, y = 75.dp)
                .size(125.dp)
                .clip(CircleShape)
                .background(colors.loginDecorationLight)
        )

        // Dekorasi kanan atas
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 35.dp, y = 150.dp)
                .size(100.dp)
                .clip(CircleShape)
                .background(colors.loginDecorationPale)
        )

        // Dekorasi kiri bawah
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-22).dp, y = (-210).dp)
                .size(58.dp)
                .rotate(-35f)
                .clip(RoundedCornerShape(50))
                .background(colors.loginDecoration)
        )

        // Dekorasi kanan bawah
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 35.dp, y = (-40).dp)
                .size(105.dp)
                .rotate(40f)
                .clip(RoundedCornerShape(50))
                .background(colors.loginDecorationBottom)
        )

        // ==========================================
        // MAIN CONTENT
        // ==========================================

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 28.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ==================================
                // HEADER
                // ==================================

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.loginDarkGreen
                        )
                    }

                    Text(
                        text = if (googleSignUp) "Complete Your Profile" else "Create Account",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // LOGO
                Image(
                    painter = painterResource(
                        id = R.drawable.logo_nutricent
                    ),
                    contentDescription = "Logo NutriCent",
                    modifier = Modifier
                        .width(190.dp)
                        .height(52.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(12.dp))

                // TITLE
                Text(
                    text = if (googleSignUp) "Almost There!" else "Join NutriCent!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.loginDarkGreen,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (googleSignUp)
                        "Lengkapi data diri untuk mulai menggunakan NutriCent."
                    else
                        "Create your account and start your healthy journey with us.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // ==================================
                // SECTION 01: ACCOUNT
                // ==================================

                RegisterSectionTitle(
                    number = "01",
                    title = "Account Information"
                )

                Spacer(modifier = Modifier.height(16.dp))

                RegisterTextField(
                    value = viewModel.fullName,
                    onValueChange = viewModel::onFullNameChange,
                    label = "Full Name",
                    keyboardType = KeyboardType.Text,
                    enabled = !viewModel.isLoading
                )

                RegisterTextField(
                    value = viewModel.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email Address",
                    keyboardType = KeyboardType.Email,
                    enabled = !googleSignUp && !viewModel.isLoading
                )

                if (!googleSignUp) {
                    RegisterTextField(
                        value = viewModel.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = "Password",
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onTogglePassword = {
                            passwordVisible = !passwordVisible
                        },
                        enabled = !viewModel.isLoading
                    )

                    RegisterTextField(
                        value = viewModel.confirmPassword,
                        onValueChange = viewModel::onConfirmPasswordChange,
                        label = "Confirm Password",
                        isPassword = true,
                        passwordVisible = confirmPasswordVisible,
                        onTogglePassword = {
                            confirmPasswordVisible = !confirmPasswordVisible
                        },
                        imeAction = ImeAction.Done,
                        enabled = !viewModel.isLoading
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ==================================
                // SECTION 02: PERSONAL PROFILE
                // ==================================

                RegisterSectionTitle(
                    number = "02",
                    title = "Personal Profile"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tell us a little about yourself to personalize your nutrition goals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                RegisterTextField(
                    value = viewModel.height,
                    onValueChange = viewModel::onHeightChange,
                    label = "Height (cm)",
                    keyboardType = KeyboardType.Decimal,
                    enabled = !viewModel.isLoading
                )

                RegisterTextField(
                    value = viewModel.currentWeight,
                    onValueChange = viewModel::onCurrentWeightChange,
                    label = "Current Weight (kg)",
                    keyboardType = KeyboardType.Decimal,
                    enabled = !viewModel.isLoading
                )

                RegisterTextField(
                    value = viewModel.targetWeight,
                    onValueChange = viewModel::onTargetWeightChange,
                    label = "Target Weight (kg)",
                    keyboardType = KeyboardType.Decimal,
                    enabled = !viewModel.isLoading
                )

                RegisterTextField(
                    value = viewModel.age,
                    onValueChange = viewModel::onAgeChange,
                    label = "Age",
                    keyboardType = KeyboardType.Number,
                    enabled = !viewModel.isLoading
                )

                RegisterDropdown(
                    label = "Sex",
                    selectedValue = viewModel.sex,
                    options = listOf(
                        "male" to "Male",
                        "female" to "Female"
                    ),
                    onSelected = viewModel::onSexChange,
                    enabled = !viewModel.isLoading
                )

                RegisterDropdown(
                    label = "Activity Level",
                    selectedValue = viewModel.activityLevel,
                    options = listOf(
                        "sedentary" to "Sedentary",
                        "light" to "Lightly Active",
                        "moderate" to "Moderately Active",
                        "active" to "Very Active"
                    ),
                    onSelected = viewModel::onActivityLevelChange,
                    enabled = !viewModel.isLoading
                )

                RegisterTextField(
                    value = viewModel.monthlyBudget,
                    onValueChange = viewModel::onMonthlyBudgetChange,
                    label = "Monthly Budget (Rp)",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    enabled = !viewModel.isLoading
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ==================================
                // ERROR MESSAGE
                // ==================================

                viewModel.errorMessage?.let { error ->

                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                // ==================================
                // SUCCESS MESSAGE
                // ==================================

                viewModel.successMessage?.let { message ->

                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ==================================
                // CREATE ACCOUNT BUTTON
                // ==================================

                Button(
                    onClick = {
                        focusManager.clearFocus()

                        viewModel.register(
                            onSuccess = onRegistrationSuccess,
                            googleSignUp = googleSignUp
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

                    if (viewModel.isLoading) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary
                        )

                    } else {

                        Text(
                            text = if (googleSignUp) "Complete Registration" else "Create Account",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ==================================
                // BACK TO LOGIN
                // ==================================

                OutlinedButton(
                    onClick = onBack,
                    enabled = !viewModel.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.loginDarkGreen
                    ),
                    border = BorderStroke(
                        1.dp,
                        colors.loginBorder
                    )
                ) {

                    Text(
                        text = "Already have an account? Log In",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}


// ==============================================
// SECTION TITLE
// ==============================================

@Composable
private fun RegisterSectionTitle(
    number: String,
    title: String
) {

    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.loginSoftGreen
        ) {

            Text(
                text = number,
                style = MaterialTheme.typography.labelLarge,
                color = colors.loginDarkGreen,
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                )
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.loginDarkGreen
        )
    }
}


// ==============================================
// REGISTER TEXT FIELD
// ==============================================

@Composable
private fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    enabled: Boolean = true
) {

    val colors = MaterialTheme.colorScheme

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,

        label = {
            Text(label)
        },

        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),

        singleLine = true,
        enabled = enabled,

        visualTransformation = if (
            isPassword && !passwordVisible
        ) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },

        trailingIcon = if (isPassword) {

            {
                IconButton(
                    onClick = {
                        onTogglePassword?.invoke()
                    }
                ) {

                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.Default.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                        tint = colors.loginDarkGreen
                    )
                }
            }

        } else {
            null
        },

        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) {
                KeyboardType.Password
            } else {
                keyboardType
            },
            imeAction = imeAction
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

            cursorColor = colors.primary,

            disabledBorderColor = colors.loginBorder,
            disabledContainerColor = colors.surface
        )
    )
}


// ==============================================
// REGISTER DROPDOWN
// ==============================================

@Composable
private fun RegisterDropdown(
    label: String,
    selectedValue: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    enabled: Boolean = true
) {

    val colors = MaterialTheme.colorScheme

    var expanded by remember {
        mutableStateOf(false)
    }

    val selectedLabel = options
        .firstOrNull {
            it.first == selectedValue
        }
        ?.second
        .orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    ) {

        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,

            label = {
                Text(label)
            },

            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Select $label",
                    tint = colors.loginDarkGreen
                )
            },

            modifier = Modifier.fillMaxWidth(),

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

                disabledBorderColor = colors.loginBorder,
                disabledContainerColor = colors.surface
            )
        )

        // Clickable overlay
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        expanded = true
                    }
            )
        }

        // Dropdown menu
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.background(colors.surface)
        ) {

            options.forEach { option ->

                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.second,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },

                    onClick = {
                        onSelected(option.first)
                        expanded = false
                    },

                    colors = MenuDefaults.itemColors(
                        textColor = colors.onSurface
                    )
                )
            }
        }
    }
}
