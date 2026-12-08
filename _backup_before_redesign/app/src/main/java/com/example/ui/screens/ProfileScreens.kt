package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.APP_TAGLINE
import com.example.model.MALL_NAME
import com.example.model.SystemStateScenario
import com.example.model.UserProfile
import com.example.ui.components.ParkFlowEmptyOrErrorState
import com.example.ui.components.ParkFlowInputField
import com.example.ui.components.ParkFlowLogo
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.ParkFlowSecondaryButton
import com.example.ui.components.ParkFlowTextButton
import com.example.ui.components.ParkFlowTopBar
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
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
import com.example.viewmodel.ParkFlowUiState
import kotlinx.coroutines.launch

/**
 * SCREEN 19 — Profile ("Profil")
 */
@Composable
fun ProfileScreen(
    uiState: ParkFlowUiState,
    onUpdateAvatar: (String?) -> Unit,
    onEditProfile: () -> Unit,
    onChangeEmail: () -> Unit,
    onMyVehicles: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val user = uiState.user
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateAvatar(uri.toString())
        }
    }

    fun launchPhotoPicker() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Profil",
                subtitle = uiState.locationName.ifBlank { "Park Flow" }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Profile Identity Header with Sapphire Gradient & Avatar Picker
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(DeepNavy, MidnightSapphire, PrimaryElectricBlue)
                                    )
                                )
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                fullName = user.fullName,
                                avatarUri = user.avatarUri,
                                size = 68.dp,
                                showCameraBadge = true,
                                onClick = { launchPhotoPicker() },
                                modifier = Modifier.testTag("profile_avatar_picker")
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = "@${user.username}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftCyanSurface
                                )
                                Text(
                                    text = user.phoneNumber,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightBlueSurface.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightBlueSurface.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Structured Settings List
                item {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            ProfileSettingsRow(
                                icon = Icons.Filled.PhotoCamera,
                                title = if (user.avatarUri == null) "Pasang Foto Profil" else "Ganti Foto Profil",
                                subtitle = "Pilih foto langsung dari galeri perangkat",
                                onClick = { launchPhotoPicker() },
                                testTag = "profile_photo_row"
                            )
                            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileSettingsRow(
                                icon = Icons.Filled.Edit,
                                title = "Edit Profil",
                                subtitle = "Perbarui nama dan nomor HP",
                                onClick = onEditProfile,
                                testTag = "profile_edit_row"
                            )
                            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileSettingsRow(
                                icon = Icons.Filled.Email,
                                title = "Ubah Email",
                                subtitle = user.email.ifBlank { "Email akun Supabase" },
                                onClick = onChangeEmail,
                                testTag = "profile_change_email_row"
                            )
                            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileSettingsRow(
                                icon = Icons.Filled.DirectionsCar,
                                title = "Kendaraan Saya",
                                subtitle = "${uiState.vehicles.size} kendaraan terdaftar",
                                onClick = onMyVehicles,
                                testTag = "profile_vehicles_row"
                            )
                            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileSettingsRow(
                                icon = Icons.Filled.Lock,
                                title = "Ubah Kata Sandi",
                                subtitle = "Keamanan akun Park Flow",
                                onClick = onChangePassword,
                                testTag = "profile_password_row"
                            )
                            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileSettingsRow(
                                icon = Icons.Filled.Info,
                                title = "Tentang Park Flow",
                                subtitle = "Versi 1.0 • ${uiState.locationName.ifBlank { "Park Flow" }}",
                                onClick = { showAboutDialog = true },
                                testTag = "profile_about_row"
                            )
                        }
                    }
                }

                // Logout Row
                item {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showLogoutDialog = true }
                            .testTag("profile_logout_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = ErrorRedDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Keluar",
                                style = MaterialTheme.typography.titleSmall,
                                color = ErrorRedDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ParkFlowLogo(iconSize = 52.dp, fontSizeSp = 22)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = APP_TAGLINE,
                        style = MaterialTheme.typography.titleSmall,
                        color = PrimaryDarkBlue,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Aplikasi reservasi parkir Park Flow. Lokasi dan tarif ditampilkan dari database yang terhubung.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                ParkFlowTextButton(
                    text = "Tutup",
                    onClick = { showAboutDialog = false },
                    textStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Keluar dari Akun?", style = MaterialTheme.typography.titleLarge, color = PrimaryText)
            },
            text = {
                Text(
                    "Kamu perlu masuk kembali untuk mengakses reservasi dan tiket parkirmu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Keluar", color = ErrorRedDark, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = SecondaryText)
                }
            }
        )
    }
}

