package com.example.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.GameModal
import com.example.GameViewModel
import com.example.R
import com.example.game.GameRenderer.renderWorld
import com.example.game.SideContractType
import com.example.ui.theme.CreamStucco
import com.example.ui.theme.LagoonMint
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TwilightDeep
import com.example.ui.theme.TwilightNight
import kotlin.math.roundToInt

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val activeModal by viewModel.activeModal.collectAsStateWithLifecycle()
    val savedToastTrigger by viewModel.savedToastTrigger.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var frameTick by remember { mutableLongStateOf(0L) }

    // Toast feedback when user taps Save
    LaunchedEffect(savedToastTrigger) {
        if (savedToastTrigger > 0) {
            Toast.makeText(context, context.getString(R.string.saved_toast), Toast.LENGTH_SHORT).show()
        }
    }

    // Lifecycle pause/resume for audio & autosave
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.handleAppPause()
                Lifecycle.Event.ON_RESUME -> viewModel.handleAppResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Real-time paced simulation & render ticker optimized for low-end devices
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        var fpsFrames = 0
        var fpsElapsed = 0f
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    viewModel.engine.step(0f)
                    frameTick++
                    return@withFrameNanos
                }
                val targetFps = viewModel.engine.effectiveFpsCap().coerceIn(24, 120)
                val minFrameNanos = 1_000_000_000L / targetFps
                // Small 1.5ms slack prevents jittery double-vsync drops when running near target FPS
                val elapsedNanos = now - lastNanos
                if (elapsedNanos < (minFrameNanos - 1_500_000L)) {
                    return@withFrameNanos
                }
                val dt = (elapsedNanos / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                fpsFrames++
                fpsElapsed += elapsedNanos / 1_000_000_000f
                if (fpsElapsed >= 0.5f) {
                    viewModel.engine.updateMeasuredFps((fpsFrames / fpsElapsed).roundToInt())
                    fpsFrames = 0
                    fpsElapsed = 0f
                }
                viewModel.engine.step(dt)
                frameTick++
            }
        }
    }

    // Back button closes modals or opens Pause Menu
    BackHandler {
        when (activeModal) {
            GameModal.MAP, GameModal.MISSIONS, GameModal.GARAGE, GameModal.ARSENAL, GameModal.SETTINGS ->
                viewModel.openModal(GameModal.PAUSE)
            GameModal.PAUSE -> viewModel.closeModal()
            GameModal.NONE -> viewModel.openModal(GameModal.PAUSE)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPortrait = maxHeight > maxWidth

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed edge-to-edge retro pixel world canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                renderWorld(engine = viewModel.engine, frameTick = frameTick)
            }

            // Ergonomic landscape touch HUD & Dialogue overlay
            GameHud(
                hud = hud,
                onJoystickChange = viewModel::onJoystickChange,
                onSteerLeftChange = viewModel::onSteerLeftChange,
                onSteerRightChange = viewModel::onSteerRightChange,
                onGasChange = viewModel::onGasChange,
                onBrakeChange = viewModel::onBrakeChange,
                onTurboChange = viewModel::onTurboChange,
                onDriftChange = viewModel::onDriftChange,
                onFireChange = viewModel::onFireChange,
                onCancelContract = viewModel::cancelSideContract,
                onCycleWeapon = viewModel::cycleWeapon,
                onOpenArsenal = { viewModel.openModal(GameModal.ARSENAL) },
                onEnterExitVehicle = viewModel::enterExitVehicle,
                onDash = viewModel::dash,
                onDodgeRoll = viewModel::dodgeRoll,
                onHorn = viewModel::horn,
                onPulseWave = viewModel::pulseWave,
                onToggleCamera = viewModel::toggleCamera,
                onCycleTime = viewModel::cycleTime,
                onCycleRadio = viewModel::cycleRadio,
                onOpenMap = { viewModel.openModal(GameModal.MAP) },
                onOpenGarage = { viewModel.openModal(GameModal.GARAGE) },
                onOpenSettings = { viewModel.openModal(GameModal.SETTINGS) },
                onOpenPause = { viewModel.openModal(GameModal.PAUSE) },
                onAdvanceDialogue = viewModel::advanceDialogue,
                onSkipDialogue = viewModel::skipDialogue,
            )

            // Modals
            when (activeModal) {
                GameModal.PAUSE -> PauseModal(
                    hud = hud,
                    onResume = viewModel::closeModal,
                    onOpenMap = { viewModel.openModal(GameModal.MAP) },
                    onOpenMissions = { viewModel.openModal(GameModal.MISSIONS) },
                    onOpenArsenal = { viewModel.openModal(GameModal.ARSENAL) },
                    onOpenSettings = { viewModel.openModal(GameModal.SETTINGS) },
                    onToggleCamera = viewModel::toggleCamera,
                    onCycleTime = viewModel::cycleTime,
                    onSelectRadio = viewModel::selectRadio,
                    onToggleSfx = viewModel::toggleSfx,
                    onSelectGraphics = viewModel::setGraphicsQuality,
                    onSelectFpsTarget = viewModel::setFpsTarget,
                    onToggleShowFps = viewModel::toggleShowFpsCounter,
                    onSelectDrivingControl = viewModel::setDrivingControlMode,
                    onSave = viewModel::manualSave,
                    onRestartMission = viewModel::restartMission,
                    onMainMenu = viewModel::returnToTitle,
                )

                GameModal.SETTINGS -> SettingsModal(
                    hud = hud,
                    showCheatsAndStory = true,
                    onToggleCamera = viewModel::toggleCamera,
                    onCycleTime = viewModel::cycleTime,
                    onSelectRadio = viewModel::selectRadio,
                    onToggleSfx = viewModel::toggleSfx,
                    onSelectGraphics = viewModel::setGraphicsQuality,
                    onSelectFpsTarget = viewModel::setFpsTarget,
                    onToggleShowFps = viewModel::toggleShowFpsCounter,
                    onSelectDrivingControl = viewModel::setDrivingControlMode,
                    onReplayIntro = viewModel::replayIntroStory,
                    onApplyCheat = viewModel::applyCheatCode,
                    onClose = viewModel::closeModal,
                )

                GameModal.ARSENAL -> ArsenalModal(
                    hud = hud,
                    onBuyOrEquip = viewModel::buyOrEquipWeapon,
                    onRefillAmmo = viewModel::refillWeaponAmmo,
                    onClose = viewModel::closeModal,
                )

                GameModal.MAP -> FullMapModal(
                    hud = hud,
                    cassettes = viewModel.engine.cassettes,
                    onSetGpsPin = viewModel::setGpsPin,
                    onClearGpsPin = viewModel::clearGpsPin,
                    onBuyProperty = viewModel::buyProperty,
                    onStartTurfWar = viewModel::startTurfWar,
                    onStartNightSurvival = viewModel::startNightSurvival,
                    onStartParamedic = { viewModel.startSideContract(SideContractType.PARAMEDIC_CONTRACT) },
                    onReplayIntro = viewModel::replayIntroStory,
                    onClose = viewModel::closeModal,
                )

                GameModal.MISSIONS -> MissionLogModal(
                    completedIds = viewModel.engine.completedMissions,
                    activeMissionId = hud.activeMissionId,
                    activeContractType = hud.activeContract?.type,
                    onStartMission = viewModel::startMissionById,
                    onStartContract = viewModel::startSideContract,
                    onClose = viewModel::closeModal,
                )

                GameModal.GARAGE -> GarageModal(
                    hud = hud,
                    onPreviewColor = viewModel::previewCarColor,
                    onRepairAndPaint = viewModel::repairAndPaint,
                    onClearHeat = viewModel::clearHeat,
                    onUpgradeStat = viewModel::upgradeCarStat,
                    onSelectDriftSmoke = viewModel::selectDriftSmoke,
                    onTestHorn = viewModel::horn,
                    onBuyOrSelectVehicle = viewModel::buyOrSelectGarageVehicle,
                    onClose = viewModel::closeModal,
                )

                GameModal.NONE -> Unit
            }
        }

        // Fullscreen landscape orientation prompt when phone is held upright
        if (isPortrait) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TwilightNight.copy(alpha = 0.96f))
                    .testTag("portrait_rotate_overlay"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TwilightDeep,
                    border = BorderStroke(2.dp, LagoonMint),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = "Xoay ngang màn hình",
                            tint = SunsetGold,
                            modifier = Modifier.size(56.dp),
                        )
                        Text(
                            text = "XOAY NGANG MÀN HÌNH",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = SunsetGold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Vịnh Hừng Đông được tối ưu cho chế độ màn hình ngang để lái xe drift và bắn súng mượt mà nhất.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CreamStucco,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
