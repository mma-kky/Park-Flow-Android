package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveBooking
import com.example.model.BookingStatus
import com.example.model.MALL_NAME
import com.example.model.PaymentMethod
import com.example.model.SystemStateScenario
import com.example.model.formatDurationHhMmSs
import com.example.model.formatRupiah
import com.example.model.formatTimerMmSs
import com.example.ui.components.BadgeTone
import com.example.ui.components.ParkFlowEmptyOrErrorState
import com.example.ui.components.ParkFlowLogo
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.ParkFlowSecondaryButton
import com.example.ui.components.ParkFlowTopBar
import com.example.ui.components.PaymentMethodSelectorCards
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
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
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.WarningAmberSoft
import com.example.viewmodel.ParkFlowUiState

/**
 * SCREEN 13 — Digital Parking Ticket ("Tiket Parkir Digital")
 * Also seamlessly routes to SCREEN 14 (Active Parking) if user is already checked in.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketTabScreen(
    uiState: ParkFlowUiState,
    onBookNow: () -> Unit,
    onViewParkingLayout: () -> Unit,
    onCopyBookingCode: (String) -> Unit,
    onCancelBooking: () -> Unit,
    onRetry: () -> Unit
) {
    val activeBooking = uiState.activeBooking
    if (activeBooking == null) {
        Scaffold(
            containerColor = MainBackground,
            topBar = {
                ParkFlowTopBar(
                    title = "Tiket Parkir",
                    subtitle = uiState.locationName.ifBlank { "Park Flow" }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 560.dp).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when {
                        uiState.isLoadingSkeleton -> CircularProgressIndicator()
                        uiState.dataError != null -> {
                            Text(uiState.dataError, style = MaterialTheme.typography.bodyMedium, color = ErrorRedDark, textAlign = TextAlign.Center)
                            ParkFlowPrimaryButton(text = "Muat ulang", onClick = onRetry, modifier = Modifier.fillMaxWidth())
                        }
                        else -> ParkFlowEmptyOrErrorState(
                            scenario = SystemStateScenario.NO_ACTIVE_BOOKING,
                            primaryActionText = "Pesan Parkir Sekarang",
                            onPrimaryAction = onBookNow
                        )
                    }
                }
            }
        }
        return
    }

    if (activeBooking.status == BookingStatus.PARKED) {
        ActiveParkingScreen(
            booking = activeBooking,
            onBack = null
        )
        return
    }

    DigitalTicketContent(
        booking = activeBooking,
        onBack = null,
        onViewParkingLayout = onViewParkingLayout,
        onCopyBookingCode = onCopyBookingCode,
        onCancelBooking = onCancelBooking
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalTicketContent(
    booking: ActiveBooking,
    onBack: (() -> Unit)?,
    onViewParkingLayout: () -> Unit,
    onCopyBookingCode: (String) -> Unit,
    onCancelBooking: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showCancelSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Tiket Parkir Digital",
                subtitle = booking.mallName,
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Premium Digital Ticket Card with Perforation
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top Brand & Status Header
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LightBlueSurface.copy(alpha = 0.65f))
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ParkFlowLogo(iconSize = 36.dp, fontSizeSp = 16)
                                StatusBadge(
                                    text = booking.status.label,
                                    tone = BadgeTone.WARNING,
                                    leadingDot = true
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "KODE BOOKING",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = booking.bookingCode,
                                style = ParkFlowTextStyles.bookingCodeHero,
                                color = DeepNavy,
                                modifier = Modifier.testTag("ticket_booking_code")
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                color = WarningAmberSoft,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = WarningAmberDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Sisa waktu tiba: ${formatTimerMmSs(booking.remainingArrivalSeconds)}",
                                        style = ParkFlowTextStyles.technicalValue,
                                        color = WarningAmberDark
                                    )
                                }
                            }
                        }

                        // Ticket Perforation Tear Divider
                        TicketPerforationDivider(backgroundColor = MainBackground)

                        // Ticket Details Grid
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TicketDetailRow(label = "Lokasi Mall", value = booking.mallName)
                            TicketDetailRow(label = "Lantai Parkir", value = booking.floorName)
                            TicketDetailRow(label = "Slot Parkir", value = booking.slotCode, emphasize = true)
                            TicketDetailRow(label = "Jenis Kendaraan", value = booking.vehicle.type.label)
                            TicketDetailRow(label = "Nomor Polisi", value = booking.vehicle.plateNumber)
                            TicketDetailRow(label = "Waktu Pemesanan", value = booking.reservedAtLabel)
                            TicketDetailRow(label = "Batas Kedatangan", value = booking.arrivalDeadlineLabel)
                            TicketDetailRow(label = "Pembayaran", value = booking.paymentMethod.badgeLabel, emphasize = true)

                            Spacer(modifier = Modifier.height(2.dp))

                            Surface(
                                color = LightBlueSurface.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = PrimaryDarkBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Tunjukkan kode booking ini kepada petugas parkir saat tiba.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }
                    }
                }

                // Ticket Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ParkFlowPrimaryButton(
                        text = "Salin Kode",
                        onClick = {
                            clipboard.setText(AnnotatedString(booking.bookingCode))
                            onCopyBookingCode(booking.bookingCode)
                        },
                        leadingIcon = Icons.Filled.ContentCopy,
                        testTag = "ticket_copy_code_button",
                        modifier = Modifier.weight(1f)
                    )
                    ParkFlowSecondaryButton(
                        text = "Lihat Denah",
                        onClick = onViewParkingLayout,
                        testTag = "ticket_view_layout_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                ParkFlowSecondaryButton(
                    text = "Batalkan Pemesanan",
                    onClick = { showCancelSheet = true },
                    borderColor = ErrorRed.copy(alpha = 0.65f),
                    contentColor = ErrorRedDark,
                    testTag = "ticket_cancel_button",
                    modifier = Modifier.fillMaxWidth()
                )

            }
        }
    }

    // SCREEN 15 — Cancel Booking Confirmation Bottom Sheet
    if (showCancelSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCancelSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Batalkan Pemesanan?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryText
                )
                Surface(
                    color = MainBackground,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TicketDetailRow(label = "Kode Booking", value = booking.bookingCode)
                        TicketDetailRow(label = "Slot Parkir", value = "${booking.floor.code} • ${booking.slotCode}")
                        TicketDetailRow(label = "Kendaraan", value = booking.vehicle.plateNumber)
                    }
                }
                Text(
                    text = "Permintaan akan dikirim ke Supabase. Slot kembali tersedia setelah server memperbarui status booking.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                ParkFlowPrimaryButton(
                    text = "Tetap Pesan",
                    onClick = { showCancelSheet = false },
                    testTag = "cancel_sheet_keep_button",
                    modifier = Modifier.fillMaxWidth()
                )
                ParkFlowSecondaryButton(
                    text = "Batalkan Pemesanan",
                    onClick = {
                        showCancelSheet = false
                        onCancelBooking()
                    },
                    borderColor = ErrorRed,
                    contentColor = ErrorRedDark,
                    testTag = "cancel_sheet_confirm_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

/**
 * SCREEN 14 — Active Parking, sourced from the current Supabase parking session.
 */
