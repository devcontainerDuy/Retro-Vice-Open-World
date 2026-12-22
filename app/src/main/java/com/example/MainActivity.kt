package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GameScreen
import com.example.ui.TitleScreen
import com.example.ui.theme.SunsetBayTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SunsetBayTheme {
                val screen by viewModel.screen.collectAsStateWithLifecycle()
                val saveData by viewModel.saveData.collectAsStateWithLifecycle()
                val titleCamera by viewModel.titleCameraMode.collectAsStateWithLifecycle()
                val titleGraphics by viewModel.titleGraphicsQuality.collectAsStateWithLifecycle()
                val titleSettingsOpen by viewModel.titleSettingsOpen.collectAsStateWithLifecycle()
                val hud by viewModel.hud.collectAsStateWithLifecycle()

                when (screen) {
                    AppScreen.TITLE -> {
                        TitleScreen(
                            saveData = saveData,
                            selectedCamera = titleCamera,
                            selectedGraphics = titleGraphics,
                            onToggleCamera = viewModel::toggleTitleCamera,
                            onCycleGraphics = viewModel::cycleTitleGraphics,
                            onOpenSettings = viewModel::openTitleSettings,
                            onContinue = viewModel::continueGame,
                            onNewGame = viewModel::startNewGame,
                        )
                        if (titleSettingsOpen) {
                            com.example.ui.SettingsModal(
                                hud = hud.copy(
                                    cameraMode = titleCamera,
                                    graphicsQuality = titleGraphics,
                                    timeOfDay = saveData.timeOfDay,
                                    radioStation = saveData.radioStation,
                                    sfxEnabled = saveData.sfxEnabled,
                                    fpsTarget = saveData.fpsTarget,
                                    showFpsCounter = saveData.showFpsCounter,
                                    drivingControlMode = saveData.drivingControlMode,
                                ),
                                showCheatsAndStory = false,
                                onToggleCamera = viewModel::toggleTitleCamera,
                                onCycleTime = viewModel::cycleTime,
                                onSelectRadio = viewModel::selectRadio,
                                onToggleSfx = viewModel::toggleSfx,
                                onSelectGraphics = viewModel::setGraphicsQuality,
                                onSelectFpsTarget = viewModel::setFpsTarget,
                                onToggleShowFps = viewModel::toggleShowFpsCounter,
                                onSelectDrivingControl = viewModel::setDrivingControlMode,
                                onReplayIntro = {},
                                onApplyCheat = { "" },
                                onClose = viewModel::closeTitleSettings,
                            )
                        }
                    }

                    AppScreen.PLAYING -> GameScreen(viewModel = viewModel)
                }
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_BACKGROUND) {
            viewModel.handleTrimMemory()
        }
    }
}
