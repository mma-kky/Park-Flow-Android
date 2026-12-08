package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DriveEta
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.SystemStateScenario
import com.example.model.Vehicle
import com.example.model.VehicleType
import com.example.model.formatRupiah
import com.example.ui.components.BadgeTone
import com.example.ui.components.ParkFlowEmptyOrErrorState
import com.example.ui.components.ParkFlowInputField
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.ParkFlowSecondaryButton
import com.example.ui.components.ParkFlowTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.VehicleCardItem
import com.example.ui.theme.BorderColor
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.LightBlueSurface
import com.example.ui.theme.MainBackground
import com.example.ui.theme.PrimaryDarkBlue
import com.example.ui.theme.PrimarySkyBlue
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.launch

/**
 * SCREEN 06 — My Vehicles ("Kendaraan Saya")
 */
@Composable
fun MyVehiclesScreen(
    vehicles: List<Vehicle>,
    selectedVehicleId: String?,
    isLoading: Boolean,
    loadError: String?,
    onBack: () -> Unit,
    onSelectVehicle: (String) -> Unit,
    onAddVehicle: () -> Unit,
    onEditVehicle: (String) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onRetry: () -> Unit
) {
    var vehiclePendingDelete by remember { mutableStateOf<Vehicle?>(null) }
    val cars = vehicles.filter { it.type == VehicleType.CAR }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Mobil Saya",
                subtitle = "${cars.size} mobil terdaftar",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                if (isLoading) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (loadError != null) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(loadError, color = ErrorRedDark, style = MaterialTheme.typography.bodyMedium)
                            ParkFlowPrimaryButton(text = "Muat ulang", onClick = onRetry, modifier = Modifier.fillMaxWidth())
                        }
                    }
                } else if (cars.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        ParkFlowEmptyOrErrorState(
                            scenario = SystemStateScenario.NO_VEHICLES,
                            primaryActionText = "+ Tambah Mobil",
                            onPrimaryAction = onAddVehicle
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Pilih mobil yang akan kamu gunakan untuk parkir.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                            )
                        }
                        items(cars, key = { it.id }) { vehicle ->
                            VehicleCardItem(
                                vehicle = vehicle,
                                isSelected = vehicle.id == selectedVehicleId,
                                onClick = { onSelectVehicle(vehicle.id) },
                                onEdit = { onEditVehicle(vehicle.id) },
                                onDelete = { vehiclePendingDelete = vehicle },
                                testTag = "my_vehicle_card_${vehicle.id}"
                            )
                        }
                    }

                    Surface(
                        color = SurfaceWhite,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            ParkFlowPrimaryButton(
                                text = "+ Tambah Mobil",
                                onClick = onAddVehicle,
                                leadingIcon = Icons.Filled.Add,
                                testTag = "my_vehicles_add_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (vehiclePendingDelete != null) {
        val target = vehiclePendingDelete!!
        AlertDialog(
            onDismissRequest = { vehiclePendingDelete = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Hapus Kendaraan?",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryText
                )
            },
            text = {
                Text(
                    text = "Mobil ${target.displayName} (${target.plateNumber}) akan dihapus dari daftar kendaraanmu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteVehicle(target.id)
                        vehiclePendingDelete = null
                    }
                ) {
                    Text("Hapus", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { vehiclePendingDelete = null }) {
                    Text("Batal", color = SecondaryText)
                }
            }
        )
    }
}

/**
 * SCREEN 07 — Add / Edit Vehicle ("Tambah Mobil" / "Ubah Mobil")
 * Car-only with mandatory license plate number before parking reservation.
 */
