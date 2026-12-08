package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FloorId
import com.example.model.formatRupiah
import com.example.model.ParkingSlot
import com.example.model.SlotStatus
import com.example.model.SystemStateScenario
import com.example.model.VehicleType
import com.example.ui.components.BadgeTone
import com.example.ui.components.ParkFlowEmptyOrErrorState
import com.example.ui.components.ParkFlowPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.LightBlueSurface
import com.example.ui.theme.MainBackground
import com.example.ui.theme.ParkFlowTextStyles
import com.example.ui.theme.PrimaryDarkBlue
import com.example.ui.theme.PrimarySkyBlue
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.UnavailableGray
import com.example.ui.theme.UnavailableGrayDark
import com.example.ui.theme.UnavailableGraySoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.WarningAmberSoft
import com.example.viewmodel.ParkFlowUiState

/**
 * SCREEN 10 — Interactive 2D Parking Layout ("Denah Parkir Interaktif")
 */
@Composable
fun ParkingLayoutScreen(
    uiState: ParkFlowUiState,
    onBack: () -> Unit,
    onSwitchFloor: (FloorId) -> Unit,
    onSelectSlot: (ParkingSlot) -> Unit,
    onProceedToConfirm: () -> Unit
) {
    val activeVehicle = uiState.selectedVehicle
    val activeType = activeVehicle?.type ?: VehicleType.CAR
    val currentFloor = uiState.viewingFloorInLayout
    val floorSummary = uiState.floorSummary(currentFloor, activeType)
    val floorSlots = remember(uiState.slots, currentFloor, activeType) {
        uiState.slots.filter { it.floor == currentFloor && it.vehicleType == activeType }
    }
    val selectedSlot = uiState.selectedSlot

    var zoomScale by remember(currentFloor) { mutableFloatStateOf(1f) }
    var panOffset by remember(currentFloor) { mutableStateOf(Offset.Zero) }
    val animatedScale by animateFloatAsState(
        targetValue = zoomScale,
        animationSpec = tween(160),
        label = "zoomScale"
    )

    Scaffold(
        containerColor = MainBackground,
        topBar = {
            ParkingLayoutHeader(
                mallName = uiState.locationName.ifBlank { "Park Flow" },
                availableCount = floorSummary.availableSlots,
                currentFloor = currentFloor,
                activeFloors = uiState.catalog?.activeFloors.orEmpty(),
                onBack = onBack,
                onSwitchFloor = onSwitchFloor
            )
        },
        bottomBar = {
            StickySlotSummaryBar(
                floor = currentFloor,
                selectedSlot = selectedSlot,
                hourlyRate = activeVehicle?.hourlyRate ?: 0,
                hasActiveBooking = uiState.activeBooking != null,
                onProceed = onProceedToConfirm
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Color + non-color icon legend
            ParkingStatusLegendRow()

            if (!uiState.isMallParkingOpen || floorSummary.isClosed) {
                val fallbackFloor = uiState.catalog?.activeFloors?.firstOrNull { it != currentFloor }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ParkFlowEmptyOrErrorState(
                        scenario = if (!uiState.isMallParkingOpen) {
                            SystemStateScenario.MALL_CLOSED
                        } else {
                            SystemStateScenario.FLOOR_CLOSED
                        },
                        primaryActionText = fallbackFloor?.let {
                            "Pindah ke " + (uiState.catalog.floorNames[it] ?: it.code)
                        },
                        onPrimaryAction = fallbackFloor?.let { floor -> { onSwitchFloor(floor) } }
                    )
                }
            } else {
                // Interactive 2D top-down parking layout canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFFEFF4F9))
                        .clipToBounds()
                        .pointerInput(currentFloor) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (zoomScale * zoom).coerceIn(0.85f, 1.85f)
                                zoomScale = nextScale
                                val maxPan = 280f * nextScale
                                panOffset = Offset(
                                    x = (panOffset.x + pan.x).coerceIn(-maxPan, maxPan),
                                    y = (panOffset.y + pan.y).coerceIn(-maxPan, maxPan)
                                )
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                            .padding(16.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(min = 360.dp, max = 580.dp)
                                .graphicsLayer(
                                    scaleX = animatedScale,
                                    scaleY = animatedScale,
                                    translationX = panOffset.x,
                                    translationY = panOffset.y
                                )
                        ) {
                            ParkingFloorBlueprint(
                                floor = currentFloor,
                                slots = floorSlots,
                                activeVehicleType = activeType,
                                selectedSlotId = selectedSlot?.id,
                                onSelectSlot = onSelectSlot
                            )
                        }
                    }

                    // Zoom controls
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { zoomScale = (zoomScale + 0.2f).coerceAtMost(1.85f) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("layout_zoom_in")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Perbesar denah", tint = PrimaryText)
                            }
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(1.dp)
                                    .background(BorderColor)
                            )
                            IconButton(
                                onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.85f) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("layout_zoom_out")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Perkecil denah", tint = PrimaryText)
                            }
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(1.dp)
                                    .background(BorderColor)
                            )
                            IconButton(
                                onClick = {
                                    zoomScale = 1f
                                    panOffset = Offset.Zero
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("layout_zoom_reset")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Reset posisi denah", tint = PrimaryDarkBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParkingLayoutHeader(
    mallName: String,
    availableCount: Int,
    currentFloor: FloorId,
    activeFloors: Set<FloorId>,
    onBack: () -> Unit,
    onSwitchFloor: (FloorId) -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("layout_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = PrimaryText
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Denah Parkir",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$mallName • $availableCount slot tersedia",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                // Floor Selector B1 / B2
                Surface(
                    color = MainBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        (activeFloors + currentFloor).distinct().sortedBy { it.ordinal }.forEach { floor ->
                            val selected = currentFloor == floor
                            val isActive = floor in activeFloors
                            val bg by animateColorAsState(
                                targetValue = if (selected) PrimarySkyBlue else Color.Transparent,
                                animationSpec = tween(180),
                                label = "floorTabBg"
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(bg)
                                    .clickable { onSwitchFloor(floor) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("layout_floor_tab_${floor.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isActive) floor.code else "${floor.code} (Tutup)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SurfaceWhite else PrimaryText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderColor)
            )
        }
    }
}

@Composable
private fun ParkingStatusLegendRow() {
    Surface(
        color = SurfaceWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(color = SuccessGreen, label = "Tersedia", icon = Icons.Filled.Check)
                LegendChip(color = PrimarySkyBlue, label = "Dipilih", icon = Icons.Filled.Check)
                LegendChip(color = ErrorRed, label = "Terisi", icon = Icons.Filled.DirectionsCar)
                LegendChip(color = WarningAmber, label = "Dipesan", icon = Icons.Filled.Bookmark)
            }
            Text(
                text = "Contoh kode: B2-A06 = lantai B2, baris A, petak 06.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderColor)
            )
        }
    }
}

@Composable
private fun LegendChip(
    color: Color,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SurfaceWhite,
                modifier = Modifier.size(11.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = PrimaryText
        )
    }
}

