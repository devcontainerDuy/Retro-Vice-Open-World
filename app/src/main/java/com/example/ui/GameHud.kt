package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CameraMode
import com.example.game.DialogueLine
import com.example.game.DrivingControlMode
import com.example.game.HudSnapshot
import com.example.game.PortraitId
import com.example.game.SideContractType
import com.example.game.TimeOfDay
import com.example.game.WeaponType
import com.example.game.WorldMap
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CreamStucco
import com.example.ui.theme.LagoonMint
import com.example.ui.theme.OceanShallow
import com.example.ui.theme.RoadAsphalt
import com.example.ui.theme.SandWarm
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.SunsetPeach
import com.example.ui.theme.TwilightDeep
import com.example.ui.theme.TwilightNight
import com.example.ui.theme.TwilightSurface
import kotlin.math.hypot

/**
 * Landscape-optimized ergonomic HUD keeping the central road sightline wide open.
 */
@Composable
fun GameHud(
    hud: HudSnapshot,
    onJoystickChange: (Float, Float) -> Unit,
    onSteerLeftChange: (Boolean) -> Unit,
    onSteerRightChange: (Boolean) -> Unit,
    onGasChange: (Boolean) -> Unit,
    onBrakeChange: (Boolean) -> Unit,
    onTurboChange: (Boolean) -> Unit,
    onDriftChange: (Boolean) -> Unit,
    onFireChange: (Boolean) -> Unit,
    onCancelContract: () -> Unit,
    onCycleWeapon: () -> Unit,
    onOpenArsenal: () -> Unit,
    onEnterExitVehicle: () -> Unit,
    onDash: () -> Unit,
    onDodgeRoll: () -> Unit,
    onHorn: () -> Unit,
    onPulseWave: () -> Unit,
    onToggleCamera: () -> Unit,
    onCycleTime: () -> Unit,
    onCycleRadio: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenGarage: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPause: () -> Unit,
    onAdvanceDialogue: () -> Unit,
    onSkipDialogue: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        // === COMPACT LANDSCAPE TOP BAR ===
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            // Left: Radar + District + Mission chip side-by-side
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                MiniMapRadar(
                    hud = hud,
                    onClick = onOpenMap,
                    modifier = Modifier.testTag("minimap_button"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TwilightDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, LagoonMint.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = hud.districtName,
                            style = MaterialTheme.typography.labelSmall,
                            color = LagoonMint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    if (hud.activeMissionTitle != null) {
                        Surface(
                            onClick = onOpenMap,
                            shape = RoundedCornerShape(10.dp),
                            color = TwilightDeep.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.65f)),
                            modifier = Modifier.widthIn(max = 240.dp).testTag("mission_objective_pill"),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = hud.activeMissionTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SunsetGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    hud.missionTimerSec?.let { t ->
                                        val sec = t.toInt().coerceAtLeast(0)
                                        Text(
                                            text = "${sec}s",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (sec < 20) AlertRose else CreamStucco,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = buildString {
                                            append(hud.activeObjectiveLabel ?: "")
                                            hud.missionProgressText?.let { append(" ($it)") }
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp),
                                        color = CreamStucco,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("${hud.targetDistanceM}m", style = MaterialTheme.typography.labelSmall, color = LagoonMint)
                                }
                                hud.targetHealthRatio?.let { ratio ->
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth().height(4.dp).padding(top = 2.dp).clip(RoundedCornerShape(2.dp)),
                                        color = SunsetCoral,
                                        trackColor = TwilightSurface,
                                    )
                                }
                            }
                        }
                    }
                    hud.activeContract?.let { contract ->
                        val sec = contract.timeLeftSec.toInt().coerceAtLeast(0)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = TwilightDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, LagoonMint.copy(alpha = 0.78f)),
                            modifier = Modifier.widthIn(max = 240.dp).testTag("active_contract_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f, fill = false).padding(vertical = 3.dp)) {
                                    Text(
                                        text = "${contract.type.titleVi} • ${sec}s",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (sec < 12) AlertRose else LagoonMint,
                                        maxLines = 1,
                                    )
                                    val sub = when (contract.type) {
                                        SideContractType.DRIFT_CONTRACT -> "${contract.progressPoints}/${contract.targetPoints} điểm Drift"
                                        SideContractType.PARAMEDIC_CONTRACT -> "Chở về: ${contract.destLabel ?: "Bệnh Viện"}"
                                        SideContractType.DELIVERY_CONTRACT -> "Giao: ${contract.destLabel ?: "Đích"}"
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp),
                                        color = CreamStucco,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable { onCancelContract() }
                                        .testTag("cancel_contract_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hủy hợp đồng",
                                        tint = SunsetPeach,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                    hud.activeTurfWar?.let { tw ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TwilightDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, SunsetCoral.copy(alpha = 0.85f)),
                            modifier = Modifier.testTag("turf_war_chip"),
                        ) {
                            Text(
                                text = "Chiếm ${tw.turfName}: còn ${tw.remainingEnemies}/${tw.totalEnemies}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SunsetCoral,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    hud.activeSurvival?.let { sv ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TwilightDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color(0xFFC09BFF)),
                            modifier = Modifier.testTag("survival_wave_chip"),
                        ) {
                            Text(
                                text = "Sinh tồn Đợt ${sv.wave} • còn ${sv.remainingEnemies}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFC09BFF),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    if (hud.gpsPinX != null && hud.gpsPinY != null) {
                        Surface(
                            onClick = onOpenMap,
                            shape = RoundedCornerShape(8.dp),
                            color = TwilightDeep.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, Color(0xFF9BF6FF).copy(alpha = 0.8f)),
                            modifier = Modifier.testTag("gps_distance_chip"),
                        ) {
                            Text(
                                text = "GPS • ${hud.gpsDistanceM}m",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF9BF6FF),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            // Right: Cash, Vitals, Quick toggles row & Pause
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (hud.wantedStars > 0) {
                        WantedStarsBadge(
                            stars = hud.wantedStars,
                            modifier = Modifier.testTag("wanted_stars_row"),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TwilightDeep.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.65f)),
                    ) {
                        Text(
                            text = "$${hud.cash}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SunsetGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TwilightDeep.copy(alpha = 0.84f),
                        modifier = Modifier.width(74.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            MiniBar(hud.health / 100f, SunsetCoral)
                            MiniBar(hud.armor.toFloat() / hud.maxArmor.coerceAtLeast(1), LagoonMint)
                            MiniBar(hud.turbo.toFloat() / hud.maxTurbo.coerceAtLeast(1), SunsetGold)
                        }
                    }
                    QuickIconChip(
                        icon = Icons.Rounded.Inventory2,
                        contentDescription = "Kho vũ khí",
                        tint = SunsetCoral,
                        onClick = onOpenArsenal,
                        tag = "arsenal_button",
                    )
                    QuickIconChip(
                        icon = Icons.Rounded.CameraAlt,
                        contentDescription = "Chuyển góc nhìn",
                        tint = if (hud.cameraMode == CameraMode.ANGLED_3D) SunsetGold else LagoonMint,
                        onClick = onToggleCamera,
                        tag = "camera_toggle_button",
                    )
                    QuickIconChip(
                        icon = if (hud.timeOfDay == TimeOfDay.NIGHT_RAIN || hud.isRaining) Icons.Rounded.WaterDrop else Icons.Rounded.WbTwilight,
                        contentDescription = "Đổi thời tiết",
                        tint = if (hud.timeOfDay == TimeOfDay.NIGHT_RAIN || hud.isRaining) Color(0xFF9BF6FF) else SunsetPeach,
                        onClick = onCycleTime,
                        tag = "time_toggle_button",
                    )
                    QuickIconChip(
                        icon = Icons.Rounded.Radio,
                        contentDescription = "Đổi radio",
                        tint = LagoonMint,
                        onClick = onCycleRadio,
                        tag = "radio_toggle_button",
                    )
                    QuickIconChip(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Cài đặt chung",
                        tint = SunsetGold,
                        onClick = onOpenSettings,
                        tag = "hud_settings_button",
                    )
                    Surface(
                        onClick = onOpenPause,
                        shape = CircleShape,
                        color = TwilightSurface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, LagoonMint.copy(alpha = 0.65f)),
                        modifier = Modifier.size(48.dp).testTag("pause_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Tạm dừng", tint = CreamStucco, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                if (hud.chopperActive) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TwilightDeep.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SunsetCoral),
                    ) {
                        Text(
                            text = "TRỰC THĂNG TRUY ĐUỔI!",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = SunsetCoral,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                if (hud.showFpsCounter) {
                    val fpsColor = when {
                        hud.currentFps >= 42 -> SuccessMint
                        hud.currentFps >= 28 -> SunsetGold
                        else -> SunsetCoral
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TwilightDeep.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, fpsColor.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("hud_fps_badge"),
                    ) {
                        Text(
                            text = "${hud.currentFps} FPS • ${hud.graphicsQuality.shortLabelVi}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = fpsColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        // === LIVE DRIFT COMBO BADGE (Top Center) ===
        AnimatedVisibility(
            visible = hud.isDrifting,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TwilightDeep.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, LagoonMint),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.drift_combo_label)} x${hud.driftMultiplier}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SunsetGold,
                    )
                    Text(
                        text = "${hud.driftScore}",
                        style = MaterialTheme.typography.titleMedium,
                        color = LagoonMint,
                    )
                    if (hud.isRaining) {
                        Text(
                            text = "TRƠN +25%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF9BF6FF),
                        )
                    }
                }
            }
        }

        // === MISSION BANNER TOAST ===
        AnimatedVisibility(
            visible = hud.bannerTitle != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 54.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (hud.bannerIsFailure) AlertRose.copy(alpha = 0.94f) else TwilightDeep.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, if (hud.bannerIsFailure) CreamStucco else SunsetGold),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = hud.bannerTitle ?: "",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (hud.bannerIsFailure) TwilightNight else SunsetGold,
                        )
                        hud.bannerSubtitle?.let { sub ->
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                color = if (hud.bannerIsFailure) TwilightNight else CreamStucco,
                            )
                        }
                    }
                    hud.bannerReward?.let { reward ->
                        Text(text = "+$$reward", style = MaterialTheme.typography.titleLarge, color = SuccessMint)
                    }
                }
            }
        }

        // === BOTTOM LANDSCAPE THUMB CONTROLS ===
        if (hud.activeDialogue == null) {
            val useButtonDriving = hud.inVehicle && hud.drivingControlMode == DrivingControlMode.BUTTONS
            // Left thumb: Switchable Joystick or Left/Right steer buttons
            if (useButtonDriving) {
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 6.dp, start = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ActionHoldButton(
                        label = "TRÁI",
                        color = LagoonMint,
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onPressedChange = onSteerLeftChange,
                        tag = "steer_left_button",
                        minWidthDp = 76,
                        heightDp = 62,
                    )
                    ActionHoldButton(
                        label = "PHẢI",
                        color = LagoonMint,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onPressedChange = onSteerRightChange,
                        tag = "steer_right_button",
                        minWidthDp = 76,
                        heightDp = 62,
                    )
                }
            } else {
                VirtualJoystick(
                    onVectorChange = onJoystickChange,
                    modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 2.dp, start = 2.dp).testTag("virtual_joystick"),
                )
            }

            // Bottom center contextual chips (Garage / Armory / Enter car)
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hud.nearGarage) {
                    Button(
                        onClick = onOpenGarage,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LagoonMint, contentColor = TwilightNight),
                        modifier = Modifier.height(48.dp).testTag("open_garage_button"),
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("XƯỞNG XE", style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (hud.nearArmory) {
                    Button(
                        onClick = onOpenArsenal,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetGold, contentColor = TwilightNight),
                        modifier = Modifier.height(48.dp).testTag("open_armory_button"),
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("KHO VŨ KHÍ", style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (!hud.inVehicle && hud.nearVehicleName != null) {
                    Button(
                        onClick = onEnterExitVehicle,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                        modifier = Modifier.height(48.dp).testTag("enter_vehicle_button"),
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("${stringResource(R.string.btn_enter_car)} • ${hud.nearVehicleName}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Right thumb: Ergonomic landscape Weapon + Action cluster
            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 2.dp, end = 2.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Active weapon chip + speedometer
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (hud.inVehicle) {
                        Surface(
                            onClick = onHorn,
                            shape = RoundedCornerShape(10.dp),
                            color = TwilightDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.7f)),
                            modifier = Modifier.size(48.dp).testTag("horn_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = "Bấm còi", tint = SunsetGold, modifier = Modifier.size(18.dp))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TwilightDeep.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, SunsetPeach.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = "${hud.speedKmh} km/h",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SunsetPeach,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }

                    // Tap to cycle weapon (with crisp pixel-art weapon icon)
                    Surface(
                        onClick = onCycleWeapon,
                        shape = RoundedCornerShape(10.dp),
                        color = TwilightDeep.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, hud.equippedWeapon.color.copy(alpha = 0.85f)),
                        modifier = Modifier.height(48.dp).testTag("weapon_switch_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            WeaponPixelArt(
                                weapon = hud.equippedWeapon,
                                modifier = Modifier.width(34.dp).height(18.dp),
                            )
                            Text(hud.equippedWeapon.shortName, style = MaterialTheme.typography.labelSmall, color = hud.equippedWeapon.color)
                            val ammoText = if (hud.equippedWeapon == WeaponType.PIXEL_PISTOL || hud.equippedWeapon.isMelee) "∞" else "${hud.currentAmmo}"
                            Text(ammoText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CreamStucco)
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Đổi vũ khí", tint = hud.equippedWeapon.color.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                        }
                    }
                    if (useButtonDriving) {
                        ActionTapButton(
                            label = stringResource(R.string.btn_exit_car),
                            icon = Icons.Rounded.ExitToApp,
                            color = TwilightSurface.copy(alpha = 0.94f),
                            contentColor = CreamStucco,
                            onClick = onEnterExitVehicle,
                            tag = "exit_vehicle_button",
                        )
                        ActionHoldButton(
                            label = stringResource(R.string.btn_fire),
                            color = SunsetCoral,
                            icon = Icons.Rounded.GpsFixed,
                            onPressedChange = onFireChange,
                            tag = "fire_button",
                        )
                    }
                }

                // Bottom action row
                if (hud.inVehicle) {
                    if (useButtonDriving) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            ActionHoldButton(
                                label = stringResource(R.string.btn_drift),
                                color = LagoonMint,
                                onPressedChange = onDriftChange,
                                tag = "drift_button",
                                minWidthDp = 66,
                                heightDp = 54,
                            )
                            ActionHoldButton(
                                label = stringResource(R.string.btn_turbo),
                                color = SunsetGold,
                                icon = Icons.Rounded.Bolt,
                                onPressedChange = onTurboChange,
                                tag = "turbo_button",
                                minWidthDp = 72,
                                heightDp = 54,
                            )
                            ActionHoldButton(
                                label = stringResource(R.string.btn_brake),
                                color = SunsetCoral,
                                onPressedChange = onBrakeChange,
                                tag = "brake_button",
                                minWidthDp = 70,
                                heightDp = 58,
                            )
                            ActionHoldButton(
                                label = stringResource(R.string.btn_gas),
                                color = SuccessMint,
                                onPressedChange = onGasChange,
                                tag = "gas_button",
                                minWidthDp = 82,
                                heightDp = 58,
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            ActionTapButton(
                                label = stringResource(R.string.btn_exit_car),
                                icon = Icons.Rounded.ExitToApp,
                                color = TwilightSurface.copy(alpha = 0.94f),
                                contentColor = CreamStucco,
                                onClick = onEnterExitVehicle,
                                tag = "exit_vehicle_button",
                            )
                            ActionHoldButton(
                                label = stringResource(R.string.btn_drift),
                                color = LagoonMint,
                                onPressedChange = onDriftChange,
                                tag = "drift_button",
                            )
                            ActionHoldButton(
                                label = stringResource(R.string.btn_turbo),
                                color = SunsetGold,
                                icon = Icons.Rounded.Bolt,
                                onPressedChange = onTurboChange,
                                tag = "turbo_button",
                            )
                            ActionHoldButton(
                                label = stringResource(R.string.btn_fire),
                                color = SunsetCoral,
                                icon = Icons.Rounded.GpsFixed,
                                onPressedChange = onFireChange,
                                tag = "fire_button",
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        ActionTapButton(
                            label = stringResource(R.string.btn_wave),
                            icon = Icons.Rounded.GraphicEq,
                            color = if (hud.waveReady) SunsetGold else TwilightSurface,
                            contentColor = if (hud.waveReady) TwilightNight else CreamStucco.copy(alpha = 0.5f),
                            onClick = onPulseWave,
                            tag = "pulse_wave_button",
                        )
                        ActionTapButton(
                            label = "NÉ",
                            icon = Icons.Rounded.Replay,
                            color = if (hud.rollReady) Color(0xFF9BF6FF) else TwilightSurface,
                            contentColor = if (hud.rollReady) TwilightNight else CreamStucco.copy(alpha = 0.5f),
                            onClick = onDodgeRoll,
                            tag = "dodge_roll_button",
                        )
                        ActionTapButton(
                            label = stringResource(R.string.btn_dash),
                            icon = Icons.Rounded.DirectionsRun,
                            color = if (hud.dashReady) LagoonMint else TwilightSurface,
                            contentColor = if (hud.dashReady) TwilightNight else CreamStucco.copy(alpha = 0.5f),
                            onClick = onDash,
                            tag = "dash_button",
                        )
                        ActionHoldButton(
                            label = stringResource(R.string.btn_fire),
                            color = SunsetCoral,
                            icon = Icons.Rounded.GpsFixed,
                            onPressedChange = onFireChange,
                            tag = "fire_button",
                        )
                    }
                }
            }
        }

        // === STORY DIALOGUE OVERLAY CARD ===
        hud.activeDialogue?.let { line ->
            DialogueOverlayCard(
                line = line,
                index = hud.dialogueIndex,
                total = hud.dialogueTotal,
                onNext = onAdvanceDialogue,
                onSkip = onSkipDialogue,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun MiniMapRadar(hud: HudSnapshot, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = TwilightDeep.copy(alpha = 0.9f),
        border = BorderStroke(1.5.dp, LagoonMint.copy(alpha = 0.7f)),
        modifier = modifier.size(76.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val sx = size.width / WorldMap.WORLD_WIDTH
            val sy = size.height / WorldMap.WORLD_HEIGHT
            drawRect(OceanShallow, Offset.Zero, Size(WorldMap.OCEAN_EDGE_X * sx, size.height))
            drawRect(SandWarm, Offset(WorldMap.OCEAN_EDGE_X * sx, 0f), Size((WorldMap.BEACH_EDGE_X - WorldMap.OCEAN_EDGE_X) * sx, size.height))
            for (r in WorldMap.roads) {
                drawRect(RoadAsphalt, Offset(r.x * sx, r.y * sy), Size((r.w * sx).coerceAtLeast(2f), (r.h * sy).coerceAtLeast(2f)))
            }
            drawCircle(LagoonMint, radius = 3.2f, center = Offset(WorldMap.garage.x * sx, WorldMap.garage.y * sy))
            drawCircle(Color(0xFFC09BFF), radius = 3f, center = Offset(WorldMap.armory.x * sx, WorldMap.armory.y * sy))
            if (hud.targetX != null && hud.targetY != null) {
                drawCircle(SunsetGold, radius = 4.5f, center = Offset(hud.targetX * sx, hud.targetY * sy))
            }
            if (hud.gpsPinX != null && hud.gpsPinY != null) {
                drawCircle(Color(0xFF9BF6FF), radius = 4.5f, center = Offset(hud.gpsPinX * sx, hud.gpsPinY * sy))
            }
            drawCircle(SunsetCoral, radius = 3.8f, center = Offset(hud.playerX * sx, hud.playerY * sy))
            drawCircle(CreamStucco, radius = 1.6f, center = Offset(hud.playerX * sx, hud.playerY * sy))
        }
    }
}

@Composable
private fun MiniBar(progress: Float, color: Color) {
    Box(
        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(TwilightSurface),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(4.dp).clip(RoundedCornerShape(2.dp)).background(color),
        )
    }
}

@Composable
private fun QuickIconChip(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = TwilightDeep.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
        modifier = Modifier.size(48.dp).testTag(tag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun VirtualJoystick(
    onVectorChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 105f

    Box(
        modifier = modifier
            .size(126.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    fun update(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx) delta * (maxRadiusPx / dist) else delta
                        knobOffset = clamped
                        onVectorChange(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    }
                    update(down.position)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null && change.pressed) {
                            update(change.position)
                            change.consume()
                        } else {
                            break
                        }
                    } while (true)
                    knobOffset = Offset.Zero
                    onVectorChange(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(TwilightDeep.copy(alpha = 0.56f), radius = size.minDimension * 0.46f, center = c)
            drawCircle(
                LagoonMint.copy(alpha = 0.65f),
                radius = size.minDimension * 0.46f,
                center = c,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
            )
            drawCircle(CreamStucco.copy(alpha = 0.35f), radius = 3.5f, center = Offset(c.x, c.y - size.minDimension * 0.35f))
            drawCircle(CreamStucco.copy(alpha = 0.35f), radius = 3.5f, center = Offset(c.x, c.y + size.minDimension * 0.35f))
            drawCircle(CreamStucco.copy(alpha = 0.35f), radius = 3.5f, center = Offset(c.x - size.minDimension * 0.35f, c.y))
            drawCircle(CreamStucco.copy(alpha = 0.35f), radius = 3.5f, center = Offset(c.x + size.minDimension * 0.35f, c.y))

            val knobCenter = c + knobOffset * 0.45f
            drawCircle(SunsetCoral.copy(alpha = 0.92f), radius = size.minDimension * 0.21f, center = knobCenter)
            drawCircle(SunsetGold.copy(alpha = 0.72f), radius = size.minDimension * 0.14f, center = knobCenter)
        }
    }
}

@Composable
private fun ActionHoldButton(
    label: String,
    color: Color,
    icon: ImageVector? = null,
    onPressedChange: (Boolean) -> Unit,
    tag: String,
    minWidthDp: Int = 72,
    heightDp: Int = 52,
) {
    var pressed by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (pressed) color else TwilightDeep.copy(alpha = 0.9f),
        border = BorderStroke(2.dp, color),
        modifier = Modifier
            .height(heightDp.dp)
            .widthIn(min = minWidthDp.dp)
            .testTag(tag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressedChange(true)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.none { it.pressed }) break
                    } while (true)
                    pressed = false
                    onPressedChange(false)
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = label, tint = if (pressed) TwilightNight else color, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(3.dp))
            }
            Text(text = label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (pressed) TwilightNight else color)
        }
    }
}

@Composable
private fun ActionTapButton(
    label: String,
    icon: ImageVector,
    color: Color,
    contentColor: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = color,
        border = BorderStroke(1.5.dp, CreamStucco.copy(alpha = 0.25f)),
        modifier = Modifier.height(50.dp).widthIn(min = 70.dp).testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = contentColor)
        }
    }
}

