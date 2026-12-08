package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ARRIVAL_DEADLINE_MINUTES
import com.example.model.ActiveBooking
import com.example.model.MALL_NAME
import com.example.model.PaymentMethod
import com.example.model.SystemStateScenario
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
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.WarningAmberSoft
import com.example.viewmodel.ParkFlowUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * SCREEN 11 — Booking Confirmation ("Konfirmasi Pemesanan")
 */
@Composable
fun BookingConfirmationScreen(
    uiState: ParkFlowUiState,
    onBack: () -> Unit,
    onChangeSlot: () -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onConfirmBooking: suspend () -> Result<ActiveBooking>,
    onBookingConfirmed: () -> Unit,
    onSlotConflictReturn: () -> Unit
) {
    val slot = uiState.selectedSlot
    val vehicle = uiState.selectedVehicle
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun handleConfirm() {
        isSubmitting = true
        errorMessage = null
        scope.launch {
            val result = onConfirmBooking()
            isSubmitting = false
            if (result.isSuccess) {
                onBookingConfirmed()
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Supabase gagal membuat booking."
            }
        }
    }

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Konfirmasi Pemesanan",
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
            if (errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Booking belum dibuat", style = MaterialTheme.typography.titleLarge, color = PrimaryText)
                        Text(errorMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = SecondaryText, textAlign = TextAlign.Center)
                        ParkFlowPrimaryButton(text = "Coba Lagi", onClick = { errorMessage = null }, modifier = Modifier.fillMaxWidth())
                        ParkFlowSecondaryButton(text = "Pilih slot lain", onClick = onSlotConflictReturn, modifier = Modifier.fillMaxWidth())
                    }
                }
                return@Box
            }

            if (slot == null || vehicle == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ParkFlowEmptyOrErrorState(
                        scenario = SystemStateScenario.SLOT_CONFLICT,
                        primaryActionText = "Kembali ke Denah Parkir",
                        onPrimaryAction = onChangeSlot
                    )
                }
                return@Box
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Small visual preview of selected slot
                    Surface(
                        color = LightBlueSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, PrimarySkyBlue.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Pratinjau Slot Terpilih",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrimaryDarkBlue
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${slot.floor.title} • ${slot.slotCode}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "Blok ${slot.rowLabel} • Khusus ${vehicle.type.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                            Surface(
                                color = PrimarySkyBlue,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(2.dp, DeepNavy),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = slot.slotCode.substringAfter("-"),
                                        style = ParkFlowTextStyles.technicalValue,
                                        color = SurfaceWhite
                                    )
                                }
                            }
                        }
                    }

                    // Reservation summary card
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Ringkasan Pemesanan",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                            HorizontalDivider(color = BorderColor)
                            SummaryInfoRow(label = "Lokasi", value = uiState.locationName.ifBlank { "—" })
                            SummaryInfoRow(label = "Jenis Kendaraan", value = vehicle.type.label)
                            SummaryInfoRow(label = "Nomor Polisi", value = vehicle.plateNumber)
                            SummaryInfoRow(label = "Lantai Parkir", value = slot.floor.title)
                            SummaryInfoRow(label = "Slot Parkir", value = slot.slotCode, highlight = true)
                            SummaryInfoRow(label = "Tarif per Jam", value = vehicle.rateFormatted)
                            SummaryInfoRow(label = "Batas Waktu Tiba", value = "${ARRIVAL_DEADLINE_MINUTES} menit setelah booking")
                        }
                    }

                    // Payment method is determined by the database workflow: cash at the lot.
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = PrimaryElectricBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pilih Metode Pembayaran",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryText
                                )
                            }

                            PaymentMethodSelectorCards(
                                selectedMethod = uiState.selectedPaymentMethod,
                                onSelectMethod = onSelectPaymentMethod
                            )

                            Surface(
                                color = LightBlueSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = PrimaryDarkBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Pemesanan slot sekarang gratis. Pembayaran dilakukan di akhir saat keluar menggunakan ${uiState.selectedPaymentMethod.label}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }
                    }

                    // Arrival notice
                    Surface(
                        color = WarningAmberSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = WarningAmberDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Datang maksimal 30 menit setelah pemesanan dikonfirmasi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarningAmberDark,
                                fontWeight = FontWeight.Medium
                            )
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
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ParkFlowPrimaryButton(
                            text = "Konfirmasi Pemesanan",
                            onClick = { handleConfirm() },
                            isLoading = isSubmitting,
                            testTag = "confirm_booking_submit_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        ParkFlowSecondaryButton(
                            text = "Ubah Slot",
                            onClick = onChangeSlot,
                            enabled = !isSubmitting,
                            testTag = "confirm_booking_change_slot_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryInfoRow(
    label: String,
    value: String,
    highlight: Boolean = false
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
            style = MaterialTheme.typography.titleSmall,
            color = if (highlight) PrimaryDarkBlue else PrimaryText,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

/**
 * SCREEN 12 — Booking Success ("Pemesanan Berhasil!")
 */
@Composable
fun BookingSuccessScreen(
    booking: ActiveBooking?,
    onViewTicket: () -> Unit,
    onBackToHome: () -> Unit
) {
    var animated by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (animated) 1f else 0.6f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "successScale"
    )

    LaunchedEffect(Unit) {
        animated = true
    }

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
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ParkFlowLogo(iconSize = 34.dp)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(SuccessGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Pemesanan berhasil",
                        tint = SuccessGreen,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Pemesanan Berhasil!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Slot parkirmu telah diamankan di ${booking?.mallName ?: "lokasi parkir"}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SecondaryText,
                    textAlign = TextAlign.Center
                )

                if (booking != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Surface(
                        color = MainBackground,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Kode Booking",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Text(
                                text = booking.bookingCode,
                                style = ParkFlowTextStyles.bookingCodeHero,
                                color = DeepNavy
                            )
                            HorizontalDivider(color = BorderColor)
                            SummaryInfoRow(label = "Mall", value = booking.mallName)
                            SummaryInfoRow(label = "Lantai & Slot", value = "${booking.floor.code} • ${booking.slotId}")
                            SummaryInfoRow(label = "Batas Kedatangan", value = booking.arrivalDeadlineLabel)
                            SummaryInfoRow(label = "Pembayaran", value = booking.paymentMethod.badgeLabel, highlight = true)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ParkFlowPrimaryButton(
                    text = "Lihat Tiket",
                    onClick = onViewTicket,
                    testTag = "booking_success_view_ticket_button",
                    modifier = Modifier.fillMaxWidth()
                )
                ParkFlowSecondaryButton(
                    text = "Kembali ke Beranda",
                    onClick = onBackToHome,
                    testTag = "booking_success_home_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
