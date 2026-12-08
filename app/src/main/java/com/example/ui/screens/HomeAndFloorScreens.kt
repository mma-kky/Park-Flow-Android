package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActiveBooking
import com.example.model.BookingStatus
import com.example.model.FloorId
import com.example.model.FloorSummary
import com.example.model.MALL_NAME
import com.example.model.SystemStateScenario
import com.example.model.Vehicle
import com.example.model.VehicleType
import com.example.model.formatDurationHhMmSs
import com.example.model.formatRupiah
import com.example.model.formatTimerMmSs
import com.example.ui.components.BadgeTone
import com.example.ui.components.FloorSelectionCard
import com.example.ui.components.ParkFlowEmptyOrErrorState
import com.example.ui.components.ParkFlowLogo
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.ParkFlowTextButton
import com.example.ui.components.ParkFlowTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.VehicleTypeIconBadge
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LightBlueSurface
import com.example.ui.theme.MainBackground
import com.example.ui.theme.MidnightSapphire
import com.example.ui.theme.ParkFlowTextStyles
import com.example.ui.theme.PrimaryDarkBlue
import com.example.ui.theme.PrimaryElectricBlue
import com.example.ui.theme.PrimarySkyBlue
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftCyanSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.ParkFlowUiState

/**
 * SCREEN 05 — Home Dashboard ("Beranda")
 */