@Composable
private fun ParkingFloorBlueprint(
    floor: FloorId,
    slots: List<ParkingSlot>,
    activeVehicleType: VehicleType,
    selectedSlotId: String?,
    onSelectSlot: (ParkingSlot) -> Unit
) {
    val layoutSlots = slots.filter { it.vehicleType == activeVehicleType }
    val rows = layoutSlots.groupBy { it.positionY }.toSortedMap()
    val rowEntries = rows.entries.toList()
    val minX = layoutSlots.minOfOrNull { it.positionX } ?: 0
    val maxX = layoutSlots.maxOfOrNull { it.positionX } ?: -1
    Surface(
        color = MainBackground,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Denah ${floor.code}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pilih petak hijau. Kode petak menunjukkan baris dan nomornya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    textAlign = TextAlign.Center
                )
            }
            if (rows.isEmpty()) {
                ParkFlowEmptyOrErrorState(scenario = SystemStateScenario.NO_SLOTS_AVAILABLE)
            } else {
                ParkingDriveAisle()
                rowEntries.forEachIndexed { rowIndex, entry ->
                    val rowSlots = entry.value
                    val rowLabel = rowSlots.firstOrNull()?.rowLabel?.takeIf { it.isNotBlank() }
                        ?: ('A' + rowIndex).toString()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = LightBlueSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.width(56.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("BARIS", style = MaterialTheme.typography.labelSmall, color = PrimaryDarkBlue)
                                Text(
                                    rowLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        val byX = rowSlots.associateBy { it.positionX }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (x in minX..maxX) {
                                val slot = byX[x]
                                if (slot == null) {
                                    Surface(
                                        color = LightBlueSurface,
                                        shape = RoundedCornerShape(9.dp),
                                        modifier = Modifier.width(54.dp).height(74.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ArrowDownward,
                                                contentDescription = null,
                                                tint = PrimaryDarkBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text("Akses", style = MaterialTheme.typography.labelSmall, color = PrimaryDarkBlue)
                                        }
                                    }
                                } else {
                                    ParkingBayTile(
                                        slot = slot,
                                        isCarBay = slot.vehicleType == VehicleType.CAR,
                                        isCompatible = activeVehicleType == slot.vehicleType,
                                        isSelected = slot.id == selectedSlotId,
                                        onClick = { onSelectSlot(slot) },
                                        modifier = Modifier.width(54.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (rowIndex < rowEntries.lastIndex) ParkingDriveAisle()
                }
            }
        }
    }
}

@Composable
private fun ParkingDriveAisle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(DeepNavy),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
            val midY = size.height / 2
            drawLine(
                color = SurfaceWhite.copy(alpha = 0.42f),
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx()))
            )
        }
        Row(
            modifier = Modifier
                .background(DeepNavy, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
            Text(
                text = "JALUR KENDARAAN",
                style = MaterialTheme.typography.labelSmall,
                color = SurfaceWhite,
                fontWeight = FontWeight.Bold
            )
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
        }
    }
}
@Composable
private fun ParkingBayTile(
    slot: ParkingSlot,
    isCarBay: Boolean,
    isCompatible: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val effectiveStatus = if (!isCompatible) SlotStatus.UNAVAILABLE else slot.status

    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> PrimarySkyBlue
            effectiveStatus == SlotStatus.AVAILABLE -> SuccessGreenSoft
            effectiveStatus == SlotStatus.OCCUPIED -> ErrorRedSoft
            effectiveStatus == SlotStatus.RESERVED -> WarningAmberSoft
            else -> UnavailableGraySoft
        },
        animationSpec = tween(180),
        label = "bayBg"
    )
    val borderColor = when {
        isSelected -> DeepNavy
        effectiveStatus == SlotStatus.AVAILABLE -> SuccessGreen
        effectiveStatus == SlotStatus.OCCUPIED -> ErrorRed.copy(alpha = 0.7f)
        effectiveStatus == SlotStatus.RESERVED -> WarningAmber
        else -> UnavailableGray
    }
    val contentColor = when {
        isSelected -> SurfaceWhite
        effectiveStatus == SlotStatus.AVAILABLE -> SuccessGreenDark
        effectiveStatus == SlotStatus.OCCUPIED -> ErrorRedDark
        effectiveStatus == SlotStatus.RESERVED -> WarningAmberDark
        else -> UnavailableGrayDark
    }

    val shortCode = slot.slotCode.substringAfter("-")
    val slotStatus = when {
        isSelected -> "Dipilih"
        effectiveStatus == SlotStatus.AVAILABLE -> "Tersedia"
        effectiveStatus == SlotStatus.OCCUPIED -> "Terisi"
        effectiveStatus == SlotStatus.RESERVED -> "Dipesan"
        else -> "Tidak tersedia"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (isSelected) 2.2.dp else 1.2.dp, borderColor),
        modifier = modifier
            .height(if (isCarBay) 74.dp else 58.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "${slot.slotCode}, baris ${slot.rowLabel}, petak nomor ${slot.numberInRow}, $slotStatus"
                stateDescription = slotStatus
            }
            .testTag("parking_slot_${slot.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = shortCode,
                style = ParkFlowTextStyles.slotCodeTile,
                color = contentColor,
                maxLines = 1
            )

            when {
                isSelected -> {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(SurfaceWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Slot dipilih ${slot.id}",
                            tint = PrimaryDarkBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                effectiveStatus == SlotStatus.OCCUPIED -> {
                    TopViewCarSilhouette(
                        color = ErrorRedDark,
                        modifier = Modifier
                            .width(22.dp)
                            .height(34.dp)
                    )
                }
                effectiveStatus == SlotStatus.RESERVED -> {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "Dipesan ${slot.id}",
                        tint = WarningAmberDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
                effectiveStatus == SlotStatus.AVAILABLE -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen.copy(alpha = 0.2f))
                            .border(1.dp, SuccessGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = SuccessGreenDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                else -> {
                    Text(
                        text = "-",
                        style = MaterialTheme.typography.labelSmall,
                        color = UnavailableGrayDark
                    )
                }
            }

            Text(
                text = when {
                    isSelected -> "Dipilih"
                    effectiveStatus == SlotStatus.AVAILABLE -> "Kosong"
                    effectiveStatus == SlotStatus.OCCUPIED -> "Terisi"
                    effectiveStatus == SlotStatus.RESERVED -> "Dipesan"
                    else -> "Terkunci"
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TopViewCarSilhouette(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Car chassis
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.1f, h * 0.04f),
            size = Size(w * 0.8f, h * 0.92f),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
        )
        // Front windshield
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.22f, h * 0.20f),
            size = Size(w * 0.56f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
        // Rear window
        drawRoundRect(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.25f, h * 0.66f),
            size = Size(w * 0.50f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
    }
}

@Composable
private fun StickySlotSummaryBar(
    floor: FloorId,
    selectedSlot: ParkingSlot?,
    hourlyRate: Int,
    hasActiveBooking: Boolean,
    onProceed: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedSlot != null) {
                            "${floor.code}-${selectedSlot.rowLabel}${selectedSlot.numberInRow.toString().padStart(2, '0')}"
                        } else {
                            "Pilih slot parkir"
                        },
                        style = if (selectedSlot != null) ParkFlowTextStyles.technicalValue else MaterialTheme.typography.titleMedium,
                        color = if (selectedSlot != null) DeepNavy else SecondaryText
                    )
                    Text(
                        text = if (hasActiveBooking) {
                            "Selesaikan atau batalkan tiket aktif sebelum memesan lagi"
                        } else if (selectedSlot != null) {
                            "Baris ${selectedSlot.rowLabel} • Petak ke-${selectedSlot.numberInRow} • ${formatRupiah(hourlyRate)}/jam"
                        } else {
                            if (hourlyRate > 0) "Tarif mobil ${formatRupiah(hourlyRate)}/jam • Bayar tunai saat keluar"
                            else "Pilih petak hijau untuk melihat posisi dan tarifnya"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                if (selectedSlot != null) {
                    StatusBadge(text = "Dipilih", tone = BadgeTone.INFO)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            ParkFlowPrimaryButton(
                text = "Pesan Slot Ini",
                onClick = onProceed,
                enabled = selectedSlot != null && !hasActiveBooking,
                testTag = "layout_reserve_slot_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
