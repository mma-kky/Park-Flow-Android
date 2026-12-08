package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FloorSummary
import com.example.model.PaymentMethod
import com.example.model.Vehicle
import com.example.model.VehicleType
import com.example.ui.theme.AppBorder
import com.example.ui.theme.AppSurface
import com.example.ui.theme.AppSurfaceMuted
import com.example.ui.theme.BrandLightBlue
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandPrimaryAction
import com.example.ui.theme.ParkFlowDimens
import com.example.ui.theme.ParkFlowMotion
import com.example.ui.theme.ParkFlowShape
import com.example.ui.theme.ParkFlowTextStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.spacing

// ---------------------------------------------------------------------------
// Base Card
// ---------------------------------------------------------------------------

@Composable
fun ParkFlowCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    color: Color = AppSurface,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(MaterialTheme.spacing.md),
    content: @Composable () -> Unit
) {
    val borderColor = when {
        selected -> BrandPrimaryAction
        else -> AppBorder
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            color = color,
            shape = ParkFlowShape.card,
            border = BorderStroke(
                width = if (selected) ParkFlowDimens.FocusBorder else ParkFlowDimens.Hairline,
                color = borderColor
            ),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(contentPadding)
            ) {
                content()
            }
        }
    } else {
        Surface(
            color = color,
            shape = ParkFlowShape.card,
            border = BorderStroke(
                width = if (selected) ParkFlowDimens.FocusBorder else ParkFlowDimens.Hairline,
                color = borderColor
            ),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(contentPadding)
            ) {
                content()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Vehicle
// ---------------------------------------------------------------------------

fun VehicleType.icon() = when (this) {
    VehicleType.CAR -> Icons.Filled.DirectionsCar
    VehicleType.MOTOR -> Icons.Filled.TwoWheeler
}

@Composable
fun VehicleTypeIconBadge(
    type: VehicleType,
    selected: Boolean = false,
    size: Dp = ParkFlowDimens.IconTile
) {
    val bg by animateColorAsState(
        targetValue = if (selected) BrandPrimaryAction else BrandLightBlue,
        animationSpec = tween(ParkFlowMotion.Medium),
        label = "vehicleIconBg"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) AppSurface else BrandPrimaryAction,
        animationSpec = tween(ParkFlowMotion.Medium),
        label = "vehicleIconTint"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(ParkFlowShape.control)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = type.label,
            tint = tint,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

/** License plate rendered as a compact navy plate. */
@Composable
fun PlateBadge(
    plateNumber: String,
    modifier: Modifier = Modifier,
    onDark: Boolean = false
) {
    Surface(
        color = if (onDark) AppSurface else BrandNavy,
        shape = RoundedPlateShape,
        modifier = modifier.semantics { contentDescription = "Nomor polisi $plateNumber" }
    ) {
        Text(
            text = plateNumber,
            style = ParkFlowTextStyles.plateNumber,
            color = if (onDark) BrandNavy else AppSurface,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

private val RoundedPlateShape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)

@Composable
fun VehicleCardItem(
    vehicle: Vehicle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    testTag: String = ""
) {
    ParkFlowCard(
        onClick = onClick,
        selected = isSelected,
        color = if (isSelected) BrandLightBlue else AppSurface,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = MaterialTheme.spacing.md,
            end = if (onEdit != null || onDelete != null) MaterialTheme.spacing.xxs else MaterialTheme.spacing.md,
            top = MaterialTheme.spacing.md,
            bottom = MaterialTheme.spacing.md
        ),
        modifier = modifier
            .semantics { stateDescription = if (isSelected) "Kendaraan aktif" else "Tidak dipilih" }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VehicleTypeIconBadge(type = vehicle.type, selected = isSelected, size = 48.dp)
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vehicle.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                PlateBadge(plateNumber = vehicle.plateNumber)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${vehicle.type.label} • ${vehicle.rateFormatted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AnimatedVisibility(
                visible = isSelected && onEdit == null && onDelete == null,
                enter = fadeIn(tween(ParkFlowMotion.Short)) + scaleIn(tween(ParkFlowMotion.Medium), initialScale = 0.6f),
                exit = fadeOut(tween(ParkFlowMotion.Short)) + scaleOut(tween(ParkFlowMotion.Short), targetScale = 0.6f)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = BrandPrimaryAction,
                    modifier = Modifier.size(ParkFlowDimens.IconLarge)
                )
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("vehicle_edit_${vehicle.id}")) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Ubah ${vehicle.plateNumber}",
                        tint = TextSecondary
                    )
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.testTag("vehicle_delete_${vehicle.id}")) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus ${vehicle.plateNumber}",
                        tint = StatusError
                    )
                }
            }
        }
        if (isSelected && (onEdit != null || onDelete != null)) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.sm))
            StatusBadge(text = "Kendaraan aktif", tone = BadgeTone.INFO, leadingDot = true)
        }
    }
}

// ---------------------------------------------------------------------------
// Floor availability
// ---------------------------------------------------------------------------

/**
 * Proportional bar of available / reserved / occupied slots (database counts).
 * Each segment also gets a text summary for screen readers.
 */
