package com.example

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroAudioEngine
import com.example.game.CameraMode
import com.example.game.CarUpgradeStat
import com.example.game.DrivingControlMode
import com.example.game.FpsTarget
import com.example.game.GameDatabase
import com.example.game.GameEngine
import com.example.game.GameSaveData
import com.example.game.GameSaveRepository
import com.example.game.GraphicsQuality
import com.example.game.HudSnapshot
import com.example.game.RadioStation
import com.example.game.SideContractType
import com.example.game.VehicleType
import com.example.ui.LowMemBitmapCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppScreen {
    TITLE,
    PLAYING,
}

enum class GameModal {
    NONE,
    PAUSE,
    SETTINGS,
    MAP,
    MISSIONS,
    GARAGE,
    ARSENAL,
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameSaveRepository(GameDatabase.getInstance(application).gameSaveDao())
    val audio = RetroAudioEngine()

    val engine = GameEngine(audio = audio) { save ->
        viewModelScope.launch {
            repository.save(save)
        }
    }

    private val _screen = MutableStateFlow(AppScreen.TITLE)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _activeModal = MutableStateFlow(GameModal.NONE)
    val activeModal: StateFlow<GameModal> = _activeModal.asStateFlow()

    private val _saveData = MutableStateFlow(GameSaveData(hasSave = false))
    val saveData: StateFlow<GameSaveData> = _saveData.asStateFlow()

    private val _titleCameraMode = MutableStateFlow(CameraMode.ANGLED_3D)
    val titleCameraMode: StateFlow<CameraMode> = _titleCameraMode.asStateFlow()

    val isLowRamDevice: Boolean = run {
        val am = application.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.isLowRamDevice == true || (am?.memoryClass ?: 256) <= 128
    }

    private val _titleGraphicsQuality = MutableStateFlow(
        if (isLowRamDevice) GraphicsQuality.ULTRA_LOW else GraphicsQuality.MEDIUM,
    )
    val titleGraphicsQuality: StateFlow<GraphicsQuality> = _titleGraphicsQuality.asStateFlow()

    private val _titleSettingsOpen = MutableStateFlow(false)
    val titleSettingsOpen: StateFlow<Boolean> = _titleSettingsOpen.asStateFlow()

    private val _hud = MutableStateFlow(HudSnapshot())
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    private val _savedToastTrigger = MutableStateFlow(0)
    val savedToastTrigger: StateFlow<Int> = _savedToastTrigger.asStateFlow()

    init {
        audio.setLowRamMode(isLowRamDevice)
        if (isLowRamDevice) {
            engine.applyInitialLowRamDefaults(GraphicsQuality.ULTRA_LOW, FpsTarget.FPS_30)
        }
        engine.onHudSnapshot = { snap ->
            _hud.value = snap
        }
        viewModelScope.launch {
            repository.saveFlow.collect { save ->
                val adjustedSave = if (!save.hasSave && isLowRamDevice) {
                    save.copy(
                        graphicsQuality = GraphicsQuality.ULTRA_LOW,
                        fpsTarget = FpsTarget.FPS_30,
                        radioStation = RadioStation.OFF,
                    )
                } else {
                    save
                }
                _saveData.value = adjustedSave
                if (_screen.value == AppScreen.TITLE) {
                    _titleCameraMode.value = adjustedSave.cameraMode
                    _titleGraphicsQuality.value = adjustedSave.graphicsQuality
                }
            }
        }
    }

    fun toggleTitleCamera() {
        _titleCameraMode.value = if (_titleCameraMode.value == CameraMode.ANGLED_3D) {
            CameraMode.TOP_DOWN
        } else {
            CameraMode.ANGLED_3D
        }
    }

    fun cycleTitleGraphics() {
        val all = GraphicsQuality.entries
        val next = all[(all.indexOf(_titleGraphicsQuality.value) + 1) % all.size]
        _titleGraphicsQuality.value = next
        engine.setGraphicsQuality(next)
    }

    fun openTitleSettings() {
        _titleSettingsOpen.value = true
    }

    fun closeTitleSettings() {
        _titleSettingsOpen.value = false
    }

    fun continueGame() {
        val loaded = _saveData.value.copy(
            cameraMode = _titleCameraMode.value,
            graphicsQuality = _titleGraphicsQuality.value,
        )
        engine.loadFromSave(loaded, startMissionIfIdle = true)
        engine.setPaused(false)
        _activeModal.value = GameModal.NONE
        _screen.value = AppScreen.PLAYING
        audio.start()
    }

    fun startNewGame() {
        val prevFpsTarget = _saveData.value.fpsTarget
        val prevShowFps = _saveData.value.showFpsCounter
        val prevControlMode = _saveData.value.drivingControlMode
        engine.startNewGame()
        // Keep camera, controls and graphics choices selected on title/previous session
        if (engine.cameraMode != _titleCameraMode.value) {
            engine.toggleCameraMode()
        }
        if (engine.fpsTarget != prevFpsTarget) {
            engine.setFpsTarget(prevFpsTarget)
        }
        if (engine.showFpsCounter != prevShowFps) {
            engine.toggleShowFpsCounter()
        }
        if (engine.drivingControlMode != prevControlMode) {
            engine.setDrivingControlMode(prevControlMode)
        }
        engine.setGraphicsQuality(_titleGraphicsQuality.value)
        engine.setPaused(false)
        _activeModal.value = GameModal.NONE
        _screen.value = AppScreen.PLAYING
        audio.start()
    }

