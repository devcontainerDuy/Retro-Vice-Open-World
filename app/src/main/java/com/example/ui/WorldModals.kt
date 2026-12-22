package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.game.CassettePickup
import com.example.game.DrivingControlMode
import com.example.game.FpsTarget
import com.example.game.GraphicsQuality
import com.example.game.HudSnapshot
import com.example.game.MissionCatalog
import com.example.game.PortraitId
import com.example.game.RadioStation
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
fun SettingsModal(
    hud: HudSnapshot,
    showCheatsAndStory: Boolean,
    onToggleCamera: () -> Unit,
    onCycleTime: () -> Unit,
    onSelectRadio: (RadioStation) -> Unit,
    onToggleSfx: () -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onSelectFpsTarget: (FpsTarget) -> Unit,
    onToggleShowFps: () -> Unit,
    onSelectDrivingControl: (DrivingControlMode) -> Unit,
    onReplayIntro: () -> Unit,
    onApplyCheat: (String) -> String,
    onClose: () -> Unit,
) {
    var cheatText by remember { mutableStateOf("") }
    var cheatFeedback by remember { mutableStateOf<String?>(null) }

    ModalBackdrop(onDismiss = onClose) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TwilightDeep,
            border = BorderStroke(2.dp, SunsetGold.copy(alpha = 0.8f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).heightIn(max = 390.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = SunsetGold)
                        Text("CÀI ĐẶT CHUNG", style = MaterialTheme.typography.titleLarge, color = SunsetGold)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_settings_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = CreamStucco)
                    }
                }

                // Graphics presets
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Đồ họa", tint = LagoonMint, modifier = Modifier.size(18.dp))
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
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_gfx_${quality.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium), color = if (active) TwilightNight else CreamStucco, maxLines = 1)
                            }
                        }
                    }
                }

                // FPS cap + Show FPS
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Speed, contentDescription = "FPS", tint = SunsetGold, modifier = Modifier.size(18.dp))
                    FpsTarget.entries.forEach { target ->
                        val active = hud.fpsTarget == target
                        val label = if (target == FpsTarget.AUTO) stringResource(R.string.fps_auto) else target.labelVi
                        Surface(
                            onClick = { onSelectFpsTarget(target) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SunsetGold else TwilightSurface,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_fps_${target.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium), color = if (active) TwilightNight else CreamStucco, maxLines = 1)
                            }
                        }
                    }
                    Surface(
                        onClick = onToggleShowFps,
                        shape = RoundedCornerShape(10.dp),
                        color = if (hud.showFpsCounter) SuccessMint else TwilightSurface,
                        modifier = Modifier.height(48.dp).testTag("settings_toggle_fps"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(if (hud.showFpsCounter) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = "Hiện FPS", tint = if (hud.showFpsCounter) TwilightNight else CreamStucco, modifier = Modifier.size(16.dp))
                            Text("FPS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (hud.showFpsCounter) TwilightNight else CreamStucco)
                        }
                    }
                }

                // Driving control mode
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Gamepad, contentDescription = "Điều khiển", tint = SunsetCoral, modifier = Modifier.size(18.dp))
                    DrivingControlMode.entries.forEach { mode ->
                        val active = hud.drivingControlMode == mode
                        val label = if (mode == DrivingControlMode.JOYSTICK) "Cần Joystick" else "Nút Trái/Phải + Ga"
                        Surface(
                            onClick = { onSelectDrivingControl(mode) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SunsetCoral else TwilightSurface,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_ctrl_${mode.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium), color = if (active) TwilightNight else CreamStucco, maxLines = 1)
                            }
                        }
                    }
                }

                // Camera, Time, SFX
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onToggleCamera, modifier = Modifier.weight(1f).height(48.dp).testTag("settings_camera_toggle")) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (hud.cameraMode == CameraMode.ANGLED_3D) "3D Nghiêng" else "2D Trên", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = onCycleTime, modifier = Modifier.weight(1f).height(48.dp).testTag("settings_time_toggle")) {
                        Icon(Icons.Rounded.WbTwilight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(hud.timeOfDay.labelVi, style = MaterialTheme.typography.labelSmall)
                    }
                    Surface(
                        onClick = onToggleSfx,
                        shape = RoundedCornerShape(10.dp),
                        color = TwilightSurface,
                        modifier = Modifier.height(48.dp).testTag("settings_sfx_toggle"),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(if (hud.sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, contentDescription = "SFX", tint = if (hud.sfxEnabled) LagoonMint else SunsetCoral, modifier = Modifier.size(18.dp))
                            Text(if (hud.sfxEnabled) "Bật SFX" else "Tắt SFX", style = MaterialTheme.typography.labelSmall, color = CreamStucco)
                        }
                    }
                }

                // Radio
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Radio, contentDescription = "Radio", tint = SunsetPeach, modifier = Modifier.size(18.dp))
                    RadioStation.entries.forEach { st ->
                        val active = hud.radioStation == st
                        Surface(
                            onClick = { onSelectRadio(st) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SunsetPeach else TwilightSurface,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_radio_${st.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(st.labelVi, style = MaterialTheme.typography.labelSmall, color = if (active) TwilightNight else CreamStucco, maxLines = 1)
                            }
                        }
                    }
                }

                if (showCheatsAndStory) {
                    // Replay Intro + Classic GTA Cheat Codes
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TwilightNight.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color(0xFFC09BFF).copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = Color(0xFFC09BFF), modifier = Modifier.size(16.dp))
                                    Text("MÃ CHEAT CỔ ĐIỂN '86", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFFC09BFF))
                                }
                                OutlinedButton(onClick = onReplayIntro, modifier = Modifier.height(48.dp).testTag("replay_intro_button")) {
                                    Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Xem lại mở đầu", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = cheatText,
                                    onValueChange = { cheatText = it.uppercase() },
                                    singleLine = true,
                                    placeholder = { Text("VD: MAUGIAP, VUKHI, SIEUXE...", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = CreamStucco.copy(alpha = 0.45f)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = CreamStucco,
                                        unfocusedTextColor = CreamStucco,
                                        focusedBorderColor = SunsetGold,
                                        unfocusedBorderColor = TwilightSurface,
                                    ),
                                    modifier = Modifier.weight(1f).testTag("cheat_input"),
                                )
                                Button(
                                    onClick = {
                                        cheatFeedback = onApplyCheat(cheatText)
                                        cheatText = ""
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                                    modifier = Modifier.height(50.dp).testTag("cheat_submit"),
                                ) {
                                    Text("KÍCH HOẠT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("MAUGIAP", "VUKHI", "SIEUXE", "MOTO86", "XASAO", "TIEN86").forEach { code ->
                                    Surface(
                                        onClick = {
                                            cheatFeedback = onApplyCheat(code)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = TwilightSurface,
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("cheat_chip_${code.lowercase()}"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
                                            Text(code, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = SunsetGold, maxLines = 1)
                                        }
                                    }
                                }
                            }
                            cheatFeedback?.let { msg ->
                                Text(msg, style = MaterialTheme.typography.labelSmall, color = SuccessMint)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullMapModal(
    hud: HudSnapshot,
    cassettes: List<CassettePickup>,
    onSetGpsPin: (Float, Float) -> Unit,
    onClearGpsPin: () -> Unit,
    onBuyProperty: (String) -> Unit,
    onStartTurfWar: (String) -> Unit,
    onStartNightSurvival: () -> Unit,
    onStartParamedic: () -> Unit,
    onReplayIntro: () -> Unit,
    onClose: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBackdrop(onDismiss = onClose) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TwilightDeep,
            border = BorderStroke(2.dp, SunsetGold.copy(alpha = 0.78f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).heightIn(max = 390.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        listOf(
                            "Bản đồ GPS" to "map_tab_gps",
                            "Hoạt động & Tài sản" to "map_tab_activities",
                            "Cốt truyện" to "map_tab_story",
                        ).forEachIndexed { idx, (label, tag) ->
                            val active = selectedTab == idx
                            Surface(
                                onClick = { selectedTab = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) SunsetGold else TwilightSurface,
                                modifier = Modifier.weight(1f).height(48.dp).testTag(tag),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium), color = if (active) TwilightNight else CreamStucco, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_map_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = CreamStucco)
                    }
                }

                when (selectedTab) {
                    0 -> InteractiveGpsTab(hud = hud, cassettes = cassettes, onSetGpsPin = onSetGpsPin, onClearGpsPin = onClearGpsPin, onClose = onClose)
                    1 -> ActivitiesAndPropertiesTab(
                        hud = hud,
                        onBuyProperty = onBuyProperty,
                        onStartTurfWar = onStartTurfWar,
                        onStartNightSurvival = onStartNightSurvival,
                        onStartParamedic = onStartParamedic,
                    )
                    else -> StoryChronicleTab(onReplayIntro = onReplayIntro)
                }
            }
        }
    }
}

@Composable
private fun InteractiveGpsTab(
    hud: HudSnapshot,
    cassettes: List<CassettePickup>,
    onSetGpsPin: (Float, Float) -> Unit,
    onClearGpsPin: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(
            modifier = Modifier
                .heightIn(max = 260.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(OceanShallow)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val wx = (offset.x / size.width.toFloat()) * WorldMap.WORLD_WIDTH
                        val wy = (offset.y / size.height.toFloat()) * WorldMap.WORLD_HEIGHT
                        onSetGpsPin(wx, wy)
                    }
                }
                .testTag("interactive_gps_canvas"),
        ) {
            val sx = size.width / WorldMap.WORLD_WIDTH
            val sy = size.height / WorldMap.WORLD_HEIGHT
            drawRect(GrassSoft, Offset(WorldMap.BEACH_EDGE_X * sx, 0f), Size((WorldMap.WORLD_WIDTH - WorldMap.BEACH_EDGE_X) * sx, size.height))
            drawRect(SandWarm, Offset(WorldMap.OCEAN_EDGE_X * sx, 0f), Size((WorldMap.BEACH_EDGE_X - WorldMap.OCEAN_EDGE_X) * sx, size.height))
            // Turf zones
            for (z in WorldMap.turfZones) {
                val claimed = z.id in hud.claimedTurfs
                drawRect(
                    color = if (claimed) Color(0x386CE0CE) else Color(0x30FF5E7E),
                    topLeft = Offset(z.x * sx, z.y * sy),
                    size = Size(z.w * sx, z.h * sy),
                )
            }
            val p = WorldMap.pierRect
            drawRect(Color(0xFFB5805B), Offset(p.x * sx, p.y * sy), Size(p.w * sx, p.h * sy))
            for (r in WorldMap.roads) {
                drawRect(RoadAsphalt, Offset(r.x * sx, r.y * sy), Size(r.w * sx, r.h * sy))
            }
            for (b in WorldMap.buildings) {
                drawRect(b.roofColor.copy(alpha = 0.85f), Offset(b.x * sx, b.y * sy), Size(b.w * sx, b.h * sy))
            }
            for (c in cassettes) {
                if (!c.collected) drawCircle(SunsetPeach, radius = 4f, center = Offset(c.x * sx, c.y * sy))
            }
            for (prop in WorldMap.properties) {
                val col = if (prop.id in hud.ownedProperties) SuccessMint else prop.color
                drawCircle(col, radius = 5.5f, center = Offset(prop.x * sx, prop.y * sy))
            }
            drawCircle(Color(0xFFFF7F96), radius = 6f, center = Offset(WorldMap.HOSPITAL_X * sx, WorldMap.HOSPITAL_Y * sy))
            drawCircle(Color(0xFFC09BFF), radius = 6.5f, center = Offset(WorldMap.SURVIVAL_ARENA_X * sx, WorldMap.SURVIVAL_ARENA_Y * sy))
            drawCircle(LagoonMint, radius = 7f, center = Offset(WorldMap.garage.x * sx, WorldMap.garage.y * sy))
            drawCircle(Color(0xFFC09BFF), radius = 6.5f, center = Offset(WorldMap.armory.x * sx, WorldMap.armory.y * sy))
            if (hud.targetX != null && hud.targetY != null) {
                drawCircle(SunsetGold.copy(alpha = 0.38f), radius = 12f, center = Offset(hud.targetX * sx, hud.targetY * sy))
                drawCircle(SunsetGold, radius = 6f, center = Offset(hud.targetX * sx, hud.targetY * sy))
            }
            if (hud.gpsPinX != null && hud.gpsPinY != null) {
                drawCircle(Color(0xFF9BF6FF), radius = 11f, center = Offset(hud.gpsPinX * sx, hud.gpsPinY * sy), style = Stroke(width = 3f))
                drawCircle(Color(0xFF9BF6FF), radius = 5f, center = Offset(hud.gpsPinX * sx, hud.gpsPinY * sy))
            }
            drawCircle(SunsetCoral, radius = 7f, center = Offset(hud.playerX * sx, hud.playerY * sy))
            drawCircle(CreamStucco, radius = 2.8f, center = Offset(hud.playerX * sx, hud.playerY * sy))
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Chạm bản đồ để đặt ghim GPS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF9BF6FF))
            LegendItem(SunsetCoral, "Bạn • ${hud.districtName}")
            LegendItem(Color(0xFF9BF6FF), if (hud.gpsPinX != null) "Ghim GPS (${hud.gpsDistanceM}m)" else "Chưa đặt ghim GPS")
            LegendItem(SunsetGold, "Nhiệm vụ / Đích")
            LegendItem(LagoonMint, "Xưởng Xe / Địa bàn đã chiếm")
            LegendItem(SunsetCoral.copy(alpha = 0.7f), "Địa bàn Rắn Đỏ (${hud.claimedTurfs.size}/4)")
            LegendItem(Color(0xFFC09BFF), "Đấu trường / Vũ khí")
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hud.gpsPinX != null) {
                    OutlinedButton(onClick = onClearGpsPin, modifier = Modifier.weight(1f).height(48.dp).testTag("clear_gps_button")) {
                        Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Xóa ghim", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text(stringResource(R.string.action_close), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ActivitiesAndPropertiesTab(
    hud: HudSnapshot,
    onBuyProperty: (String) -> Unit,
    onStartTurfWar: (String) -> Unit,
    onStartNightSurvival: () -> Unit,
    onStartParamedic: () -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("BẤT ĐỘNG SẢN • THU NHẬP: +$${hud.passiveIncomeRate}/chu kỳ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SunsetGold)
                Text("Ví: $${hud.cash}", style = MaterialTheme.typography.labelMedium, color = LagoonMint)
            }
        }
        items(WorldMap.properties) { prop ->
            val owned = prop.id in hud.ownedProperties
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (owned) TwilightSurface else TwilightNight.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, if (owned) SuccessMint else prop.color.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Business, contentDescription = null, tint = if (owned) SuccessMint else prop.color, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prop.name, style = MaterialTheme.typography.labelLarge, color = CreamStucco)
                        Text("Sinh lời thụ động +$${prop.incomePerCycle} / 60s", style = MaterialTheme.typography.labelSmall, color = SunsetPeach)
                    }
                    Button(
                        onClick = { onBuyProperty(prop.id) },
                        enabled = !owned,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (owned) SuccessMint else SunsetCoral, contentColor = TwilightNight),
                        modifier = Modifier.height(48.dp).testTag("buy_prop_${prop.id}"),
                    ) {
                        Text(if (owned) "ĐÃ MUA" else "$${prop.price}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onStartNightSurvival,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF3E2B61),
                    border = BorderStroke(1.5.dp, Color(0xFFC09BFF)),
                    modifier = Modifier.weight(1f).height(56.dp).testTag("start_survival_button"),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Nightlight, contentDescription = null, tint = Color(0xFFC09BFF), modifier = Modifier.size(20.dp))
                        Column {
                            Text("Đấu Trường Sinh Tồn", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFFC09BFF))
                            Text("Bến Cảng Nam • Kỷ lục: Đợt ${hud.bestSurvivalWave}", style = MaterialTheme.typography.labelSmall, color = CreamStucco)
                        }
                    }
                }
                Surface(
                    onClick = onStartParamedic,
                    shape = RoundedCornerShape(12.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.5.dp, SunsetCoral),
                    modifier = Modifier.weight(1f).height(56.dp).testTag("map_start_paramedic"),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = SunsetCoral, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Ca Cứu Thương", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SunsetCoral)
                            Text("Về Bệnh Viện 86 • +$300", style = MaterialTheme.typography.labelSmall, color = CreamStucco)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("ĐỊA BÀN BĂNG RẮN ĐỎ (${hud.claimedTurfs.size}/4) • +$85/45s mỗi quận", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = LagoonMint)
        }
        items(WorldMap.turfZones) { zone ->
            val claimed = zone.id in hud.claimedTurfs
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (claimed) Color(0xFF213C43) else TwilightNight.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, if (claimed) LagoonMint else SunsetCoral.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(zone.name, style = MaterialTheme.typography.labelLarge, color = if (claimed) LagoonMint else CreamStucco)
                        Text(if (claimed) "Đang thu cống nạp +$${zone.tributePerCycle}/45s" else "Băng Rắn Đỏ kiểm soát", style = MaterialTheme.typography.labelSmall, color = SunsetPeach)
                    }
                    Button(
                        onClick = { onStartTurfWar(zone.id) },
                        enabled = !claimed,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (claimed) SuccessMint else SunsetCoral, contentColor = TwilightNight),
                        modifier = Modifier.height(48.dp).testTag("claim_${zone.id}"),
                    ) {
                        Text(if (claimed) "ĐÃ CHIẾM" else "CHIẾM", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryChronicleTab(onReplayIntro: () -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("BIÊN NIÊN SỬ VỊNH HỪNG ĐÔNG 1986", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SunsetGold)
                Button(
                    onClick = onReplayIntro,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                    modifier = Modifier.height(48.dp).testTag("story_replay_intro"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mở đầu 3 hồi", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
        items(MissionCatalog.characterProfiles) { prof ->
            val resId = when (prof.portrait) {
                PortraitId.MINH -> R.drawable.img_portrait_minh_1797920446116
                PortraitId.LINH -> R.drawable.img_portrait_linh_1797920444967
                PortraitId.VICTOR -> R.drawable.img_portrait_victor_1797920446256
                PortraitId.KHAI -> R.drawable.img_portrait_victor_1797920446256
            }
            val bmp = rememberSampledImageBitmap(resId = resId, reqWidth = 96, reqHeight = 96)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TwilightNight.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, prof.accent.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (bmp != null) {
                        Image(bitmap = bmp, contentDescription = prof.name, contentScale = ContentScale.Crop, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)).background(TwilightSurface))
                    } else {
                        Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)).background(prof.accent.copy(alpha = 0.35f)))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(prof.name, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = prof.accent)
                            Text("• ${prof.role}", style = MaterialTheme.typography.labelSmall, color = CreamStucco.copy(alpha = 0.75f), maxLines = 1)
                        }
                        Text(prof.bio, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = CreamStucco)
                    }
                }
            }
        }
        items(MissionCatalog.chronicleChapters) { ch ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TwilightSurface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(ch.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SunsetGold)
                    Text(ch.summary, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = CreamStucco)
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = CreamStucco, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
