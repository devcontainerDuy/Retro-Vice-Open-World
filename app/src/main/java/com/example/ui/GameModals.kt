package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CameraMode
import com.example.game.CarUpgradeStat
import com.example.game.CarUpgrades
import com.example.game.DriftSmokeColor
import com.example.game.DrivingControlMode
import com.example.game.FpsTarget
import com.example.game.GraphicsQuality
import com.example.game.HudSnapshot
import com.example.game.MissionCatalog
import com.example.game.MissionDef
import com.example.game.RadioStation
import com.example.game.SideContractType
import com.example.game.VehicleType
import com.example.game.WeaponType
import com.example.game.WorldMap
import com.example.ui.theme.CreamStucco
import com.example.ui.theme.GrassSoft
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

@Composable
fun ModalBackdrop(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBC161026))
            .clickable { onDismiss() }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.clickable(enabled = false) {}) {
            content()
        }
    }
}

@Composable
fun PauseModal(
    hud: HudSnapshot,
    onResume: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenArsenal: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleCamera: () -> Unit,
    onCycleTime: () -> Unit,
    onSelectRadio: (RadioStation) -> Unit,
    onToggleSfx: () -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onSelectFpsTarget: (FpsTarget) -> Unit,
    onToggleShowFps: () -> Unit,
    onSelectDrivingControl: (DrivingControlMode) -> Unit,
    onSave: () -> Unit,
    onRestartMission: () -> Unit,
    onMainMenu: () -> Unit,
) {
    ModalBackdrop(onDismiss = onResume) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TwilightDeep,
            border = BorderStroke(2.dp, LagoonMint.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.title_pause), style = MaterialTheme.typography.headlineMedium, color = SunsetGold)
                        BadgeStat("${hud.completedMissionCount}/${hud.totalMissionCount} NV", SunsetGold)
                        BadgeStat("${hud.collectedCassetteCount}/${hud.totalCassetteCount} Băng", LagoonMint)
                        BadgeStat("$${hud.cash}", SunsetPeach)
                    }
                    IconButton(onClick = onResume, modifier = Modifier.testTag("close_pause_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = CreamStucco)
                    }
                }

                // Primary landscape row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onResume,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                        modifier = Modifier.weight(1.2f).height(48.dp).testTag("resume_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(onClick = onOpenMap, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_map_button")) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bản đồ", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = onOpenMissions, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_missions_button")) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nhiệm vụ", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = onOpenArsenal, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_arsenal_button")) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kho đồ", style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Settings & Radio row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onToggleCamera, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_camera_toggle")) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (hud.cameraMode == CameraMode.ANGLED_3D) "3D Nghiêng" else "2D Trên", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = onCycleTime, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_time_toggle")) {
                        Icon(Icons.Rounded.WbTwilight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(hud.timeOfDay.labelVi, style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier.size(48.dp).background(TwilightSurface, RoundedCornerShape(10.dp)).testTag("pause_sfx_toggle"),
                    ) {
                        Icon(
                            imageVector = if (hud.sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Âm hiệu",
                            tint = if (hud.sfxEnabled) LagoonMint else SunsetCoral,
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Radio, contentDescription = null, tint = SunsetPeach, modifier = Modifier.size(18.dp))
                    RadioStation.entries.forEach { st ->
                        val active = hud.radioStation == st
                        Surface(
                            onClick = { onSelectRadio(st) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SunsetPeach else TwilightSurface,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("radio_${st.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(st.labelVi, style = MaterialTheme.typography.labelSmall, color = if (active) TwilightNight else CreamStucco, maxLines = 1)
                            }
                        }
                    }
                }

                // Graphics quality selector (4 presets)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, contentDescription = stringResource(R.string.graphics_label), tint = LagoonMint, modifier = Modifier.size(18.dp))
                    GraphicsQuality.entries.forEach { quality ->
                        val active = hud.graphicsQuality == quality
                        val label = when (quality) {
                            GraphicsQuality.ULTRA_LOW -> stringResource(R.string.graphics_ultra_low)
                            GraphicsQuality.LOW -> stringResource(R.string.graphics_low)
                            GraphicsQuality.MEDIUM -> stringResource(R.string.graphics_medium)
                            GraphicsQuality.HIGH -> stringResource(R.string.graphics_high)
                        }
                        Surface(
                            onClick = { onSelectGraphics(quality) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) LagoonMint else TwilightSurface,
                            border = if (active) BorderStroke(1.5.dp, CreamStucco.copy(alpha = 0.7f)) else null,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("gfx_${quality.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                    color = if (active) TwilightNight else CreamStucco,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // FPS cap selector + Show FPS toggle
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Speed, contentDescription = stringResource(R.string.fps_label), tint = SunsetGold, modifier = Modifier.size(18.dp))
                    FpsTarget.entries.forEach { target ->
                        val active = hud.fpsTarget == target
                        val label = if (target == FpsTarget.AUTO) {
                            stringResource(R.string.fps_auto)
                        } else {
                            target.labelVi
                        }
                        Surface(
                            onClick = { onSelectFpsTarget(target) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SunsetGold else TwilightSurface,
                            border = if (active) BorderStroke(1.5.dp, CreamStucco.copy(alpha = 0.7f)) else null,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("fps_${target.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                    color = if (active) TwilightNight else CreamStucco,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onToggleShowFps,
                        shape = RoundedCornerShape(10.dp),
                        color = if (hud.showFpsCounter) SuccessMint.copy(alpha = 0.9f) else TwilightSurface,
                        modifier = Modifier.height(48.dp).testTag("toggle_show_fps"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (hud.showFpsCounter) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = stringResource(R.string.show_fps),
                                tint = if (hud.showFpsCounter) TwilightNight else CreamStucco,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "FPS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (hud.showFpsCounter) TwilightNight else CreamStucco,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Driving control mode selector (Joystick vs Buttons)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Gamepad, contentDescription = "Điều khiển lái", tint = SunsetCoral, modifier = Modifier.size(18.dp))
                    DrivingControlMode.entries.forEach { mode ->
                        val active = hud.drivingControlMode == mode
                        val label = if (mode == DrivingControlMode.JOYSTICK) {
                            stringResource(R.string.control_joystick)
                        } else {
                            stringResource(R.string.control_buttons)
                        }
                        Surface(
                            onClick = { onSelectDrivingControl(mode) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SunsetCoral else TwilightSurface,
                            border = if (active) BorderStroke(1.5.dp, CreamStucco.copy(alpha = 0.7f)) else null,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("ctrl_${mode.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Lái: $label",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                    color = if (active) TwilightNight else CreamStucco,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1.1f).height(48.dp).testTag("pause_settings_button")) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp), tint = SunsetGold)
                        Spacer(Modifier.width(4.dp))
                        Text("Cài đặt", style = MaterialTheme.typography.labelMedium, color = SunsetGold)
                    }
                    OutlinedButton(onClick = onSave, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_save_button")) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Lưu", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = onRestartMission, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_restart_button")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Làm lại NV", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = onMainMenu, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_menu_button")) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Menu chính", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun ArsenalModal(
    hud: HudSnapshot,
    onBuyOrEquip: (WeaponType) -> Unit,
    onRefillAmmo: (WeaponType) -> Unit,
    onClose: () -> Unit,
) {
    ModalBackdrop(onDismiss = onClose) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TwilightDeep,
            border = BorderStroke(2.dp, SunsetCoral.copy(alpha = 0.8f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = SunsetCoral)
                        Text(stringResource(R.string.title_arsenal), style = MaterialTheme.typography.titleLarge, color = SunsetGold)
                        BadgeStat("$${hud.cash}", SunsetPeach)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_arsenal_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = CreamStucco)
                    }
                }

                // 2-column scrollable grid for all 6 retro pixel-art weapons
                val rows = WeaponType.entries.chunked(2)
                rows.forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { weapon ->
                            val unlocked = weapon in hud.unlockedWeapons
                            val equipped = hud.equippedWeapon == weapon
                            val isInfinite = weapon == WeaponType.PIXEL_PISTOL || weapon.isMelee
                            val ammo = hud.weaponAmmoMap[weapon] ?: if (isInfinite) 999 else 0
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (equipped) TwilightSurface else TwilightNight.copy(alpha = 0.72f),
                                border = BorderStroke(1.5.dp, if (equipped) weapon.color else TwilightSurface),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(56.dp)
                                                .height(32.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(TwilightDeep),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            WeaponPixelArt(weapon = weapon, modifier = Modifier.width(48.dp).height(24.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(weapon.displayName, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = weapon.color, maxLines = 1)
                                            val ammoLabel = if (isInfinite) stringResource(R.string.weapon_unlimited) else "$ammo/${weapon.maxAmmo}"
                                            Text(ammoLabel, style = MaterialTheme.typography.labelSmall, color = CreamStucco)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Sát thương: ${weapon.damage.toInt()}${if (weapon.pellets > 1) "x${weapon.pellets}" else ""}", style = MaterialTheme.typography.labelSmall, color = SunsetPeach)
                                        Text("Tầm: ${weapon.range.toInt()}m", style = MaterialTheme.typography.labelSmall, color = LagoonMint)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onBuyOrEquip(weapon) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = when {
                                                    equipped -> SuccessMint
                                                    unlocked -> LagoonMint
                                                    else -> SunsetCoral
                                                },
                                                contentColor = TwilightNight,
                                            ),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("weapon_btn_${weapon.name.lowercase()}"),
                                        ) {
                                            val label = when {
                                                equipped -> stringResource(R.string.btn_equipped)
                                                unlocked -> stringResource(R.string.btn_equip)
                                                else -> "${stringResource(R.string.btn_buy)} $${weapon.price}"
                                            }
                                            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                        if (unlocked && !isInfinite) {
                                            OutlinedButton(
                                                onClick = { onRefillAmmo(weapon) },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.height(48.dp).testTag("refill_${weapon.name.lowercase()}"),
                                            ) {
                                                Text("+${weapon.ammoPackSize} $${weapon.ammoPrice}", style = MaterialTheme.typography.labelSmall, color = SunsetGold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionLogModal(
    completedIds: Set<Int>,
    activeMissionId: Int?,
    activeContractType: SideContractType?,
    onStartMission: (Int) -> Unit,
    onStartContract: (SideContractType) -> Unit,
    onClose: () -> Unit,
) {
    ModalBackdrop(onDismiss = onClose) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TwilightDeep,
            border = BorderStroke(2.dp, SunsetCoral.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 660.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.title_missions), style = MaterialTheme.typography.titleLarge, color = SunsetGold)
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_missions_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = CreamStucco)
                    }
                }

                // 3 repeatable side contracts row (Drift, Delivery, Paramedic)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val driftActive = activeContractType == SideContractType.DRIFT_CONTRACT
                    val deliveryActive = activeContractType == SideContractType.DELIVERY_CONTRACT
                    val paramedicActive = activeContractType == SideContractType.PARAMEDIC_CONTRACT
                    Surface(
                        onClick = { onStartContract(SideContractType.DRIFT_CONTRACT) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (driftActive) LagoonMint.copy(alpha = 0.22f) else TwilightSurface,
                        border = BorderStroke(1.5.dp, LagoonMint.copy(alpha = if (driftActive) 1f else 0.55f)),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("start_contract_drift"),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = LagoonMint, modifier = Modifier.size(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Đua Drift", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = LagoonMint, maxLines = 1)
                                Text("+$${SideContractType.DRIFT_CONTRACT.rewardCash}", style = MaterialTheme.typography.labelSmall, color = CreamStucco, maxLines = 1)
                            }
                        }
                    }
                    Surface(
                        onClick = { onStartContract(SideContractType.DELIVERY_CONTRACT) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (deliveryActive) SunsetGold.copy(alpha = 0.22f) else TwilightSurface,
                        border = BorderStroke(1.5.dp, SunsetGold.copy(alpha = if (deliveryActive) 1f else 0.55f)),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("start_contract_delivery"),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Giao hàng", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SunsetGold, maxLines = 1)
                                Text("+$${SideContractType.DELIVERY_CONTRACT.rewardCash}", style = MaterialTheme.typography.labelSmall, color = CreamStucco, maxLines = 1)
                            }
                        }
                    }
                    Surface(
                        onClick = { onStartContract(SideContractType.PARAMEDIC_CONTRACT) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (paramedicActive) SunsetCoral.copy(alpha = 0.22f) else TwilightSurface,
                        border = BorderStroke(1.5.dp, SunsetCoral.copy(alpha = if (paramedicActive) 1f else 0.55f)),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("start_contract_paramedic"),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = SunsetCoral, modifier = Modifier.size(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Cứu thương", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SunsetCoral, maxLines = 1)
                                Text("+$${SideContractType.PARAMEDIC_CONTRACT.rewardCash}", style = MaterialTheme.typography.labelSmall, color = CreamStucco, maxLines = 1)
                            }
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp),
                ) {
                    items(MissionCatalog.storyMissions) { mission: MissionDef ->
                        val done = completedIds.contains(mission.id)
                        val active = activeMissionId == mission.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) TwilightSurface else TwilightNight.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    active -> SunsetGold
                                    done -> SuccessMint.copy(alpha = 0.6f)
                                    else -> TwilightSurface
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(mission.chapterTitle, style = MaterialTheme.typography.labelSmall, color = SunsetPeach)
                                        if (done) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Đã xong", tint = SuccessMint, modifier = Modifier.size(15.dp))
                                        }
                                        Text("+$${mission.rewardCash}", style = MaterialTheme.typography.labelSmall, color = SunsetGold)
                                    }
                                    Text(mission.title, style = MaterialTheme.typography.titleMedium, color = CreamStucco)
                                    Text(mission.subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = CreamStucco.copy(alpha = 0.8f))
                                }

                                Button(
                                    onClick = { onStartMission(mission.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) SunsetGold else LagoonMint,
                                        contentColor = TwilightNight,
                                    ),
                                    modifier = Modifier.height(48.dp).testTag("start_mission_${mission.id}"),
                                ) {
                                    Text(if (done) "Chơi lại" else "Chọn", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GarageModal(
    hud: HudSnapshot,
    onPreviewColor: (Int) -> Unit,
    onRepairAndPaint: () -> Unit,
    onClearHeat: () -> Unit,
    onUpgradeStat: (CarUpgradeStat) -> Unit,
    onSelectDriftSmoke: (Int) -> Unit,
    onTestHorn: () -> Unit,
    onBuyOrSelectVehicle: (VehicleType) -> Unit,
    onClose: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val showroomCars = remember { VehicleType.entries.filter { it.inShowroom } }

    ModalBackdrop(onDismiss = onClose) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TwilightDeep,
            border = BorderStroke(2.dp, LagoonMint.copy(alpha = 0.85f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Build, contentDescription = null, tint = LagoonMint)
                        Text(stringResource(R.string.garage_title), style = MaterialTheme.typography.titleLarge, color = LagoonMint)
                        BadgeStat("$${hud.cash}", SunsetGold)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_garage_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = CreamStucco)
                    }
                }

                // 3 compact Garage tabs
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val tabs = listOf(
                        stringResource(R.string.garage_tab_paint) to "garage_tab_paint",
                        stringResource(R.string.garage_tab_upgrade) to "garage_tab_upgrade",
                        stringResource(R.string.garage_tab_showroom) to "garage_tab_showroom",
                    )
                    tabs.forEachIndexed { idx, (title, tag) ->
                        val active = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) LagoonMint else TwilightSurface,
                            modifier = Modifier.weight(1f).height(48.dp).testTag(tag),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                    color = if (active) TwilightNight else CreamStucco,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            WorldMap.carPaintSwatches.forEachIndexed { idx, (primary, accent) ->
                                val selected = hud.carColorIndex == idx
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(primary)
                                        .border(if (selected) 3.dp else 1.5.dp, if (selected) SunsetGold else accent, CircleShape)
                                        .clickable { onPreviewColor(idx) }
                                        .testTag("swatch_$idx"),
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRepairAndPaint,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("garage_repair_button"),
                            ) {
                                Text(stringResource(R.string.garage_repair_paint), style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onClearHeat,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("garage_clear_heat_button"),
                            ) {
                                Text(stringResource(R.string.garage_clear_heat), style = MaterialTheme.typography.labelMedium, color = LagoonMint)
                            }
                        }
                        // Colored Drift Smoke & Retro Horn test row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Khói Drift:", style = MaterialTheme.typography.labelSmall, color = SunsetPeach)
                            DriftSmokeColor.entries.forEachIndexed { idx, smoke ->
                                val selected = hud.driftSmokeIndex == idx
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onSelectDriftSmoke(idx) }
                                        .testTag("smoke_swatch_$idx"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(smoke.color)
                                            .border(if (selected) 3.dp else 1.5.dp, if (selected) SunsetGold else TwilightSurface, CircleShape),
                                    )
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            OutlinedButton(onClick = onTestHorn, modifier = Modifier.height(48.dp).testTag("garage_horn_test")) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp), tint = SunsetGold)
                                Spacer(Modifier.width(4.dp))
                                Text("Còi hú", style = MaterialTheme.typography.labelSmall, color = SunsetGold)
                            }
                        }
                    }
                    1 -> {
                        val rows = CarUpgradeStat.entries.chunked(2)
                        rows.forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { stat ->
                                    val lv = hud.upgrades.levelOf(stat)
                                    val maxed = lv >= CarUpgrades.MAX_LEVEL
                                    val cost = hud.upgrades.nextCost(stat)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = TwilightNight.copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, if (maxed) SuccessMint.copy(alpha = 0.7f) else TwilightSurface),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("${stat.labelVi} Lv.$lv/${CarUpgrades.MAX_LEVEL}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SunsetGold)
                                                Text(stat.descVi, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp), color = CreamStucco.copy(alpha = 0.85f), maxLines = 1)
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 2.dp)) {
                                                    repeat(CarUpgrades.MAX_LEVEL) { pip ->
                                                        Box(
                                                            modifier = Modifier
                                                                .width(18.dp)
                                                                .height(5.dp)
                                                                .clip(RoundedCornerShape(3.dp))
                                                                .background(if (pip < lv) LagoonMint else TwilightSurface),
                                                        )
                                                    }
                                                }
                                            }
                                            Button(
                                                onClick = { onUpgradeStat(stat) },
                                                enabled = !maxed,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (maxed) SuccessMint else SunsetCoral,
                                                    contentColor = TwilightNight,
                                                    disabledContainerColor = SuccessMint.copy(alpha = 0.45f),
                                                    disabledContentColor = TwilightNight,
                                                ),
                                                modifier = Modifier.height(48.dp).testTag("upgrade_${stat.name.lowercase()}"),
                                            ) {
                                                Text(
                                                    text = if (maxed) "TỐI ĐA" else "$$cost",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                        ) {
                            items(showroomCars) { type ->
                                val owned = type in hud.ownedVehicles
                                val active = hud.activeGarageVehicle == type
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) TwilightSurface else TwilightNight.copy(alpha = 0.72f),
                                    border = BorderStroke(1.5.dp, if (active) SunsetGold else TwilightSurface),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = if (active) SunsetGold else LagoonMint, modifier = Modifier.size(22.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = if (active) SunsetGold else CreamStucco)
                                            Text(
                                                text = "Tốc độ ${type.maxSpeed.toInt()} • Lái ${type.turnRate} • Độ bền ${type.maxHealth.toInt()}${if (type.convertible) " • Mui trần" else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SunsetPeach,
                                                maxLines = 1,
                                            )
                                        }
                                        Button(
                                            onClick = { onBuyOrSelectVehicle(type) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = when {
                                                    active -> SuccessMint
                                                    owned -> LagoonMint
                                                    else -> SunsetCoral
                                                },
                                                contentColor = TwilightNight,
                                            ),
                                            modifier = Modifier.height(48.dp).testTag("showroom_${type.name.lowercase()}"),
                                        ) {
                                            val label = when {
                                                active -> "ĐANG DÙNG"
                                                owned -> "LẤY XE"
                                                else -> "MUA $${type.price}"
                                            }
                                            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeStat(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = TwilightSurface) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun MapLegendRow(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.size(11.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CreamStucco)
    }
}
