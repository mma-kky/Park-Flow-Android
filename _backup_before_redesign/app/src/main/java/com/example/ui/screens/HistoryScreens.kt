package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BookingStatus
import com.example.model.HistoryFilter
import com.example.model.MALL_NAME
import com.example.model.ParkingTransaction
import com.example.model.SystemStateScenario
import com.example.model.formatRupiah
import com.example.ui.components.BadgeTone
import com.example.ui.components.ParkFlowEmptyOrErrorState
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.ParkFlowTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.VehicleTypeIconBadge
import com.example.ui.theme.BorderColor
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LightBlueSurface
import com.example.ui.theme.MainBackground
import com.example.ui.theme.ParkFlowTextStyles
import com.example.ui.theme.PrimaryDarkBlue
import com.example.ui.theme.PrimarySkyBlue
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.ErrorRedDark
import com.example.viewmodel.ParkFlowUiState

/**
 * SCREEN 17 — Parking History ("Riwayat Parkir")
 */
@Composable
fun ParkingHistoryScreen(
    transactions: List<ParkingTransaction>,
    selectedFilter: HistoryFilter,
    locationName: String,
    isLoading: Boolean,
    loadError: String?,
    onSelectFilter: (HistoryFilter) -> Unit,
    onOpenTransaction: (ParkingTransaction) -> Unit,
    onBookParking: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Riwayat Parkir",
                subtitle = locationName.ifBlank { "Park Flow" }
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
                // Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryFilter.entries.forEach { filter ->
                        val selected = filter == selectedFilter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimarySkyBlue,
                                selectedLabelColor = SurfaceWhite,
                                containerColor = SurfaceWhite,
                                labelColor = PrimaryText
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BorderColor,
                                selectedBorderColor = PrimarySkyBlue
                            ),
                            modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                        )
                    }
                }

                if (isLoading) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (loadError != null) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(loadError, color = ErrorRedDark, style = MaterialTheme.typography.bodyMedium)
                            ParkFlowPrimaryButton(text = "Muat ulang", onClick = onRetry)
                        }
                    }
                } else if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        ParkFlowEmptyOrErrorState(
                            scenario = SystemStateScenario.NO_HISTORY,
                            primaryActionText = "Pesan Parkir Sekarang",
                            onPrimaryAction = onBookParking
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(transactions, key = { it.transactionNumber ?: it.bookingCode }) { item ->
                            HistoryItemCard(
                                transaction = item,
                                onClick = { onOpenTransaction(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    transaction: ParkingTransaction,
    onClick: () -> Unit
) {
    val badgeTone = when (transaction.status) {
        BookingStatus.COMPLETED -> BadgeTone.SUCCESS
        BookingStatus.CANCELLED -> BadgeTone.ERROR
        BookingStatus.EXPIRED -> BadgeTone.WARNING
        else -> BadgeTone.INFO
    }

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("history_item_${transaction.bookingCode}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VehicleTypeIconBadge(type = transaction.vehicleType, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${transaction.floor.code} • Slot ${transaction.slotId}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                        Text(
                            text = transaction.dateLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
                StatusBadge(text = transaction.status.label, tone = badgeTone)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderColor)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${transaction.vehicleName} (${transaction.plateNumber})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryText
                    )
                    Text(
                        text = "Durasi: ${transaction.totalDurationLabel} • ${transaction.paymentMethodLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (transaction.hasTransaction) formatRupiah(transaction.finalPayment) else "—",
                        style = ParkFlowTextStyles.technicalValue,
                        color = DeepNavy
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Lihat detail",
                        tint = SecondaryText
                    )
                }
            }
        }
    }
}

/**
 * SCREEN 18 — Transaction Detail ("Detail Transaksi" / Struk Digital)
 */
@Composable
fun TransactionDetailScreen(
    transaction: ParkingTransaction?,
    onBack: () -> Unit,
    onBackToHome: () -> Unit
) {
    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkFlowTopBar(
                title = "Detail Transaksi",
                subtitle = "Struk Parkir Digital",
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
            if (transaction == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ParkFlowEmptyOrErrorState(
                        scenario = SystemStateScenario.NO_HISTORY,
                        primaryActionText = "Kembali",
                        onPrimaryAction = onBack
                    )
                }
                return@Box
            }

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
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = PrimarySkyBlue,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (transaction.hasTransaction) formatRupiah(transaction.finalPayment) else "—",
                                style = MaterialTheme.typography.displaySmall,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            StatusBadge(
                                text = transaction.paymentStatusLabel,
                                tone = when {
                                    transaction.isPaid -> BadgeTone.SUCCESS
                                    transaction.paymentStatus.equals("belum_bayar", ignoreCase = true) -> BadgeTone.WARNING
                                    else -> BadgeTone.INFO
                                },
                                leadingDot = true
                            )
                        }

                        TicketPerforationDivider(backgroundColor = MainBackground)

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TicketDetailRow(label = "Nomor Transaksi", value = transaction.transactionNumber ?: "—")
                            TicketDetailRow(label = "Kode Booking", value = transaction.bookingCode)
                            TicketDetailRow(label = "Lokasi Mall", value = transaction.mallName)
                            TicketDetailRow(label = "Lantai & Slot", value = "${transaction.floor.title} • ${transaction.slotId}")
                            HorizontalDivider(color = BorderColor)
                            TicketDetailRow(label = "Kendaraan", value = transaction.vehicleName)
                            TicketDetailRow(label = "Nomor Polisi", value = transaction.plateNumber)
                            TicketDetailRow(label = "Waktu Check-In", value = transaction.checkInTimeLabel)
                            TicketDetailRow(label = "Waktu Check-Out", value = transaction.checkOutTimeLabel)
                            TicketDetailRow(label = "Total Durasi", value = transaction.totalDurationLabel)
                            TicketDetailRow(label = "Status Parkir", value = transaction.parkingStatusLabel)
                            HorizontalDivider(color = BorderColor)
                            TicketDetailRow(label = "Tarif per Jam", value = formatRupiah(transaction.hourlyRate))
                            TicketDetailRow(label = "Metode Pembayaran", value = transaction.paymentMethodLabel)
                            TicketDetailRow(
                                label = "Total Pembayaran",
                                value = if (transaction.hasTransaction) formatRupiah(transaction.finalPayment) else "—",
                                emphasize = true
                            )
                            TicketDetailRow(
                                label = "Status Pembayaran",
                                value = transaction.paymentStatusLabel,
                                emphasize = transaction.isPaid
                            )
                        }
                    }
                }

                ParkFlowPrimaryButton(
                    text = "Kembali ke Beranda",
                    onClick = onBackToHome,
                    testTag = "transaction_detail_home_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