@Composable
private fun DialogueOverlayCard(
    line: DialogueLine,
    index: Int,
    total: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val portraitRes = when (line.portrait) {
        PortraitId.MINH -> R.drawable.img_portrait_minh_1797920446116
        PortraitId.LINH -> R.drawable.img_portrait_linh_1797920444967
        PortraitId.VICTOR -> R.drawable.img_portrait_victor_1797920446256
        PortraitId.KHAI -> R.drawable.img_portrait_victor_1797920446256
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightDeep.copy(alpha = 0.96f),
        border = BorderStroke(2.dp, SunsetCoral.copy(alpha = 0.85f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .clickable { onNext() }
            .testTag("dialogue_card"),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val portraitBitmap = rememberSampledImageBitmap(
                resId = portraitRes,
                reqWidth = 128,
                reqHeight = 128,
            )
            if (portraitBitmap != null) {
                Image(
                    bitmap = portraitBitmap,
                    contentDescription = line.speaker,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(TwilightSurface),
                )
            } else {
                Box(
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(TwilightSurface),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(line.speaker, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SunsetGold)
                    Text("${index + 1}/$total", style = MaterialTheme.typography.labelSmall, color = LagoonMint)
                }
                Text(text = line.text, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = CreamStucco)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = Alignment.End) {
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                    modifier = Modifier.height(48.dp).testTag("next_dialogue_button"),
                ) {
                    Text(stringResource(R.string.next_dialogue), style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.height(48.dp).testTag("skip_dialogue_button"),
                ) {
                    Text(stringResource(R.string.skip_dialogue), color = SunsetPeach, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/**
 * Polished 1986 Vice City retro wanted stars badge with faceted glowing Canvas stars.
 */
@Composable
private fun WantedStarsBadge(
    stars: Int,
    modifier: Modifier = Modifier,
) {
    val highHeat = stars >= 4
    val borderColor = if (highHeat) SunsetCoral else SunsetGold.copy(alpha = 0.85f)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = TwilightDeep.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(5) { idx ->
                val active = idx < stars
                val fillTop = when {
                    !active -> Color(0xFF33274D)
                    highHeat -> Color(0xFFFF6B8B)
                    stars >= 3 -> Color(0xFFFFB36B)
                    else -> Color(0xFFFFE596)
                }
                val fillCore = when {
                    !active -> Color(0xFF281E3E)
                    highHeat -> Color(0xFFFFE0E8)
                    else -> Color(0xFFFFF8DF)
                }
                val rim = when {
                    !active -> Color(0xFF5A487A)
                    highHeat -> Color(0xFFFF3860)
                    else -> Color(0xFFFFB347)
                }
                Canvas(modifier = Modifier.size(19.dp)) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.52f
                    val outerR = size.minDimension * 0.46f
                    val innerR = outerR * 0.44f

                    if (active) {
                        drawCircle(
                            color = rim.copy(alpha = 0.34f),
                            radius = outerR * 1.18f,
                            center = Offset(cx, cy),
                        )
                    }

                    val path = Path()
                    val step = Math.PI / 5.0
                    var angle = -Math.PI / 2.0
                    for (p in 0 until 10) {
                        val r = if (p % 2 == 0) outerR else innerR
                        val px = cx + (kotlin.math.cos(angle) * r).toFloat()
                        val py = cy + (kotlin.math.sin(angle) * r).toFloat()
                        if (p == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        angle += step
                    }
                    path.close()

                    // Soft dark shadow for crisp contrast
                    drawPath(path = path, color = fillTop)
                    if (active) {
                        // Smaller bright inner star facet for 3D enamel look
                        val innerPath = Path()
                        var ia = -Math.PI / 2.0
                        val iOuter = outerR * 0.60f
                        val iInner = innerR * 0.58f
                        for (p in 0 until 10) {
                            val r = if (p % 2 == 0) iOuter else iInner
                            val px = cx + (kotlin.math.cos(ia) * r).toFloat()
                            val py = cy + (kotlin.math.sin(ia) * r).toFloat()
                            if (p == 0) innerPath.moveTo(px, py) else innerPath.lineTo(px, py)
                            ia += step
                        }
                        innerPath.close()
                        drawPath(path = innerPath, color = fillCore)
                    }
                    drawPath(
                        path = path,
                        color = rim,
                        style = Stroke(width = if (active) 2.2f else 1.5f),
                    )
                    if (active) {
                        // Tiny sparkling highlight dot
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = 1.6f,
                            center = Offset(cx - outerR * 0.16f, cy - outerR * 0.24f),
                        )
                    }
                }
            }
        }
    }
}
