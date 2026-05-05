package com.example.expensetracker.ui.screens.signup

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.ui.screens.login.fieldColors
import com.example.expensetracker.ui.theme.*

@Composable
fun SignupScreen(
    onLoginClick : () -> Unit,
    viewModel    : SignupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var passVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AccountBalance, null, tint = AccentGreen, modifier = Modifier.size(22.dp))
                Text("Finance Core", fontSize = 15.sp, letterSpacing = 1.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(32.dp))

            // Big heading
            Text("Create\nAccount", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, lineHeight = 44.sp)
            Spacer(Modifier.height(8.dp))
            Text("Join Finance Core to start tracking your expenses and savings securely.", fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)

            Spacer(Modifier.height(32.dp))

            // Full Name
            Text("Full Name", fontSize = 11.sp, color = TextSecondary, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value         = state.fullName,
                onValueChange = viewModel::onFullNameChange,
                modifier      = Modifier.fillMaxWidth(),
                placeholder   = { Text("Enter your legal name", color = TextTertiary, fontSize = 13.sp) },
                singleLine    = true,
                shape         = RoundedCornerShape(0.dp),
                colors        = fieldColors(),
                textStyle     = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp)
            )

            Spacer(Modifier.height(16.dp))

            // Email
            Text("Institutional Email", fontSize = 11.sp, color = TextSecondary, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value           = state.email,
                onValueChange   = viewModel::onEmailChange,
                modifier        = Modifier.fillMaxWidth(),
                placeholder     = { Text("name@organization.com", color = TextTertiary, fontSize = 13.sp) },
                singleLine      = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape           = RoundedCornerShape(0.dp),
                colors          = fieldColors(),
                textStyle       = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp)
            )

            Spacer(Modifier.height(16.dp))

            // Password
            Text("Security Key (Password)", fontSize = 11.sp, color = TextSecondary, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value                = state.password,
                onValueChange        = viewModel::onPasswordChange,
                modifier             = Modifier.fillMaxWidth(),
                placeholder          = { Text("••••••••••••", color = TextTertiary, fontSize = 13.sp) },
                trailingIcon         = {
                    IconButton(onClick = { passVisible = !passVisible }) {
                        Icon(if (passVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                },
                visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine           = true,
                keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape                = RoundedCornerShape(0.dp),
                colors               = fieldColors(),
                textStyle            = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp)
            )
            Spacer(Modifier.height(4.dp))
            Text("Minimum 12 characters with one special symbol.", fontSize = 10.sp, color = TextTertiary)

            Spacer(Modifier.height(24.dp))

            // Error
            state.errorMessage?.let {
                Text(it, color = ExpenseRed, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
            }

            // Signup button
            Button(
                onClick  = viewModel::signup,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape    = RoundedCornerShape(0.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = AccentGreen)
            ) {
                Text("SIGN UP", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, null, tint = Color.Black, modifier = Modifier.size(18.dp))
            }

            Spacer(Modifier.height(24.dp))

            // Login link
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Already have an account? ", fontSize = 12.sp, color = TextSecondary)
                Text("Log In", fontSize = 12.sp, color = AccentGreen, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickable { onLoginClick() })
            }

            Spacer(Modifier.height(32.dp))

            // Footer
            Text("© 2024 Finance Core Inc. High-Trust Financial Environment.", fontSize = 9.sp, color = TextTertiary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("Privacy Policy", "Terms of Service", "Regulatory Disclosures").forEach {
                    Text(it, fontSize = 9.sp, color = TextTertiary, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}