@Composable
fun HomeScreen(
    uiState: ParkFlowUiState,
    onBookParkingClick: () -> Unit,
    onOpenTicketClick: () -> Unit,
    onOpenActiveParkingClick: () -> Unit,
    onChangeVehicleClick: () -> Unit,
    onAddVehicleClick: () -> Unit,
    onFloorDirectClick: (FloorId) -> Unit,
    onProfileAvatarClick: () -> Unit,
    onRetryNetwork: () -> Unit
) {
    val selectedVehicle = uiState.selectedVehicle?.takeIf { it.type == VehicleType.CAR }
    val activeBooking = uiState.activeBooking

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MainBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        if (!uiState.isNetworkAvailable) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .widthIn(max = 600.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        uiState.dataError ?: "Gagal memuat data dari Supabase.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryText
                    )
                    ParkFlowPrimaryButton(text = "Muat ulang", onClick = onRetryNetwork)
                }
            }
            return@Box
        }

        if (uiState.isLoadingSkeleton) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(20.dp)
            ) {
                item {
                    ParkFlowEmptyOrErrorState(scenario = SystemStateScenario.LOADING)
                }
            }
            return@Box
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Atmospheric Sapphire-to-Azure Header + Overlapping Hero Card
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepNavy, MidnightSapphire, PrimaryElectricBlue)
                                )
                            )
                            .statusBarsPadding()
                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 78.dp)
                    ) {
                        // Subtle atmospheric orb decoration
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 32.dp, y = (-26).dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.16f))
                        )
                        HomeTopHeader(
                            fullName = uiState.user.fullName,
                            mallName = uiState.locationName.ifBlank { "Park Flow" },
                            isMallOpen = uiState.isMallParkingOpen,
                            onAvatarClick = onProfileAvatarClick
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 168.dp)
                    ) {
                        if (!uiState.isMallParkingOpen) {
                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(22.dp),
                                shadowElevation = 8.dp,
                                border = BorderStroke(1.dp, BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ParkFlowEmptyOrErrorState(
                                    scenario = SystemStateScenario.MALL_CLOSED
                                )
                            }
                        } else if (activeBooking != null) {
                            ActiveBookingHomeCard(
                                booking = activeBooking,
                                onOpenTicket = onOpenTicketClick,
                                onOpenActiveParking = onOpenActiveParkingClick
                            )
                        } else {
                            HomeHeroPanel(
                                hasVehicle = selectedVehicle != null,
                                locationName = uiState.locationName,
                                onBookClick = onBookParkingClick
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }

            // Compact Selected Vehicle Card
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "Mobil Aktif",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    )
                    SelectedVehicleCompactCard(
                        vehicle = selectedVehicle,
                        onChangeVehicle = onChangeVehicleClick,
                        onAddVehicle = onAddVehicleClick
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }

            // Concise Floor Availability Overview
            item {
                val activeType = selectedVehicle?.type ?: VehicleType.CAR
                val activeFloors = uiState.catalog?.activeFloors.orEmpty().sortedBy { it.ordinal }

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tempat parkir tersedia",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = selectedVehicle?.rateFormatted ?: "Tambahkan mobil untuk melihat tarif",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )

                    activeFloors.forEach { floor ->
                        HomeFloorAvailabilityRow(
                            summary = uiState.floorSummary(floor, activeType),
                            enabled = uiState.isMallParkingOpen && activeBooking == null,
                            blockedByActiveBooking = activeBooking != null,
                            onClick = { onFloorDirectClick(floor) },
                            testTag = "home_floor_${floor.code.lowercase()}_card"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    fullName: String,
    mallName: String,
    isMallOpen: Boolean,
    onAvatarClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("home_parkflow_logo")
                ) {
                    ParkFlowLogo(
                        iconSize = 20.dp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = SurfaceWhite.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = mallName,
                            style = MaterialTheme.typography.labelSmall,
                            color = SurfaceWhite,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(
                    text = if (isMallOpen) "Buka" else "Tutup",
                    tone = if (isMallOpen) BadgeTone.SUCCESS else BadgeTone.ERROR,
                    leadingDot = true
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Halo, $fullName",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftCyanSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Parkir lebih mudah hari ini.",
                style = MaterialTheme.typography.headlineMedium,
                color = SurfaceWhite
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        UserAvatar(
            fullName = fullName,
            size = 52.dp,
            onClick = onAvatarClick,
            modifier = Modifier.testTag("home_profile_avatar")
        )
    }
}

@Composable
private fun HomeHeroPanel(
    hasVehicle: Boolean,
    locationName: String,
    onBookClick: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_hero_parking),
                    contentDescription = "Ilustrasi denah parkir " + locationName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DeepNavy.copy(alpha = 0.65f))
                            )
                        )
                )
                Surface(
                    color = DeepNavy.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Pesan Slot Dulu • Bayar di Akhir",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftCyanSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Pesan Slot Sebelum Tiba",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pilih lantai dan slot yang tersedia. Bayar tunai kepada petugas saat keluar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                ParkFlowPrimaryButton(
                    text = if (hasVehicle) "Pesan Parkir" else "Isi Plat & Pesan Parkir",
                    onClick = onBookClick,
                    leadingIcon = Icons.Filled.LocalParking,
                    testTag = "home_book_parking_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ActiveBookingHomeCard(
    booking: ActiveBooking,
    onOpenTicket: () -> Unit,
    onOpenActiveParking: () -> Unit
) {
    val isParked = booking.status == BookingStatus.PARKED
    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepNavy, MidnightSapphire)
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (isParked) "Sedang Parkir" else "Reservasi Aktif",
                    tone = if (isParked) BadgeTone.SUCCESS else BadgeTone.WARNING,
                    leadingDot = true
                )
                Text(
                    text = booking.bookingCode,
                    style = ParkFlowTextStyles.technicalValue,
                    color = SoftCyanSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${booking.floor.title} • Slot ${booking.slotId}",
                        style = MaterialTheme.typography.titleLarge,
                        color = SurfaceWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${booking.vehicle.displayName} (${booking.vehicle.plateNumber})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LightBlueSurface.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusBadge(
                        text = booking.paymentMethod.badgeLabel,
                        tone = BadgeTone.INFO
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isParked) "Durasi" else "Batas Tiba",
                        style = MaterialTheme.typography.labelSmall,
                        color = LightBlueSurface.copy(alpha = 0.78f)
                    )
                    Text(
                        text = if (isParked) {
                            formatDurationHhMmSs(booking.parkingDurationSeconds)
                        } else {
                            formatTimerMmSs(booking.remainingArrivalSeconds)
                        },
                        style = ParkFlowTextStyles.timerCompact,
                        color = if (isParked) SuccessGreen else CyanGlow
                    )
                }
            }

            if (isParked) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Estimasi biaya saat ini: ${formatRupiah(booking.estimatedCost)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftCyanSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isParked) {
                    "Selesaikan sesi parkir ini sebelum memesan lagi."
                } else {
                    "Satu tiket aktif per akun. Batalkan tiket ini atau tunggu reservasi berakhir untuk memesan lagi."
                },
                style = MaterialTheme.typography.bodySmall,
                color = SoftCyanSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            ParkFlowPrimaryButton(
                text = if (isParked) "Lihat Parkir Aktif" else "Lihat Tiket Digital",
                onClick = if (isParked) onOpenActiveParking else onOpenTicket,
                leadingIcon = if (isParked) Icons.Filled.Timer else Icons.Filled.ConfirmationNumber,
                testTag = "home_active_shortcut_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SelectedVehicleCompactCard(
    vehicle: Vehicle?,
    onChangeVehicle: () -> Unit,
    onAddVehicle: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderColor),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (vehicle == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAddVehicle)
                    .padding(16.dp)
                    .testTag("home_add_vehicle_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PrimaryElectricBlue, CyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = SurfaceWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Tambah Nomor Plat Mobil",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                        Text(
                            text = "Wajib isi nomor plat mobil sebelum memesan slot",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Tambah",
                    tint = PrimaryElectricBlue
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VehicleTypeIconBadge(type = vehicle.type, selected = true, size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vehicle.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = DeepNavy,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = vehicle.plateNumber,
                                style = ParkFlowTextStyles.plateNumber,
                                color = SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = vehicle.type.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
                ParkFlowTextButton(
                    text = "Ganti",
                    onClick = onChangeVehicle,
                    leadingIcon = Icons.Filled.SwapHoriz,
                    testTag = "home_change_vehicle_button"
                )
            }
        }
    }
}