@Composable
fun ActiveParkingScreen(
    booking: ActiveBooking,
    onBack: (() -> Unit)?
) {
    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Parkir Aktif",
                subtitle = booking.mallName,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(Brush.linearGradient(listOf(DeepNavy, MidnightSapphire, PrimaryElectricBlue)))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StatusBadge(text = booking.parkingStatusLabel, tone = BadgeTone.SUCCESS, leadingDot = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("DURASI PARKIR", style = MaterialTheme.typography.labelSmall, color = SoftCyanSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            formatDurationHhMmSs(booking.parkingDurationSeconds),
                            style = ParkFlowTextStyles.timerHero,
                            color = SurfaceWhite,
                            modifier = Modifier.testTag("active_parking_duration_timer")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Estimasi berdasarkan tarif database: " + formatRupiah(booking.estimatedCost),
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftCyanSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Detail Sesi Parkir", style = MaterialTheme.typography.titleMedium, color = PrimaryText)
                        HorizontalDivider(color = BorderColor)
                        TicketDetailRow(label = "Lokasi", value = booking.mallName)
                        TicketDetailRow(label = "Lantai", value = booking.floorName)
                        TicketDetailRow(label = "Slot", value = booking.slotCode, emphasize = true)
                        TicketDetailRow(label = "Nomor Polisi", value = booking.vehicle.plateNumber)
                        TicketDetailRow(label = "Waktu Check-In", value = booking.checkInTimeLabel ?: "—")
                        TicketDetailRow(label = "Status Parkir", value = booking.parkingStatusLabel)
                        TicketDetailRow(label = "Tarif per Jam", value = if (booking.hourlyRate > 0) formatRupiah(booking.hourlyRate) else "Tarif tidak tersedia")
                        TicketDetailRow(label = "Pembayaran", value = "Tunai kepada petugas saat keluar")
                    }
                }

                Surface(
                    color = LightBlueSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Check-in, check-out, sesi, dan transaksi dikelola oleh petugas melalui sistem parkir. Data akan diperbarui saat Supabase menerima perubahan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepNavy,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
/**
 * SCREEN 16 — Booking Expired ("Waktu Pemesanan Habis")
 */
@Composable
fun BookingExpiredScreen(
    expiredBookingCode: String?,
    expiredSlotId: String?,
    onBookAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ParkFlowEmptyOrErrorState(
                scenario = SystemStateScenario.NO_ACTIVE_BOOKING,
                titleOverride = "Waktu Pemesanan Habis",
                descriptionOverride = buildString {
                    append("Batas waktu kedatangan 30 menit telah lewat")
                    if (!expiredBookingCode.isNullOrBlank()) {
                        append(" untuk kode $expiredBookingCode")
                    }
                    append(". ")
                    if (!expiredSlotId.isNullOrBlank()) {
                        append("Slot $expiredSlotId telah dilepaskan dan tersedia kembali.")
                    } else {
                        append("Slot parkir telah dilepaskan dan tersedia kembali.")
                    }
                },
                primaryActionText = "Pesan Parkir Lagi",
                onPrimaryAction = onBookAgain,
                secondaryActionText = "Kembali ke Beranda",
                onSecondaryAction = onBackHome
            )
        }
    }
}

@Composable
fun TicketPerforationDivider(backgroundColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = 12.dp.toPx()
            drawLine(
                color = BorderColor,
                start = Offset(radius + 8f, size.height / 2f),
                end = Offset(size.width - radius - 8f, size.height / 2f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
            drawCircle(
                color = backgroundColor,
                radius = radius,
                center = Offset(0f, size.height / 2f)
            )
            drawCircle(
                color = backgroundColor,
                radius = radius,
                center = Offset(size.width, size.height / 2f)
            )
        }
    }
}

@Composable
fun TicketDetailRow(
    label: String,
    value: String,
    emphasize: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText
        )
        Text(
            text = value,
            style = if (emphasize) ParkFlowTextStyles.technicalValue else MaterialTheme.typography.titleSmall,
            color = if (emphasize) PrimaryDarkBlue else PrimaryText
        )
    }
}
