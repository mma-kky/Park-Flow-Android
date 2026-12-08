package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.APP_TAGLINE
import com.example.model.MALL_NAME
import com.example.ui.components.ParkFlowInputField
import com.example.ui.components.ParkFlowLogo
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.ParkFlowTextButton
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.LightBlueSurface
import com.example.ui.theme.MainBackground
import com.example.ui.theme.MidnightSapphire
import com.example.ui.theme.PrimaryDarkBlue
import com.example.ui.theme.PrimaryElectricBlue
import com.example.ui.theme.PrimarySkyBlue
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftCyanSurface
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * SCREEN 01 — Splash Screen
 */
@Composable
fun SplashScreen(
    isAuthenticated: Boolean,
    isInitializing: Boolean,
    onFinished: (Boolean) -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(isInitializing, isAuthenticated) {
        visible = true
        if (!isInitializing) {
            delay(1450L)
            onFinished(isAuthenticated)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LightBlueSurface, SurfaceWhite, SoftCyanSurface.copy(alpha = 0.35f))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(450))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f))
                ) {
                    Box(modifier = Modifier.padding(horizontal = 26.dp, vertical = 20.dp)) {
                        ParkFlowLogo(iconSize = 84.dp, fontSizeSp = 30)
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = APP_TAGLINE,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(36.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = PrimaryElectricBlue,
                    strokeWidth = 2.8.dp
                )
            }
        }

        Surface(
            color = DeepNavy,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = MALL_NAME,
                style = MaterialTheme.typography.labelMedium,
                color = SoftCyanSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }
    }
}

/**
 * SCREEN 02 — Welcome Screen
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LightBlueSurface.copy(alpha = 0.65f), SurfaceWhite, MainBackground)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(8.dp))
                ParkFlowLogo(iconSize = 54.dp, fontSizeSp = 22)
                Spacer(modifier = Modifier.height(22.dp))

                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.5.dp, CyanGlow.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_parking),
                        contentDescription = "Ilustrasi area parkir $MALL_NAME",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(246.dp)
                            .clip(RoundedCornerShape(26.dp))
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    color = DeepNavy,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = MALL_NAME,
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftCyanSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Parkir Jadi Lebih Mudah",
                    style = MaterialTheme.typography.displaySmall,
                    color = DeepNavy,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Amankan slot parkir mobilmu lebih awal tanpa perlu berputar mencari tempat kosong saat tiba di mall.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            ) {
                ParkFlowPrimaryButton(
                    text = "Mulai Sekarang",
                    onClick = onGetStarted,
                    testTag = "welcome_get_started_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                ParkFlowTextButton(
                    text = "Sudah punya akun? Masuk",
                    onClick = onNavigateToLogin,
                    testTag = "welcome_login_link"
                )
            }
        }
    }
}

/**
 * SCREEN 03 — Login
 */
@Composable
fun LoginScreen(
    onLoginAttempt: suspend (String, String) -> com.example.data.repository.AuthResult,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var credentialsError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submitLogin() {
        emailError = if (!email.trim().contains("@")) "Alamat email wajib diisi" else null
        passwordError = if (password.isBlank()) "Kata sandi wajib diisi" else null
        credentialsError = null
        if (emailError != null || passwordError != null) return

        isLoading = true
        scope.launch {
                when (val result = onLoginAttempt(email, password)) {
                is com.example.data.repository.AuthResult.Success -> {
                    isLoading = false
                    onLoginSuccess()
                }
                is com.example.data.repository.AuthResult.Error -> {
                    isLoading = false
                    credentialsError = result.message
                }
                is com.example.data.repository.AuthResult.EmailVerificationRequired -> {
                    isLoading = false
                    credentialsError = "Email belum dikonfirmasi. Periksa email Anda terlebih dahulu."
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MainBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            ParkFlowLogo(iconSize = 58.dp, fontSizeSp = 22)
            Spacer(modifier = Modifier.height(26.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Selamat Datang Kembali",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Masuk untuk memesan slot parkir dan mengelola tiket digitalmu di $MALL_NAME.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (credentialsError != null) {
                Surface(
                    color = ErrorRedSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorRedDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = credentialsError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRedDark
                        )
                    }
                }
            }

            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    ParkFlowInputField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            credentialsError = null
                        },
                        label = "Email",
                        placeholder = "nama@email.com",
                        leadingIcon = Icons.Filled.Email,
                        keyboardType = KeyboardType.Email,
                        errorMessage = emailError,
                        imeAction = ImeAction.Next,
                        testTag = "login_email_input"
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ParkFlowInputField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                            credentialsError = null
                        },
                        label = "Kata Sandi",
                        placeholder = "Masukkan kata sandi",
                        leadingIcon = Icons.Filled.Lock,
                        errorMessage = passwordError,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                        imeAction = ImeAction.Done,
                        onImeAction = { submitLogin() },
                        testTag = "login_password_input"
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    ParkFlowPrimaryButton(
                        text = "Masuk",
                        onClick = { submitLogin() },
                        isLoading = isLoading,
                        testTag = "login_submit_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
                ParkFlowTextButton(
                    text = "Daftar Sekarang",
                    onClick = onNavigateToRegister,
                    testTag = "login_register_link"
                )
            }
        }
    }
}