@Composable
private fun ProfileSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LightBlueSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryDarkBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = PrimaryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SecondaryText
        )
    }
}

/**
 * SCREEN 20 — Edit Profile ("Edit Profil")
 */
@Composable
fun EditProfileScreen(
    user: UserProfile,
    onBack: () -> Unit,
    onUpdateAvatar: (String?) -> Unit,
    onSave: suspend (fullName: String, phone: String) -> Result<Boolean>
) {
    var fullName by remember(user) { mutableStateOf(user.fullName) }
    var phone by remember(user) { mutableStateOf(user.phoneNumber) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateAvatar(uri.toString())
        }
    }

    fun submit() {
        nameError = if (fullName.trim().length < 3) "Nama lengkap minimal 3 karakter" else null
        phoneError = if (phone.filter { it.isDigit() }.length < 10) "Nomor HP minimal 10 digit" else null
        if (nameError != null || phoneError != null) return
        saveError = null
        isSaving = true
        scope.launch {
            onSave(fullName, phone)
                .onFailure { saveError = it.message ?: "Gagal memperbarui profil di Supabase." }
            isSaving = false
        }
    }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Edit Profil",
                subtitle = "Perbarui informasi & foto profil",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatar(
                            fullName = user.fullName,
                            avatarUri = user.avatarUri,
                            size = 86.dp,
                            showCameraBadge = true,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("edit_profile_avatar_picker")
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ParkFlowTextButton(
                                text = if (user.avatarUri == null) "Pilih Foto Profil" else "Ganti Foto",
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                testTag = "edit_profile_pick_photo_button"
                            )
                            if (user.avatarUri != null) {
                                TextButton(
                                    onClick = { onUpdateAvatar(null) },
                                    modifier = Modifier.testTag("edit_profile_remove_photo_button")
                                ) {
                                    Text(
                                        text = "Hapus Foto",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ErrorRedDark
                                    )
                                }
                            }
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
                            value = fullName,
                            onValueChange = { fullName = it; nameError = null },
                            label = "Nama Lengkap",
                            placeholder = "Masukkan nama lengkap",
                            leadingIcon = Icons.Filled.Badge,
                            errorMessage = nameError,
                            testTag = "edit_profile_name_input"
                        )
                        ParkFlowInputField(
                            value = user.username,
                            onValueChange = {},
                            label = "Username",
                            placeholder = "Username akun",
                            leadingIcon = Icons.Filled.Person,
                            enabled = false,
                            readOnly = true,
                            testTag = "edit_profile_username_input"
                        )
                        ParkFlowInputField(
                            value = phone,
                            onValueChange = { phone = it; phoneError = null },
                            label = "Nomor HP",
                            placeholder = "Masukkan nomor HP",
                            leadingIcon = Icons.Filled.Phone,
                            keyboardType = KeyboardType.Phone,
                            errorMessage = phoneError,
                            imeAction = ImeAction.Done,
                            onImeAction = { submit() },
                            testTag = "edit_profile_phone_input"
                        )
                    }
                }

                if (saveError != null) {
                    Text(saveError.orEmpty(), color = ErrorRedDark, style = MaterialTheme.typography.bodySmall)
                }
                ParkFlowPrimaryButton(
                    text = "Simpan Perubahan",
                    onClick = { submit() },
                    isLoading = isSaving,
                    testTag = "edit_profile_save_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** SCREEN 20A — Change the account email through Supabase Auth. */
@Composable
fun ChangeEmailScreen(
    currentEmail: String,
    onBack: () -> Unit,
    onSave: suspend (email: String) -> Result<UserProfile>
) {
    var email by remember(currentEmail) { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        val normalizedEmail = email.trim()
        emailError = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            "Masukkan alamat email yang valid"
        } else null
        if (emailError != null) return

        message = null
        isSaving = true
        scope.launch {
            onSave(normalizedEmail)
                .onSuccess { profile ->
                    messageIsError = false
                    message = if (profile.email.equals(normalizedEmail, ignoreCase = true)) {
                        "Email akun berhasil diperbarui melalui Supabase Auth."
                    } else {
                        "Permintaan diterima. Jika verifikasi diaktifkan, buka tautan dari Supabase; email profil berubah setelah dikonfirmasi."
                    }
                }
                .onFailure {
                    messageIsError = true
                    message = it.message ?: "Gagal mengubah email melalui Supabase Auth."
                }
            isSaving = false
        }
    }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Ubah Email",
                subtitle = "Kelola email akun melalui Supabase Auth",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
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
                        Text("Email saat ini", style = MaterialTheme.typography.labelMedium, color = SecondaryText)
                        Text(
                            text = currentEmail.ifBlank { "Belum tercatat" },
                            style = MaterialTheme.typography.bodyLarge,
                            color = PrimaryText
                        )
                        ParkFlowInputField(
                            value = email,
                            onValueChange = { email = it; emailError = null; message = null },
                            label = "Email Baru",
                            placeholder = "nama@email.com",
                            leadingIcon = Icons.Filled.Email,
                            keyboardType = KeyboardType.Email,
                            errorMessage = emailError,
                            imeAction = ImeAction.Done,
                            onImeAction = { submit() },
                            testTag = "change_email_input"
                        )
                    }
                }

                Text(
                    text = "Supabase mungkin meminta konfirmasi sebelum email baru aktif. Pastikan kamu dapat membuka inbox email baru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                if (message != null) {
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (messageIsError) ErrorRedDark else PrimaryDarkBlue,
                        modifier = Modifier.testTag("change_email_result")
                    )
                }
                ParkFlowPrimaryButton(
                    text = "Ubah Email",
                    onClick = { submit() },
                    isLoading = isSaving,
                    testTag = "change_email_submit_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * SCREEN 21 — Change password through the authenticated Supabase session.
 */
@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onChangePassword: suspend (newPass: String) -> Result<Boolean>,
    onSuccessDone: () -> Unit
) {
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var newError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        newError = if (newPass.length < 6) "Kata sandi baru minimal 6 karakter" else null
        confirmError = if (confirmPass != newPass) "Konfirmasi kata sandi tidak cocok" else null
        saveError = null
        if (newError != null || confirmError != null) return
        isSaving = true
        scope.launch {
            onChangePassword(newPass).fold(
                onSuccess = { onSuccessDone() },
                onFailure = { saveError = it.message ?: "Gagal mengubah kata sandi di Supabase." }
            )
            isSaving = false
        }
    }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Ubah Kata Sandi",
                subtitle = "Lindungi akun Park Flow milikmu",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()).navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ParkFlowInputField(
                            value = newPass,
                            onValueChange = { newPass = it; newError = null },
                            label = "Kata Sandi Baru",
                            placeholder = "Minimal 6 karakter",
                            leadingIcon = Icons.Filled.Lock,
                            isPassword = true,
                            passwordVisible = showNew,
                            onTogglePasswordVisibility = { showNew = !showNew },
                            errorMessage = newError,
                            testTag = "change_pass_new_input"
                        )
                        ParkFlowInputField(
                            value = confirmPass,
                            onValueChange = { confirmPass = it; confirmError = null },
                            label = "Konfirmasi Kata Sandi Baru",
                            placeholder = "Ulangi kata sandi baru",
                            leadingIcon = Icons.Filled.Lock,
                            isPassword = true,
                            passwordVisible = showConfirm,
                            onTogglePasswordVisibility = { showConfirm = !showConfirm },
                            errorMessage = confirmError,
                            imeAction = ImeAction.Done,
                            onImeAction = { submit() },
                            testTag = "change_pass_confirm_input"
                        )
                    }
                }
                if (saveError != null) Text(saveError.orEmpty(), color = ErrorRedDark, style = MaterialTheme.typography.bodySmall)
                ParkFlowPrimaryButton(
                    text = "Ubah Kata Sandi",
                    onClick = { submit() },
                    isLoading = isSaving,
                    testTag = "change_pass_submit_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