@Composable
fun AvailabilityBar(
    available: Int,
    reserved: Int,
    occupied: Int,
    modifier: Modifier = Modifier,
    muted: Boolean = false
) {
    val total = (available + reserved + occupied).coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(ParkFlowShape.pill)
            .background(AppSurfaceMuted)
            .semantics {
                contentDescription = "$available kosong, $reserved dipesan, $occupied terisi"
            }
    ) {
        if (available > 0) {
            Box(
                Modifier
                    .weight(available.toFloat() / total)
                    .fillMaxSize()
                    .background(if (muted) TextSecondary else StatusSuccess)
            )
        }
        if (reserved > 0) {
            Box(
                Modifier
                    .weight(reserved.toFloat() / total)
                    .fillMaxSize()
                    .background(if (muted) AppBorder else StatusWarning)
            )
        }
        if (occupied > 0) {
            Box(
                Modifier
                    .weight(occupied.toFloat() / total)
                    .fillMaxSize()
                    .background(if (muted) AppBorder else StatusError)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
fun FloorSelectionCard(
    summary: FloorSummary,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val disabled = summary.isClosed || summary.availableSlots == 0
    val tileColor by animateColorAsState(
        targetValue = when {
            disabled -> AppSurfaceMuted
            isSelected -> BrandPrimaryAction
            else -> BrandLightBlue
        },
        animationSpec = tween(ParkFlowMotion.Medium),
        label = "floorTile"
    )

    ParkFlowCard(
        onClick = onClick,
        enabled = !disabled,
        selected = isSelected && !disabled,
        color = if (disabled) AppSurfaceMuted else AppSurface,
        modifier = modifier
            .semantics {
                stateDescription = when {
                    summary.isClosed -> "Tutup"
                    summary.availableSlots == 0 -> "Penuh"
                    isSelected -> "Dipilih"
                    else -> "Tidak dipilih"
                }
            }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(ParkFlowShape.control)
                    .background(tileColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = summary.floor.code,
                    style = ParkFlowTextStyles.timerCompact,
                    color = when {
                        disabled -> TextSecondary
                        isSelected -> AppSurface
                        else -> BrandNavy
                    }
                )
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.floor.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (disabled) TextSecondary else TextPrimary
                )
                Text(
                    text = summary.floor.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.xs))
            when {
                summary.isClosed -> StatusBadge(text = "Tutup", tone = BadgeTone.NEUTRAL)
                summary.availableSlots == 0 -> StatusBadge(text = "Penuh", tone = BadgeTone.ERROR)
                else -> RadioButton(
                    selected = isSelected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = BrandPrimaryAction,
                        unselectedColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.md))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = if (summary.isClosed) "—" else "${summary.availableSlots}",
                style = ParkFlowTextStyles.timerCompact,
                color = when {
                    disabled -> TextSecondary
                    summary.availableSlots <= 5 -> StatusWarning
                    else -> StatusSuccess
                }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (summary.isClosed) "Lantai ditutup sementara" else "slot kosong dari ${summary.totalSlots}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xs))
        AvailabilityBar(
            available = summary.availableSlots,
            reserved = summary.reservedSlots,
            occupied = summary.occupiedSlots,
            muted = disabled
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xs))
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)) {
            LegendDot(color = if (disabled) TextSecondary else StatusSuccess, label = "Kosong ${summary.availableSlots}")
            LegendDot(color = if (disabled) AppBorder else StatusWarning, label = "Dipesan ${summary.reservedSlots}")
            LegendDot(color = if (disabled) AppBorder else StatusError, label = "Terisi ${summary.occupiedSlots}")
        }
    }
}

// ---------------------------------------------------------------------------
// Avatar
// ---------------------------------------------------------------------------

@Composable
fun UserAvatar(
    fullName: String,
    size: Dp = 48.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val initials = fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "PF" }

    Box(
        modifier = modifier
            .size(if (onClick != null && size < ParkFlowDimens.TouchTarget) ParkFlowDimens.TouchTarget else size)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(
                            onClickLabel = "Buka profil",
                            role = Role.Button,
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(BrandLightBlue)
                .border(2.dp, AppSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = BrandNavy,
                fontSize = (size.value * 0.36f).sp
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Payment
// ---------------------------------------------------------------------------

@Composable
fun PaymentMethodSelectorCards(
    selectedMethod: PaymentMethod,
    onSelectMethod: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
    ) {
        PaymentMethod.entries.forEach { method ->
            val selected = method == selectedMethod
            Surface(
                color = if (selected) BrandLightBlue else AppSurface,
                shape = ParkFlowShape.control,
                border = BorderStroke(
                    width = if (selected) ParkFlowDimens.FocusBorder else ParkFlowDimens.Hairline,
                    color = if (selected) BrandPrimaryAction else AppBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ParkFlowShape.control)
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { onSelectMethod(method) }
                    )
                    .testTag("payment_method_${method.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(MaterialTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(ParkFlowDimens.IconTile)
                            .clip(ParkFlowShape.control)
                            .background(if (selected) BrandPrimaryAction else BrandLightBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Payments,
                            contentDescription = null,
                            tint = if (selected) AppSurface else BrandPrimaryAction,
                            modifier = Modifier.size(ParkFlowDimens.IconMedium)
                        )
                    }
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = method.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = method.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    RadioButton(
                        selected = selected,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = BrandPrimaryAction,
                            unselectedColor = TextSecondary
                        )
                    )
                }
            }
        }
    }
}
