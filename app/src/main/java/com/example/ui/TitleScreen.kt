package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CameraMode
import com.example.game.GameSaveData
import com.example.game.GraphicsQuality
import com.example.ui.theme.CreamStucco
import com.example.ui.theme.LagoonMint
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.SunsetPeach
import com.example.ui.theme.TwilightDeep
import com.example.ui.theme.TwilightNight
import com.example.ui.theme.TwilightSurface

@Composable
fun TitleScreen(
    saveData: GameSaveData,
    selectedCamera: CameraMode,
    selectedGraphics: GraphicsQuality,
    onToggleCamera: () -> Unit,
    onCycleGraphics: () -> Unit,
    onOpenSettings: () -> Unit,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
) {
    val pulse by rememberInfiniteTransition(label = "title_pulse").animateFloat(
        initialValue = 0.90f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse_alpha",
    )

    val heroBitmap = rememberSampledImageBitmap(
        resId = R.drawable.img_title_hero_1797920446175,
        reqWidth = 800,
        reqHeight = 480,
    )

    Box(modifier = Modifier.fillMaxSize().background(TwilightNight)) {
        if (heroBitmap != null) {
            Image(
                bitmap = heroBitmap,
                contentDescription = "Bãi biển hoàng hôn Vịnh Hừng Đông 1986",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xD81F1633),
                            Color(0x882D1E47),
                            Color(0xBB1F1633),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Offline + Landscape badges & Camera toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    BadgePill(Icons.Rounded.OfflineBolt, stringResource(R.string.offline_badge), LagoonMint)
                    BadgePill(Icons.Rounded.ScreenRotation, stringResource(R.string.landscape_badge), SunsetPeach)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onCycleGraphics,
                        shape = RoundedCornerShape(18.dp),
                        color = TwilightSurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, LagoonMint.copy(alpha = 0.75f)),
                        modifier = Modifier.height(48.dp).testTag("title_graphics_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Đổi mức đồ họa", tint = LagoonMint, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${stringResource(R.string.graphics_label)}: ${selectedGraphics.labelVi}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamStucco,
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleCamera,
                        shape = RoundedCornerShape(18.dp),
                        color = TwilightSurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, SunsetPeach.copy(alpha = 0.75f)),
                        modifier = Modifier.height(48.dp).testTag("title_camera_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Chuyển góc nhìn", tint = SunsetGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (selectedCamera == CameraMode.ANGLED_3D) {
                                    stringResource(R.string.camera_angled)
                                } else {
                                    stringResource(R.string.camera_top_down)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamStucco,
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(18.dp),
                        color = TwilightSurface.copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, SunsetGold.copy(alpha = 0.85f)),
                        modifier = Modifier.size(48.dp).testTag("title_settings_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Cài đặt chung",
                                tint = SunsetGold,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }

            // Landscape two-column hero + action card
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left column: Title & feature highlights
                Column(
                    modifier = Modifier.weight(1.2f).padding(end = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "VỊNH HỪNG ĐÔNG",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp, letterSpacing = 1.8.sp),
                        color = SunsetGold,
                        modifier = Modifier.alpha(pulse),
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SunsetCoral.copy(alpha = 0.94f),
                    ) {
                        Text(
                            text = stringResource(R.string.game_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = TwilightNight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "Thế giới mở retro pixel 1986 tối ưu màn hình ngang: lái xe drift mượt mà, kho vũ khí đa dạng, 2 góc nhìn và 8 chương nhiệm vụ.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamStucco.copy(alpha = 0.92f),
                        modifier = Modifier.widthIn(max = 420.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeatureTag(Icons.Rounded.DirectionsCar, "Drift x5")
                        FeatureTag(Icons.Rounded.Security, "6 Vũ khí")
                        FeatureTag(Icons.Rounded.Explore, "8 Chương")
                    }
                }

                // Right column: Action panel
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TwilightDeep.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, LagoonMint.copy(alpha = 0.55f)),
                    modifier = Modifier.widthIn(min = 250.dp, max = 300.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (saveData.hasSave) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatMini(Icons.Rounded.Explore, "${saveData.completedMissions.size}/8", SunsetGold)
                                StatMini(Icons.Rounded.Album, "${saveData.collectedCassettes.size}/10", LagoonMint)
                                Text("$${saveData.cash}", style = MaterialTheme.typography.labelLarge, color = SunsetPeach)
                            }
                            Button(
                                onClick = onContinue,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("continue_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_continue), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                            OutlinedButton(
                                onClick = onNewGame,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, LagoonMint),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LagoonMint),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("new_game_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_new_game), style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Text(
                                text = "Sẵn sàng ra khơi?",
                                style = MaterialTheme.typography.titleMedium,
                                color = CreamStucco,
                            )
                            Button(
                                onClick = onNewGame,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TwilightNight),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("new_game_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.btn_new_game), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgePill(icon: ImageVector, text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TwilightDeep.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = tint)
        }
    }
}

@Composable
private fun FeatureTag(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = TwilightSurface.copy(alpha = 0.88f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = CreamStucco)
        }
    }
}

@Composable
private fun StatMini(icon: ImageVector, label: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = CreamStucco)
    }
}
