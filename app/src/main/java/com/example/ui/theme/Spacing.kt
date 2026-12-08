package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spacing scale: 4, 8, 12, 16, 20, 24, 32 dp. */
@Immutable
data class Spacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current

/** Fixed component sizes that are not spacing. */
object ParkFlowDimens {
    val TouchTarget = 48.dp
    val ButtonHeight = 52.dp
    val TopBarHeight = 64.dp
    val IconSmall = 16.dp
    val IconMedium = 20.dp
    val IconLarge = 24.dp
    val IconTile = 40.dp
    val ContentMaxWidth = 600.dp
    val FormMaxWidth = 520.dp
    val Hairline = 1.dp
    val FocusBorder = 2.dp
}

/** Corner radii: proportional, never more than 20 dp on containers. */
object ParkFlowRadius {
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
}

object ParkFlowShape {
    val chip = RoundedCornerShape(ParkFlowRadius.sm)
    val control = RoundedCornerShape(ParkFlowRadius.md)
    val card = RoundedCornerShape(ParkFlowRadius.lg)
    val sheet = RoundedCornerShape(topStart = ParkFlowRadius.xl, topEnd = ParkFlowRadius.xl)
    val tile = RoundedCornerShape(ParkFlowRadius.sm)
    val pill = RoundedCornerShape(percent = 50)
}

/** Motion durations (ms). All UI motion stays within 150–300 ms. */
object ParkFlowMotion {
    const val Short = 150
    const val Medium = 220
    const val Long = 300
}