@Composable
fun AddEditVehicleScreen(
    existingVehicle: Vehicle?,
    hourlyRates: Map<VehicleType, Int>,
    requireBeforeBooking: Boolean = false,
    onBack: () -> Unit,
    onSaveVehicle: suspend (VehicleType, String, String, String) -> Result<Boolean>
) {
    val selectedType = VehicleType.CAR
    var plateNumber by remember(existingVehicle) {
        mutableStateOf(existingVehicle?.plateNumber ?: "")
    }
    var brand by remember(existingVehicle) {
        mutableStateOf(existingVehicle?.brand ?: "")
    }
    var modelOrNickname by remember(existingVehicle) {
        mutableStateOf(existingVehicle?.modelOrNickname ?: "")
    }

    var plateError by remember { mutableStateOf<String?>(null) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        val cleanedPlate = plateNumber.trim()
        plateError = when {
            cleanedPlate.isEmpty() -> "Nomor polisi wajib diisi sebelum memesan parkir."
            cleanedPlate.length < 4 -> "Masukkan nomor polisi yang valid, misalnya B 1482 KPF."
            else -> null
        }
        if (plateError != null) return
        saveError = null
        isSaving = true
        scope.launch {
            onSaveVehicle(selectedType, cleanedPlate, brand, modelOrNickname)
                .onFailure { saveError = it.message ?: "Gagal menyimpan kendaraan." }
            isSaving = false
        }
    }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = if (existingVehicle == null) "Tambah Mobil" else "Ubah Data Mobil",
                subtitle = if (requireBeforeBooking) "Simpan mobil untuk melanjutkan pemesanan" else "Lengkapi plat dan detail mobilmu",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Park Flow currently supports car parking only.
                Surface(
                    color = LightBlueSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PrimarySkyBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = "Mobil",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "Khusus mobil",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepNavy,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tarif parkir: ${hourlyRates[selectedType]?.let(::formatRupiah) ?: "belum tersedia"} per jam",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryDarkBlue,
                            textAlign = TextAlign.Center
                        )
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
                        Text(
                            text = "Data mobil",
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepNavy,
                            textAlign = TextAlign.Center
                        )
                        ParkFlowInputField(
                            value = plateNumber,
                            onValueChange = { plateNumber = it.uppercase(); plateError = null },
                            label = "Nomor polisi *",
                            placeholder = "Contoh: B 1482 KPF",
                            leadingIcon = Icons.Filled.ConfirmationNumber,
                            errorMessage = plateError,
                            testTag = "vehicle_plate_input"
                        )
                        ParkFlowInputField(
                            value = brand,
                            onValueChange = { brand = it },
                            label = "Merek mobil (opsional)",
                            placeholder = "Contoh: Toyota, Honda, Suzuki",
                            leadingIcon = Icons.Filled.DriveEta,
                            testTag = "vehicle_brand_input"
                        )
                        ParkFlowInputField(
                            value = modelOrNickname,
                            onValueChange = { modelOrNickname = it },
                            label = "Model atau warna (opsional)",
                            placeholder = "Contoh: HR-V Putih",
                            leadingIcon = Icons.AutoMirrored.Filled.Label,
                            imeAction = ImeAction.Done,
                            onImeAction = { submit() },
                            testTag = "vehicle_model_input"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (saveError != null) {
                    Text(saveError.orEmpty(), color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                ParkFlowPrimaryButton(
                    text = if (requireBeforeBooking) "Simpan & Lanjut Pesan" else "Simpan Kendaraan",
                    onClick = { submit() },
                    isLoading = isSaving,
                    testTag = "save_vehicle_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * SCREEN 08 — Select Vehicle ("Pilih Kendaraan")
 */
@Composable
fun SelectVehicleScreen(
    vehicles: List<Vehicle>,
    selectedVehicleId: String?,
    isLoading: Boolean,
    loadError: String?,
    onBack: () -> Unit,
    onSelectVehicle: (String) -> Unit,
    onAddVehicle: () -> Unit,
    onContinue: () -> Unit,
    onRetry: () -> Unit
) {
    val cars = vehicles.filter { it.type == VehicleType.CAR }
    val activeVehicle = cars.firstOrNull { it.id == selectedVehicleId } ?: cars.firstOrNull()

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Pilih Mobil",
                subtitle = "Pilih mobil sebelum menentukan lantai",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                if (isLoading) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (loadError != null) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(loadError, color = ErrorRedDark, style = MaterialTheme.typography.bodyMedium)
                            ParkFlowPrimaryButton(text = "Muat ulang", onClick = onRetry, modifier = Modifier.fillMaxWidth())
                        }
                    }
                } else if (cars.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        ParkFlowEmptyOrErrorState(
                            scenario = SystemStateScenario.NO_VEHICLES,
                            primaryActionText = "+ Isi Nomor Plat Mobil",
                            onPrimaryAction = onAddVehicle
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Pilih mobil yang akan kamu gunakan untuk parkir.",
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                        items(cars, key = { it.id }) { vehicle ->
                            VehicleCardItem(
                                vehicle = vehicle,
                                isSelected = vehicle.id == activeVehicle?.id,
                                onClick = { onSelectVehicle(vehicle.id) },
                                testTag = "select_vehicle_item_${vehicle.id}"
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            ParkFlowSecondaryButton(
                                text = "+ Tambah Mobil",
                                onClick = onAddVehicle,
                                testTag = "select_vehicle_add_new_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Surface(
                        color = SurfaceWhite,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            if (activeVehicle != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Plat Terpilih",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SecondaryText
                                        )
                                        Text(
                                            text = "${activeVehicle.plateNumber} • Mobil",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PrimaryText
                                        )
                                    }
                                    StatusBadge(
                                        text = activeVehicle.rateFormatted,
                                        tone = BadgeTone.INFO
                                    )
                                }
                            }
                            ParkFlowPrimaryButton(
                                text = "Lanjutkan",
                                onClick = onContinue,
                                enabled = activeVehicle != null && activeVehicle.plateNumber.isNotBlank(),
                                testTag = "select_vehicle_continue_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