@Composable
private fun HomeFloorAvailabilityRow(
    summary: FloorSummary,
    enabled: Boolean,
    blockedByActiveBooking: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val unavailable = !enabled || summary.isClosed || summary.availableSlots == 0
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (unavailable) BorderColor else PrimarySkyBlue.copy(alpha = 0.3f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled && !summary.isClosed, onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (unavailable) {
                                    Brush.linearGradient(listOf(BorderColor, BorderColor))
                                } else {
                                    Brush.linearGradient(listOf(PrimaryElectricBlue, CyanAccent))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = summary.floor.code,
                            style = ParkFlowTextStyles.technicalValue,
                            color = if (unavailable) SecondaryText else SurfaceWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = summary.floor.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                        Text(
                            text = when {
                                blockedByActiveBooking -> "Selesaikan tiket aktif sebelum memesan lagi"
                                summary.isClosed -> "Ditutup sementara"
                                else -> "${summary.availableSlots} slot tersedia dari ${summary.totalSlots}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Buka denah ${summary.floor.code}",
                    tint = if (unavailable) SecondaryText else PrimaryElectricBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { summary.occupancyFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = when {
                    unavailable -> SecondaryText
                    summary.availableSlots <= 5 -> WarningAmber
                    else -> PrimaryElectricBlue
                },
                trackColor = LightBlueSurface
            )
        }
    }
}

/**
 * SCREEN 09 — Select Parking Floor ("Pilih Lantai Parkir")
 */
@Composable
fun SelectFloorScreen(
    uiState: ParkFlowUiState,
    onBack: () -> Unit,
    onSelectFloor: (FloorId) -> Unit,
    onContinueToLayout: () -> Unit
) {
    val vehicle = uiState.selectedVehicle
    val vehicleType = vehicle?.type ?: VehicleType.CAR
    val activeFloors = uiState.catalog?.activeFloors.orEmpty().sortedBy { it.ordinal }
    val selectedFloor = uiState.selectedFloor.takeIf { it in activeFloors } ?: activeFloors.firstOrNull()
    val selectedSummary = selectedFloor?.let { uiState.floorSummary(it, vehicleType) }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Pilih Lantai Parkir",
                subtitle = uiState.locationName.ifBlank { "Park Flow" },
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
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (vehicle != null) {
                        item {
                            Surface(
                                color = LightBlueSurface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        VehicleTypeIconBadge(type = vehicle.type, selected = true, size = 40.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "${vehicle.displayName} (${vehicle.plateNumber})",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = DeepNavy
                                            )
                                            Text(
                                                text = "Tarif per jam ${vehicle.type.label}: ${vehicle.rateFormatted}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PrimaryDarkBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (activeFloors.isEmpty()) {
                        item {
                            ParkFlowEmptyOrErrorState(scenario = SystemStateScenario.FLOOR_CLOSED)
                        }
                    }
                    activeFloors.forEach { floor ->
                        item {
                            FloorSelectionCard(
                                summary = uiState.floorSummary(floor, vehicleType),
                                isSelected = selectedFloor == floor,
                                onClick = { onSelectFloor(floor) },
                                testTag = "select_floor_${floor.code.lowercase()}_card"
                            )
                        }
                    }

                    if (selectedSummary != null && (selectedSummary.isClosed || selectedSummary.availableSlots == 0)) {
                        item {
                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ParkFlowEmptyOrErrorState(
                                    scenario = if (selectedSummary.isClosed) {
                                        SystemStateScenario.FLOOR_CLOSED
                                    } else {
                                        SystemStateScenario.NO_SLOTS_AVAILABLE
                                    }
                                )
                            }
                        }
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
                        ParkFlowPrimaryButton(
                            text = "Lihat Denah Parkir",
                            onClick = onContinueToLayout,
                            enabled = selectedSummary?.let { !it.isClosed && it.availableSlots > 0 } == true,
                            testTag = "select_floor_continue_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
