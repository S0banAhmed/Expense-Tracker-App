package com.example.expensetracker.ui.screens.login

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.ui.theme.*

@Composable
fun LoginScreen(
    onSignupClick : () -> Unit,
    viewModel     : LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var passVisible by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .systemBarsPadding()
    ) {
        val isWide = maxWidth > 600.dp

        if (isWide) {
            Row(Modifier.fillMaxSize()) {
                LeftBrandingPanel(Modifier.weight(0.6f))
                LoginForm(
                    modifier       = Modifier.weight(0.4f),
                    state          = state,
                    passVisible    = passVisible,
                    onPassToggle   = { passVisible = !passVisible },
                    onEmailChange  = viewModel::onEmailChange,
                    onPassChange   = viewModel::onPasswordChange,
                    onLogin        = viewModel::login,
                    onSignupClick  = onSignupClick,
                    isMobile       = false
                )
            }
        } else {
            LoginForm(
                modifier      = Modifier.fillMaxSize(),
                state         = state,
                passVisible   = passVisible,
                onPassToggle  = { passVisible = !passVisible },
                onEmailChange = viewModel::onEmailChange,
                onPassChange  = viewModel::onPasswordChange,
                onLogin       = viewModel::login,
                onSignupClick = onSignupClick,
                isMobile      = true
            )
        }
    }
}

@Composable
fun LeftBrandingPanel(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF001A0F), Color(0xFF003527), Color(0xFF0A1F14))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Green glow overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color(0x221DB954), Color(0x001DB954))
                    )
                )
        )

        // Branding card
        Box(
            modifier = Modifier
                .padding(40.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xCC0A0F0D))
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(40.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "FINANCE_CORE",
                    fontFamily  = FontFamily.Monospace,
                    fontSize    = 13.sp,
                    letterSpacing = 4.sp,
                    color       = AccentGreen,
                    fontWeight  = FontWeight.Black
                )
                Text(
                    "REDEFINING\nINSTITUTIONAL\nASSET TRACKING.",
                    fontSize    = 28.sp,
                    fontWeight  = FontWeight.ExtraBold,
                    color       = TextPrimary,
                    lineHeight  = 36.sp
                )
                Text(
                    "Real-time data synchronization with zero latency. Built for precision, security, and absolute clarity.",
                    fontSize   = 13.sp,
                    color      = TextSecondary,
                    lineHeight = 20.sp
                )
            }
        }

        // Status badge bottom-left
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
                .border(1.dp, BorderColor, RoundedCornerShape(4.dp))
                .background(Color(0xCC0A0F0D))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AccentGreen)
            )
            Text(
                "SYSTEM STATUS: OPERATIONAL",
                fontFamily    = FontFamily.Monospace,
                fontSize      = 9.sp,
                letterSpacing = 1.sp,
                color         = TextTertiary
            )
        }
    }
}

@Composable
fun LoginForm(
    modifier      : Modifier,
    state         : LoginUiState,
    passVisible   : Boolean,
    onPassToggle  : () -> Unit,
    onEmailChange : (String) -> Unit,
    onPassChange  : (String) -> Unit,
    onLogin       : () -> Unit,
    onSignupClick : () -> Unit,
    isMobile      : Boolean
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(SurfaceDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // Mobile logo
        if (isMobile) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.AccountBalance, null, tint = AccentGreen, modifier = Modifier.size(20.dp))
                Text("FINANCE_CORE", fontFamily = FontFamily.Monospace, fontSize = 13.sp, letterSpacing = 3.sp, color = AccentGreen, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(40.dp))
        } else {
            Icon(Icons.Default.AccountBalance, null, tint = AccentGreen, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(20.dp))
        }

        // Heading
        Text("Welcome Back!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text("Access your institutional dashboard and transaction nodes.", fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)
        Spacer(Modifier.height(36.dp))

        // Email
        Text("INSTITUTIONAL EMAIL", fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 2.sp, color = TextSecondary)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value         = state.email,
            onValueChange = onEmailChange,
            modifier      = Modifier.fillMaxWidth(),
            placeholder   = { Text("id@financecore.io", color = TextTertiary, fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
            leadingIcon   = { Icon(Icons.Default.Email, null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
            singleLine    = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape         = RoundedCornerShape(0.dp),
            colors        = fieldColors(),
            textStyle     = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
        )

        Spacer(Modifier.height(20.dp))

        // Password label row
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SECURITY KEY", fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 2.sp, color = TextSecondary)
            Text("Recovery?", fontSize = 12.sp, color = AccentGreen, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value               = state.password,
            onValueChange       = onPassChange,
            modifier            = Modifier.fillMaxWidth(),
            placeholder         = { Text("••••••••••••", color = TextTertiary, fontSize = 13.sp) },
            leadingIcon         = { Icon(Icons.Default.Lock, null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
            trailingIcon        = {
                IconButton(onClick = onPassToggle) {
                    Icon(if (passVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            },
            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine          = true,
            keyboardOptions     = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape               = RoundedCornerShape(0.dp),
            colors              = fieldColors(),
            textStyle           = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
        )

        // Error
        state.errorMessage?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = ExpenseRed, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(28.dp))

        // Login button — sharp corners like HTML
        Button(
            onClick  = onLogin,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape    = RoundedCornerShape(0.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("LOGIN", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, null, tint = Color.Black, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(28.dp))

        // Signup link
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("New terminal request? ", fontSize = 12.sp, color = TextSecondary)
            Text("Sign Up", fontSize = 12.sp, color = AccentGreen, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickable { onSignupClick() })
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = BorderColor)
        Spacer(Modifier.height(16.dp))

        // AES footer
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("CERTIFIED NODE", fontFamily = FontFamily.Monospace, fontSize = 9.sp, letterSpacing = 2.sp, color = TextTertiary)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(3.dp).clip(RoundedCornerShape(50)).background(TextTertiary))
            Spacer(Modifier.width(12.dp))
            Text("AES-256 ENCRYPTED", fontFamily = FontFamily.Monospace, fontSize = 9.sp, letterSpacing = 2.sp, color = TextTertiary)
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = AccentGreen,
    unfocusedBorderColor    = BorderColor,
    focusedTextColor        = TextPrimary,
    unfocusedTextColor      = TextPrimary,
    cursorColor             = AccentGreen,
    focusedContainerColor   = Surface2Dark,
    unfocusedContainerColor = Surface2Dark,
)