    fun openModal(modal: GameModal) {
        _activeModal.value = modal
        engine.setPaused(modal != GameModal.NONE)
    }

    fun closeModal() {
        _activeModal.value = GameModal.NONE
        engine.setPaused(false)
    }

    fun returnToTitle() {
        engine.saveNow()
        engine.setPaused(true)
        _activeModal.value = GameModal.NONE
        _screen.value = AppScreen.TITLE
    }

    fun manualSave() {
        engine.saveNow()
        _savedToastTrigger.value += 1
    }

    fun onJoystickChange(x: Float, y: Float) {
        engine.input.moveX = x.coerceIn(-1f, 1f)
        engine.input.moveY = y.coerceIn(-1f, 1f)
    }

    fun onSteerLeftChange(held: Boolean) {
        engine.input.steerLeftHeld = held
    }

    fun onSteerRightChange(held: Boolean) {
        engine.input.steerRightHeld = held
    }

    fun onGasChange(held: Boolean) {
        engine.input.gasHeld = held
    }

    fun onBrakeChange(held: Boolean) {
        engine.input.brakeHeld = held
    }

    fun setDrivingControlMode(mode: DrivingControlMode) {
        engine.setDrivingControlMode(mode)
    }

    fun toggleDrivingControlMode() {
        engine.toggleDrivingControlMode()
    }

    fun onTurboChange(held: Boolean) {
        engine.input.turboHeld = held
    }

    fun onDriftChange(held: Boolean) {
        engine.input.driftHeld = held
    }

    fun onFireChange(held: Boolean) {
        engine.input.fireHeld = held
    }

    fun cycleWeapon() = engine.cycleWeapon()
    fun buyOrEquipWeapon(weapon: com.example.game.WeaponType) {
        engine.buyOrEquipWeapon(weapon)
    }

    fun refillWeaponAmmo(weapon: com.example.game.WeaponType) {
        engine.refillWeaponAmmo(weapon)
    }

    fun enterExitVehicle() = engine.triggerEnterExitVehicle()
    fun dash() = engine.triggerDash()
    fun dodgeRoll() = engine.triggerDodgeRoll()
    fun horn() = engine.triggerHorn()
    fun pulseWave() = engine.triggerPulseWave()
    fun toggleCamera() = engine.toggleCameraMode()
    fun cycleTime() = engine.cycleTimeOfDay()
    fun cycleRadio() = engine.cycleRadio()
    fun selectRadio(station: RadioStation) = engine.setRadio(station)
    fun toggleSfx() = engine.toggleSfx()
    fun setGraphicsQuality(quality: GraphicsQuality) {
        _titleGraphicsQuality.value = quality
        audio.setLowRamMode(isLowRamDevice || quality == GraphicsQuality.ULTRA_LOW)
        engine.setGraphicsQuality(quality)
    }
    fun setFpsTarget(target: FpsTarget) = engine.setFpsTarget(target)
    fun toggleShowFpsCounter() = engine.toggleShowFpsCounter()

    fun selectDriftSmoke(index: Int) = engine.selectDriftSmoke(index)

    fun setGpsPin(worldX: Float, worldY: Float) = engine.setGpsPin(worldX, worldY)
    fun clearGpsPin() = engine.clearGpsPin()

    fun buyProperty(propertyId: String) = engine.buyProperty(propertyId)

    fun startTurfWar(turfId: String) {
        closeModal()
        engine.startTurfWar(turfId)
    }

    fun startNightSurvival() {
        closeModal()
        engine.startNightSurvival()
    }

    fun replayIntroStory() {
        closeModal()
        engine.replayIntroStory()
    }

    fun applyCheatCode(rawCode: String): String = engine.applyCheatCode(rawCode)

    fun handleTrimMemory() {
        LowMemBitmapCache.clear()
        engine.trimTransientMemory()
    }
    fun advanceDialogue() = engine.advanceDialogue()
    fun skipDialogue() = engine.skipDialogue()

    fun restartMission() {
        closeModal()
        engine.restartActiveMission()
    }

    fun startMissionById(id: Int) {
        closeModal()
        engine.startMissionById(id)
    }

    fun previewCarColor(index: Int) = engine.previewCarColor(index)
    fun repairAndPaint() {
        if (engine.applyGarageRepairAndPaint(_hud.value.carColorIndex)) {
            closeModal()
        }
    }

    fun clearHeat() {
        if (engine.applyGarageClearHeat()) {
            closeModal()
        }
    }

    fun upgradeCarStat(stat: CarUpgradeStat) {
        engine.upgradeCarStat(stat)
    }

    fun buyOrSelectGarageVehicle(type: VehicleType) {
        engine.buyOrSelectGarageVehicle(type)
    }

    fun startSideContract(type: SideContractType) {
        closeModal()
        engine.startSideContract(type)
    }

    fun cancelSideContract() {
        engine.cancelSideContract()
    }

    fun handleAppPause() {
        if (_screen.value == AppScreen.PLAYING) {
            engine.saveNow()
            audio.setPaused(true)
        }
    }

    fun handleAppResume() {
        if (_screen.value == AppScreen.PLAYING && _activeModal.value == GameModal.NONE) {
            audio.setPaused(false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