/**
 * SCREEN 04 — Register
 */
@Composable
fun RegisterScreen(
    onRegisterAttempt: suspend (email: String, fullName: String, username: String, phone: String, password: String) -> com.example.data.repository.AuthResult,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var registerError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submitRegister() {
        emailError = if (!email.trim().contains("@")) "Alamat email tidak valid" else null
        fullNameError = if (fullName.trim().length < 3) "Nama lengkap minimal 3 karakter" else null
        usernameError = if (username.trim().length < 4 || username.contains(" ")) "Username minimal 4 karakter tanpa spasi" else null
        phoneError = if (phone.filter { it.isDigit() }.length < 10) "Nomor HP minimal 10 digit" else null
        passwordError = if (password.length < 6) "Kata sandi minimal 6 karakter" else null
        confirmError = if (confirmPassword != password) "Konfirmasi kata sandi tidak cocok" else null
        registerError = null

        if (listOf(emailError, fullNameError, usernameError, phoneError, passwordError, confirmError).any { it != null }) {
            return
        }
        isLoading = true
        scope.launch {
            when (val result = onRegisterAttempt(email, fullName, username, phone, password)) {
                is com.example.data.repository.AuthResult.Success -> {
                    isLoading = false
                    onRegisterSuccess()
                }
                is com.example.data.repository.AuthResult.Error -> {
                    isLoading = false
                    registerError = result.message
                }
                is com.example.data.repository.AuthResult.EmailVerificationRequired -> {
                    isLoading = false
                    registerError = "Akun dibuat di Supabase. Buka tautan verifikasi yang dikirim ke " + result.email + ", lalu masuk dengan email tersebut."
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MainBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ParkFlowLogo(iconSize = 50.dp, fontSizeSp = 20)
            Spacer(modifier = Modifier.height(18.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Buat Akun Baru",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Daftar sekali untuk reservasi parkir cepat di $MALL_NAME.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (registerError != null) {
                Surface(
                    color = ErrorRedSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorRedDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = registerError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRedDark
                        )
                    }
                }
            }

            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ParkFlowInputField(
                        value = email,
                        onValueChange = { email = it; emailError = null },
                        label = "Email",
                        placeholder = "nama@email.com",
                        leadingIcon = Icons.Filled.Email,
                        keyboardType = KeyboardType.Email,
                        errorMessage = emailError,
                        testTag = "register_email_input"
                    )
                    ParkFlowInputField(
                        value = fullName,
                        onValueChange = { fullName = it; fullNameError = null },
                        label = "Nama Lengkap",
                        placeholder = "Contoh: Siti Rahmawati",
                        leadingIcon = Icons.Filled.Badge,
                        errorMessage = fullNameError,
                        testTag = "register_fullname_input"
                    )
                    ParkFlowInputField(
                        value = username,
                        onValueChange = { username = it; usernameError = null },
                        label = "Username",
                        placeholder = "Contoh: siti.rahma",
                        leadingIcon = Icons.Filled.Person,
                        errorMessage = usernameError,
                        testTag = "register_username_input"
                    )
                    ParkFlowInputField(
                        value = phone,
                        onValueChange = { phone = it; phoneError = null },
                        label = "Nomor HP",
                        placeholder = "Contoh: 081234567890",
                        leadingIcon = Icons.Filled.Phone,
                        keyboardType = KeyboardType.Phone,
                        errorMessage = phoneError,
                        testTag = "register_phone_input"
                    )
                    ParkFlowInputField(
                        value = password,
                        onValueChange = { password = it; passwordError = null },
                        label = "Kata Sandi",
                        placeholder = "Minimal 6 karakter",
                        leadingIcon = Icons.Filled.Lock,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                        errorMessage = passwordError,
                        testTag = "register_password_input"
                    )
                    ParkFlowInputField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; confirmError = null },
                        label = "Konfirmasi Kata Sandi",
                        placeholder = "Ulangi kata sandi",
                        leadingIcon = Icons.Filled.Lock,
                        isPassword = true,
                        passwordVisible = confirmVisible,
                        onTogglePasswordVisibility = { confirmVisible = !confirmVisible },
                        errorMessage = confirmError,
                        imeAction = ImeAction.Done,
                        onImeAction = { submitRegister() },
                        testTag = "register_confirm_password_input"
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ParkFlowPrimaryButton(
                        text = "Daftar",
                        onClick = { submitRegister() },
                        isLoading = isLoading,
                        testTag = "register_submit_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Sudah punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
                ParkFlowTextButton(
                    text = "Masuk",
                    onClick = onNavigateToLogin,
                    testTag = "register_login_link"
                )
            }
        }
    }
}
