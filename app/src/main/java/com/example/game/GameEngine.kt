package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.RetroAudioEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin real-time open-world simulation engine for Sunset Bay '86 (Vịnh Hừng Đông).
 * Handles smooth on-foot + drift arcade driving physics, drift combo banking, retro weapon arsenal,
 * auto-aim drive-by combat, AI traffic, patrol chases, security drones, 6 story missions,
 * collectibles, side race rings, skid marks, particles, and dual-perspective camera state.
 */
class GameEngine(
    private val audio: RetroAudioEngine,
    private val onAutoSave: (GameSaveData) -> Unit,
) {
    var player = PlayerEntity()
        private set
    val vehicles = mutableListOf<VehicleEntity>()
    val pedestrians = mutableListOf<PedestrianEntity>()
    val cassettes = mutableListOf<CassettePickup>()
    val sideRings = mutableListOf<SideRaceRing>()
    val ammoCrates = mutableListOf<AmmoCratePickup>()
    val drones = mutableListOf<SecurityDrone>()
    val projectiles = mutableListOf<ProjectileEntity>()
    val skidMarks = mutableListOf<SkidMark>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()
    val roadblocks = mutableListOf<RoadblockEntity>()
    val ejectedDrivers = mutableListOf<EjectedDriver>()
    val hostiles = mutableListOf<HostileEnemy>()
    val chopper = ChopperEntity()

    val input = GameInputState()

    var cash: Int = 250
        private set
    var totalCashEarned: Int = 250
        private set
    var wantedStars: Int = 0
        private set
    var wantedCooldown: Float = 0f
        private set
    var carColorIndex: Int = 0
        private set
    var driftSmokeIndex: Int = 0
        private set
    val ownedVehicles = mutableSetOf(VehicleType.FLAMINGO_GT)
    var activeGarageVehicle: VehicleType = VehicleType.FLAMINGO_GT
        private set
    var upgrades: CarUpgrades = CarUpgrades()
        private set
    var drivingControlMode: DrivingControlMode = DrivingControlMode.JOYSTICK
        private set
    var activeContract: SideContractState? = null
        private set
    val ownedProperties = mutableSetOf<String>()
    val claimedTurfs = mutableSetOf<String>()
    var activeTurfWar: TurfWarState? = null
        private set
    var activeSurvival: SurvivalState? = null
        private set
    var bestSurvivalWave: Int = 0
        private set
    var introSeen: Boolean = false
        private set
    var gpsPinX: Float? = null
        private set
    var gpsPinY: Float? = null
        private set
    var currentTargetLock: TargetLockInfo? = null
        private set
    private var nextRoadblockId: Int = 1
    private var nextDynamicEnemyId: Int = 1
    private var wantedEscalationTimer: Float = 0f
    private var passiveIncomeTimer: Float = 60f
    private var turfTributeTimer: Float = 45f

    private val deliveryDestinations = listOf(
        Triple(2620f, 1740f, "Kho Cảng Bạc"),
        Triple(1980f, 1690f, "Chợ Cũ"),
        Triple(1120f, 595f, "Đồi Phát Thanh"),
        Triple(520f, 1540f, "Quán Bãi Biển"),
        Triple(2000f, 2470f, "Xưởng Xe Retro"),
        Triple(1320f, 1400f, "Đại Lộ Cọ"),
    )

    // Weapon arsenal state
    val unlockedWeapons = mutableSetOf(WeaponType.PIXEL_PISTOL)
    var equippedWeapon: WeaponType = WeaponType.PIXEL_PISTOL
        private set
    val weaponAmmo = mutableMapOf(
        WeaponType.PIXEL_PISTOL to 999,
        WeaponType.SYNTH_SMG to 120,
        WeaponType.TROPIC_SHOTGUN to 24,
        WeaponType.SONIC_LAUNCHER to 8,
        WeaponType.NEON_KATANA to 999,
        WeaponType.PLASMA_RIFLE to 30,
    )
    private var fireCooldown: Float = 0f
    private var bumpSfxCooldown: Float = 0f
    private var collisionSparkCooldown: Float = 0f
    var defeatedDrones: Int = 0
        private set

    // Drift combo state
    var driftScore: Float = 0f
        private set
    var driftMultiplier: Int = 1
        private set
    var isDriftingNow: Boolean = false
        private set
    private var driftEndGraceTimer: Float = 0f
    private var driftSkidTimer: Float = 0f
    private var lastRearLeft: Pair<Float, Float>? = null
    private var lastRearRight: Pair<Float, Float>? = null

    var cameraMode: CameraMode = CameraMode.ANGLED_3D
        private set
    var cameraTilt: Float = 1f // 0f = TOP_DOWN, 1f = ANGLED_3D
        private set
    var cameraX: Float = 760f
        private set
    var cameraY: Float = 1600f
        private set
    var cameraShake: Float = 0f
        private set

    var timeOfDay: TimeOfDay = TimeOfDay.SUNSET
        private set
    var rainIntensity: Float = 0f
        private set
    var lightningFlash: Float = 0f
        private set
    private var lightningTimer: Float = 11f
    val isRaining: Boolean get() = rainIntensity > 0.28f
    var radioStation: RadioStation = RadioStation.PINK_FM
        private set
    var sfxEnabled: Boolean = true
        private set

    var graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM
        private set
    var fpsTarget: FpsTarget = FpsTarget.AUTO
        private set
    var showFpsCounter: Boolean = true
        private set
    var currentFps: Int = 60
        private set

    fun effectiveFpsCap(): Int = fpsTarget.fpsCap ?: graphicsQuality.autoFps

    var worldTime: Float = 0f
        private set

    private val rivalWaypoints = listOf(
        760f to 595f,
        1560f to 595f,
        1560f to 1395f,
        2360f to 1395f,
        2360f to 2135f,
        1560f to 2135f,
        760f to 2135f,
        760f to 1395f,
    )
    var isPaused: Boolean = false
        private set

    // Mission progression
    val completedMissions = mutableSetOf<Int>()
    var activeMissionIndex: Int = 0
        private set
    var activeMission: MissionDef? = null
        private set
    var activeCheckpointIdx: Int = 0
        private set
    var missionTimer: Float? = null
        private set
    private var rivalVehicleId: Int? = null
    private var bustProgress: Float = 0f

    // Dialogue & banner state
    private var dialogueQueue: List<DialogueLine> = emptyList()
    private var dialogueIndex: Int = 0
    private var dialogueOnComplete: (() -> Unit)? = null

    private var bannerTitle: String? = null
    private var bannerSubtitle: String? = null
    private var bannerReward: Int? = null
    private var bannerIsFailure: Boolean = false
    private var bannerTimer: Float = 0f

    private var snapshotTimer: Float = 0f
    private var autoSaveTimer: Float = 0f
    private var nextDynamicVehicleId: Int = 100
    private var particleSpawnAccum: Float = 0f

    var onHudSnapshot: ((HudSnapshot) -> Unit)? = null

    init {
        resetWorld(GameSaveData(hasSave = false), startStory = false)
    }

    fun loadFromSave(save: GameSaveData, startMissionIfIdle: Boolean = true) {
        resetWorld(save, startStory = startMissionIfIdle)
        emitSnapshot()
    }

    fun startNewGame() {
        val fresh = GameSaveData(
            hasSave = true,
            cash = 250,
            completedMissions = emptySet(),
            activeMissionIndex = 0,
            collectedCassettes = emptySet(),
            cameraMode = cameraMode,
            timeOfDay = timeOfDay,
            radioStation = radioStation,
            sfxEnabled = sfxEnabled,
            totalCashEarned = 250,
            carColorIndex = 0,
            playerX = 760f,
            playerY = 1650f,
            unlockedWeapons = setOf(WeaponType.PIXEL_PISTOL),
            equippedWeapon = WeaponType.PIXEL_PISTOL,
            weaponAmmo = mapOf(
                WeaponType.PIXEL_PISTOL to 999,
                WeaponType.SYNTH_SMG to 120,
                WeaponType.TROPIC_SHOTGUN to 24,
                WeaponType.SONIC_LAUNCHER to 8,
                WeaponType.NEON_KATANA to 999,
                WeaponType.PLASMA_RIFLE to 30,
            ),
            graphicsQuality = graphicsQuality,
            fpsTarget = fpsTarget,
            showFpsCounter = showFpsCounter,
            drivingControlMode = drivingControlMode,
            ownedVehicles = setOf(VehicleType.FLAMINGO_GT),
            activeGarageVehicle = VehicleType.FLAMINGO_GT,
            upgrades = CarUpgrades(),
            driftSmokeIndex = driftSmokeIndex,
            ownedProperties = emptySet(),
            claimedTurfs = emptySet(),
            bestSurvivalWave = bestSurvivalWave,
            introSeen = false,
        )
        resetWorld(fresh, startStory = true)
        saveNow()
        emitSnapshot()
    }

    private fun resetWorld(save: GameSaveData, startStory: Boolean) {
        cash = save.cash
        totalCashEarned = save.totalCashEarned
        completedMissions.clear()
        completedMissions.addAll(save.completedMissions)
        activeMissionIndex = save.activeMissionIndex.coerceIn(0, MissionCatalog.storyMissions.size)
        cameraMode = save.cameraMode
        cameraTilt = if (cameraMode == CameraMode.ANGLED_3D) 1f else 0f
        timeOfDay = save.timeOfDay
        radioStation = save.radioStation
        sfxEnabled = save.sfxEnabled
        graphicsQuality = save.graphicsQuality
        fpsTarget = save.fpsTarget
        showFpsCounter = save.showFpsCounter
        drivingControlMode = save.drivingControlMode
        carColorIndex = save.carColorIndex.coerceIn(0, WorldMap.carPaintSwatches.lastIndex)
        driftSmokeIndex = save.driftSmokeIndex.coerceIn(0, DriftSmokeColor.entries.lastIndex)
        ownedVehicles.clear()
        ownedVehicles.addAll(save.ownedVehicles.ifEmpty { setOf(VehicleType.FLAMINGO_GT) })
        activeGarageVehicle = if (save.activeGarageVehicle in ownedVehicles) save.activeGarageVehicle else VehicleType.FLAMINGO_GT
        upgrades = save.upgrades
        ownedProperties.clear()
        ownedProperties.addAll(save.ownedProperties)
        claimedTurfs.clear()
        claimedTurfs.addAll(save.claimedTurfs)
        bestSurvivalWave = save.bestSurvivalWave
        introSeen = save.introSeen
        activeContract = null
        activeTurfWar = null
        activeSurvival = null
        gpsPinX = null
        gpsPinY = null
        currentTargetLock = null
        wantedEscalationTimer = 0f
        passiveIncomeTimer = 60f
        turfTributeTimer = 45f
        roadblocks.clear()
        ejectedDrivers.clear()
        hostiles.clear()
        chopper.active = false

        unlockedWeapons.clear()
        unlockedWeapons.addAll(save.unlockedWeapons.ifEmpty { setOf(WeaponType.PIXEL_PISTOL) })
        equippedWeapon = if (save.equippedWeapon in unlockedWeapons) save.equippedWeapon else WeaponType.PIXEL_PISTOL
        weaponAmmo.clear()
        WeaponType.entries.forEach { w ->
            weaponAmmo[w] = save.weaponAmmo[w] ?: if (w == WeaponType.PIXEL_PISTOL) 999 else w.ammoPackSize
        }
        fireCooldown = 0f

        driftScore = 0f
        driftMultiplier = 1
        isDriftingNow = false
        driftEndGraceTimer = 0f
        lastRearLeft = null
        lastRearRight = null

        audio.setSfxEnabled(sfxEnabled)
        audio.setRadioStation(radioStation)

        wantedStars = 0
        wantedCooldown = 0f
        bustProgress = 0f
        bannerTitle = null
        bannerSubtitle = null
        bannerReward = null
        bannerTimer = 0f
        dialogueQueue = emptyList()
        dialogueOnComplete = null

        val safePos = WorldMap.resolveBuildingCollision(save.playerX, save.playerY, 20f)
        val maxArmorVal = 100f + upgrades.armorLv * 25f
        val maxTurboVal = 100f + upgrades.turboLv * 25f
        player = PlayerEntity(
            x = safePos.first,
            y = safePos.second,
            angle = -1.57f,
            health = 100f,
            armor = (50f + upgrades.armorLv * 15f).coerceAtMost(maxArmorVal),
            maxArmor = maxArmorVal,
            turboEnergy = maxTurboVal,
            maxTurboEnergy = maxTurboVal,
        )
        cameraX = player.x
        cameraY = player.y

        vehicles.clear()
        vehicles.addAll(WorldMap.createInitialVehicles().map { it.copy() })
        replaceStarterVehicle(activeGarageVehicle, moveNearPlayer = false)

        pedestrians.clear()
        pedestrians.addAll(WorldMap.createInitialPedestrians().map { it.copy() })

        cassettes.clear()
        cassettes.addAll(
            WorldMap.initialCassettes.map {
                it.copy(collected = save.collectedCassettes.contains(it.id))
            },
        )

        sideRings.clear()
        sideRings.addAll(WorldMap.sideRaceRings.map { it.copy(cooldown = 0f) })

        ammoCrates.clear()
        ammoCrates.addAll(WorldMap.initialAmmoCrates.map { it.copy(cooldown = 0f) })

        drones.clear()
        drones.addAll(WorldMap.initialDrones.map { it.copy() })

        projectiles.clear()
        skidMarks.clear()
        particles.clear()
        floatingTexts.clear()
        rivalVehicleId = null
        activeMission = null
        missionTimer = null
        activeCheckpointIdx = 0

        if (startStory && !introSeen && completedMissions.isEmpty() && activeMissionIndex == 0) {
            introSeen = true
            val firstMission = MissionCatalog.storyMissions.firstOrNull()
            showDialogue(MissionCatalog.introActDialogue) {
                if (firstMission != null) {
                    beginMission(firstMission, showIntro = true)
                }
            }
        } else if (startStory && activeMissionIndex < MissionCatalog.storyMissions.size) {
            beginMission(MissionCatalog.storyMissions[activeMissionIndex], showIntro = true)
        }
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
        if (paused) {
            input.moveX = 0f
            input.moveY = 0f
            input.steerLeftHeld = false
            input.steerRightHeld = false
            input.gasHeld = false
            input.brakeHeld = false
            input.turboHeld = false
            input.driftHeld = false
            input.fireHeld = false
        }
        audio.setPaused(paused)
    }

    fun setDrivingControlMode(mode: DrivingControlMode) {
        drivingControlMode = mode
        input.steerLeftHeld = false
        input.steerRightHeld = false
        input.gasHeld = false
        input.brakeHeld = false
        input.moveX = 0f
        input.moveY = 0f
        saveNow()
        emitSnapshot()
    }

    fun toggleDrivingControlMode() {
        setDrivingControlMode(
            if (drivingControlMode == DrivingControlMode.JOYSTICK) DrivingControlMode.BUTTONS else DrivingControlMode.JOYSTICK,
        )
    }

    fun upgradeCarStat(stat: CarUpgradeStat): Boolean {
        val currentLv = upgrades.levelOf(stat)
        if (currentLv >= CarUpgrades.MAX_LEVEL) return false
        val cost = upgrades.nextCost(stat)
        if (cash < cost) {
            addFloatingText(player.x, player.y - 34f, "Thiếu $$cost!", Color(0xFFFF5E7E))
            return false
        }
        cash -= cost
        upgrades = upgrades.upgrade(stat)
        val newMaxArmor = 100f + upgrades.armorLv * 25f
        val newMaxTurbo = 100f + upgrades.turboLv * 25f
        player = player.copy(
            maxArmor = newMaxArmor,
            armor = (player.armor + 25f).coerceAtMost(newMaxArmor),
            maxTurboEnergy = newMaxTurbo,
            turboEnergy = (player.turboEnergy + 25f).coerceAtMost(newMaxTurbo),
        )
        audio.playPickup()
        spawnBurst(player.x, player.y, Color(0xFF6CE0CE), 10)
        addFloatingText(player.x, player.y - 34f, "${stat.labelVi} Lv.${currentLv + 1}!", Color(0xFF7BE8B3))
        saveNow()
        emitSnapshot()
        return true
    }

    fun buyOrSelectGarageVehicle(type: VehicleType): Boolean {
        if (!type.inShowroom) return false
        if (type !in ownedVehicles) {
            if (cash < type.price) {
                addFloatingText(player.x, player.y - 34f, "Thiếu $${type.price}!", Color(0xFFFF5E7E))
                return false
            }
            cash -= type.price
            ownedVehicles.add(type)
            audio.playMissionSuccess()
            addFloatingText(player.x, player.y - 34f, "ĐÃ MUA ${type.displayName}!", Color(0xFFFFE09E))
        } else {
            audio.playPickup()
        }
        activeGarageVehicle = type
        replaceStarterVehicle(type, moveNearPlayer = true)
        saveNow()
        emitSnapshot()
        return true
    }

    private fun replaceStarterVehicle(type: VehicleType, moveNearPlayer: Boolean) {
        val swatch = WorldMap.carPaintSwatches[carColorIndex.coerceIn(0, WorldMap.carPaintSwatches.lastIndex)]
        val idx = vehicles.indexOfFirst { it.id == 1 }
        val existing = if (idx >= 0) vehicles[idx] else null
        val x = if (moveNearPlayer) player.x else (existing?.x ?: 760f)
        val y = if (moveNearPlayer) player.y else (existing?.y ?: 1580f)
        val angle = if (moveNearPlayer) player.angle else (existing?.angle ?: -1.57f)
        val controlled = moveNearPlayer && player.vehicleId == 1
        val newVeh = VehicleEntity(
            id = 1,
            type = type,
            x = x,
            y = y,
            angle = angle,
            primaryColor = swatch.first,
            accentColor = swatch.second,
            health = type.maxHealth + upgrades.armorLv * 25f,
            isPlayerControlled = controlled,
        )
        if (idx >= 0) {
            vehicles[idx] = newVeh
        } else {
            vehicles.add(0, newVeh)
        }
        if (moveNearPlayer) {
            player.vehicleId = 1
            newVeh.isPlayerControlled = true
        }
    }

    fun startSideContract(type: SideContractType) {
        activeContract = when (type) {
            SideContractType.DRIFT_CONTRACT -> SideContractState(
                type = type,
                timeLeftSec = type.timeLimitSec,
                targetPoints = 260,
                progressPoints = 0,
            )
            SideContractType.DELIVERY_CONTRACT -> {
                val pick = deliveryDestinations.filter {
                    hypot(it.first - player.x, it.second - player.y) > 420f
                }.randomOrNull() ?: deliveryDestinations.first()
                SideContractState(
                    type = type,
                    timeLeftSec = type.timeLimitSec,
                    destX = pick.first,
                    destY = pick.second,
                    destLabel = pick.third,
                )
            }
            SideContractType.PARAMEDIC_CONTRACT -> SideContractState(
                type = type,
                timeLeftSec = type.timeLimitSec,
                destX = WorldMap.HOSPITAL_X,
                destY = WorldMap.HOSPITAL_Y,
                destLabel = "Bệnh Viện Vịnh 86",
            )
        }
        audio.playPickup()
        showBanner(
            type.titleVi.uppercase(),
            when (type) {
                SideContractType.DRIFT_CONTRACT -> "Đạt 260 điểm Drift trong 45s!"
                SideContractType.DELIVERY_CONTRACT -> "Giao tới ${activeContract?.destLabel} trong 42s!"
                SideContractType.PARAMEDIC_CONTRACT -> "Chở bệnh nhân về Bệnh Viện Vịnh 86!"
            },
            null,
            isFailure = false,
            duration = 2.8f,
        )
        emitSnapshot()
    }

    fun cancelSideContract() {
        activeContract = null
        emitSnapshot()
    }

    fun selectDriftSmoke(index: Int) {
        driftSmokeIndex = index.coerceIn(0, DriftSmokeColor.entries.lastIndex)
        audio.playPickup()
        saveNow()
        emitSnapshot()
    }

    fun triggerHorn() {
        audio.playHorn()
        if (player.vehicleId != null) {
            addFloatingText(player.x, player.y - 34f, "BÍP BÍP!", Color(0xFFFFE09E))
            for (i in 0 until pedestrians.size) {
                val ped = pedestrians[i]
                if (hypot(ped.x - player.x, ped.y - player.y) < 160f) {
                    ped.angle = atan2(ped.y - player.y, ped.x - player.x)
                    ped.panicTimer = 1.6f
                }
            }
        }
    }

    fun setGpsPin(worldX: Float, worldY: Float) {
        val px = gpsPinX
        val py = gpsPinY
        if (px != null && py != null && hypot(px - worldX, py - worldY) < 110f) {
            gpsPinX = null
            gpsPinY = null
            addFloatingText(player.x, player.y - 32f, "Đã xóa ghim GPS", Color(0xFFFFC890))
        } else {
            gpsPinX = worldX.coerceIn(80f, WorldMap.WORLD_WIDTH - 80f)
            gpsPinY = worldY.coerceIn(390f, WorldMap.WORLD_HEIGHT - 80f)
            audio.playPickup()
        }
        emitSnapshot()
    }

    fun clearGpsPin() {
        gpsPinX = null
        gpsPinY = null
        emitSnapshot()
    }

    fun buyProperty(propertyId: String): Boolean {
        val prop = WorldMap.properties.firstOrNull { it.id == propertyId } ?: return false
        if (prop.id in ownedProperties) return false
        if (cash < prop.price) {
            addFloatingText(player.x, player.y - 34f, "Thiếu $${prop.price}!", Color(0xFFFF5E7E))
            return false
        }
        cash -= prop.price
        ownedProperties.add(prop.id)
        audio.playMissionSuccess()
        showBanner("ĐÃ MUA TÀI SẢN!", "${prop.name} (+$${prop.incomePerCycle}/60s)", null, isFailure = false, duration = 3.2f)
        saveNow()
        emitSnapshot()
        return true
    }

    fun startTurfWar(turfId: String) {
        val turf = WorldMap.turfZones.firstOrNull { it.id == turfId } ?: return
        if (turf.id in claimedTurfs) {
            addFloatingText(player.x, player.y - 34f, "Quận này đã thuộc về bạn!", Color(0xFF6CE0CE))
            return
        }
        hostiles.removeAll { it.turfId != null }
        val count = if (graphicsQuality == GraphicsQuality.ULTRA_LOW) 3 else 5
        repeat(count) { idx ->
            val a = (idx.toFloat() / count) * 6.283f
            val sx = (turf.centerX + cos(a) * 140f).coerceIn(WorldMap.BEACH_EDGE_X + 60f, WorldMap.WORLD_WIDTH - 80f)
            val sy = (turf.centerY + sin(a) * 120f).coerceIn(460f, WorldMap.WORLD_HEIGHT - 80f)
            val safe = WorldMap.resolveBuildingCollision(sx, sy, 18f)
            hostiles.add(
                HostileEnemy(
                    id = nextDynamicEnemyId++,
                    x = safe.first,
                    y = safe.second,
                    health = if (idx == 0) 90f else 55f,
                    maxHealth = if (idx == 0) 90f else 55f,
                    isBoss = idx == 0,
                    turfId = turf.id,
                    shirtColor = if (idx == 0) Color(0xFFFF4D6D) else Color(0xFFD96459),
                ),
            )
        }
        activeTurfWar = TurfWarState(turf.id, turf.name, count, count)
        player.x = turf.centerX
        player.y = turf.centerY
        player.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid }?.isPlayerControlled = false }
        player.vehicleId = null
        audio.playMissionSuccess()
        showBanner("CHIẾM ĐỊA BÀN: ${turf.name}", "Hạ gục $count tay súng Rắn Đỏ!", null, isFailure = false, duration = 3f)
        emitSnapshot()
    }

    fun startNightSurvival() {
        timeOfDay = TimeOfDay.NIGHT
        hostiles.removeAll { it.isSurvival }
        player.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid }?.isPlayerControlled = false }
        player.vehicleId = null
        player.x = WorldMap.SURVIVAL_ARENA_X
        player.y = WorldMap.SURVIVAL_ARENA_Y
        spawnSurvivalWave(1)
        emitSnapshot()
    }

    private fun spawnSurvivalWave(wave: Int) {
        val count = (2 + wave).coerceAtMost(if (graphicsQuality == GraphicsQuality.ULTRA_LOW) 4 else 7)
        repeat(count) { idx ->
            val a = (idx.toFloat() / count) * 6.283f
            val sx = (WorldMap.SURVIVAL_ARENA_X + cos(a) * 190f).coerceIn(WorldMap.BEACH_EDGE_X + 80f, WorldMap.WORLD_WIDTH - 60f)
            val sy = (WorldMap.SURVIVAL_ARENA_Y + sin(a) * 150f).coerceIn(460f, WorldMap.WORLD_HEIGHT - 60f)
            val safe = WorldMap.resolveBuildingCollision(sx, sy, 18f)
            hostiles.add(
                HostileEnemy(
                    id = nextDynamicEnemyId++,
                    x = safe.first,
                    y = safe.second,
                    health = 45f + wave * 12f,
                    maxHealth = 45f + wave * 12f,
                    isBoss = wave >= 3 && idx == 0,
                    isSurvival = true,
                    shirtColor = Color(0xFFC09BFF),
                ),
            )
        }
        activeSurvival = SurvivalState(wave = wave, remainingEnemies = count)
        if (wave > bestSurvivalWave) {
            bestSurvivalWave = wave
            saveNow()
        }
        showBanner("ĐẤU TRƯỜNG ĐỢT $wave", "Hạ $count kẻ địch ở Bến Cảng!", null, isFailure = false, duration = 2.6f)
    }

    fun replayIntroStory() {
        showDialogue(MissionCatalog.introActDialogue)
        emitSnapshot()
    }

    fun applyCheatCode(rawCode: String): String {
        val code = rawCode.trim().uppercase()
        return when (code) {
            "MAUGIAP" -> {
                player.health = 100f
                player.armor = player.maxArmor
                player.turboEnergy = player.maxTurboEnergy
                audio.playCheat()
                showBanner("MÃ: ĐẦY MÁU & GIÁP!", "Hồi phục 100% sinh lực & Turbo", null, isFailure = false)
                emitSnapshot()
                "Đã hồi đầy Máu, Giáp và Turbo!"
            }
            "VUKHI" -> {
                WeaponType.entries.forEach { w ->
                    unlockedWeapons.add(w)
                    weaponAmmo[w] = w.maxAmmo
                }
                audio.playCheat()
                showBanner("MÃ: KHO VŨ KHÍ ĐẦY ĐỦ!", "Mở khóa cả 6 vũ khí & đạn tối đa", null, isFailure = false)
                saveNow()
                emitSnapshot()
                "Đã mở khóa toàn bộ 6 vũ khí!"
            }
            "SIEUXE" -> {
                ownedVehicles.add(VehicleType.SOLSTICE_86)
                activeGarageVehicle = VehicleType.SOLSTICE_86
                replaceStarterVehicle(VehicleType.SOLSTICE_86, moveNearPlayer = true)
                audio.playCheat()
                showBanner("MÃ: SIÊU XE!", "Triệu hồi Solstice '86!", null, isFailure = false)
                emitSnapshot()
                "Đã gọi siêu xe Solstice '86!"
            }
            "MOTO86" -> {
                ownedVehicles.add(VehicleType.NEON_MOTO)
                activeGarageVehicle = VehicleType.NEON_MOTO
                replaceStarterVehicle(VehicleType.NEON_MOTO, moveNearPlayer = true)
                audio.playCheat()
                showBanner("MÃ: NEON MOTO!", "Triệu hồi mô tô thể thao!", null, isFailure = false)
                emitSnapshot()
                "Đã gọi Neon Moto!"
            }
            "XASAO" -> {
                setWanted(0)
                audio.playCheat()
                showBanner("MÃ: XÓA TRUY NÃ!", "Toàn bộ cảnh sát rút lui", null, isFailure = false)
                emitSnapshot()
                "Đã xóa sạch sao truy nã!"
            }
            "TIEN86" -> {
                cash += 1000
                totalCashEarned += 1000
                audio.playCheat()
                showBanner("MÃ: +$1,000!", "Nạp nóng quỹ Vịnh 86", 1000, isFailure = false)
                saveNow()
                emitSnapshot()
                "Đã cộng thêm $1,000!"
            }
            else -> "Mã không đúng! Thử: MAUGIAP, VUKHI, SIEUXE, MOTO86, XASAO, TIEN86"
        }
    }

    fun toggleCameraMode() {
        cameraMode = if (cameraMode == CameraMode.ANGLED_3D) CameraMode.TOP_DOWN else CameraMode.ANGLED_3D
        saveNow()
        emitSnapshot()
    }

    fun cycleTimeOfDay() {
        val all = TimeOfDay.entries
        timeOfDay = all[(timeOfDay.ordinal + 1) % all.size]
        if (timeOfDay == TimeOfDay.NIGHT_RAIN) {
            rainIntensity = rainIntensity.coerceAtLeast(0.55f)
            addFloatingText(player.x, player.y - 38f, "Mưa đêm 1986 • Đường trơn!", Color(0xFF9BF6FF))
        }
        saveNow()
        emitSnapshot()
    }

    fun cycleRadio() {
        val all = RadioStation.entries
        radioStation = all[(radioStation.ordinal + 1) % all.size]
        audio.setRadioStation(radioStation)
        saveNow()
        emitSnapshot()
    }

    fun setRadio(station: RadioStation) {
        radioStation = station
        audio.setRadioStation(station)
        saveNow()
        emitSnapshot()
    }

    fun toggleSfx() {
        sfxEnabled = !sfxEnabled
        audio.setSfxEnabled(sfxEnabled)
        saveNow()
        emitSnapshot()
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        graphicsQuality = quality
        if (quality.maxSkidMarks == 0) {
            skidMarks.clear()
        } else if (skidMarks.size > quality.maxSkidMarks) {
            repeat(skidMarks.size - quality.maxSkidMarks) { skidMarks.removeAt(0) }
        }
        if (particles.size > quality.maxParticles) {
            repeat(particles.size - quality.maxParticles) { particles.removeAt(0) }
        }
        saveNow()
        emitSnapshot()
    }

    fun setFpsTarget(target: FpsTarget) {
        fpsTarget = target
        saveNow()
        emitSnapshot()
    }

    fun toggleShowFpsCounter() {
        showFpsCounter = !showFpsCounter
        saveNow()
        emitSnapshot()
    }

    fun updateMeasuredFps(fps: Int) {
        currentFps = fps.coerceIn(1, 144)
    }

    fun applyInitialLowRamDefaults(quality: GraphicsQuality, target: FpsTarget) {
        graphicsQuality = quality
        fpsTarget = target
        radioStation = RadioStation.OFF
        audio.setLowRamMode(true)
        audio.setRadioStation(RadioStation.OFF)
    }

    fun trimTransientMemory() {
        skidMarks.clear()
        particles.clear()
        floatingTexts.clear()
        if (projectiles.size > 16) {
            projectiles.subList(0, projectiles.size - 16).clear()
        }
        audio.trimMemory()
    }

    private fun maxFloatingTexts(): Int = when (graphicsQuality) {
        GraphicsQuality.ULTRA_LOW -> 8
        GraphicsQuality.LOW -> 14
        GraphicsQuality.MEDIUM -> 22
        GraphicsQuality.HIGH -> 32
    }

    private fun maxProjectiles(): Int = when (graphicsQuality) {
        GraphicsQuality.ULTRA_LOW -> 20
        GraphicsQuality.LOW -> 34
        GraphicsQuality.MEDIUM -> 52
        GraphicsQuality.HIGH -> 72
    }

    private fun addParticle(p: Particle) {
        val maxP = graphicsQuality.maxParticles
        if (maxP <= 0) return
        val overflow = (particles.size + 1) - maxP
        if (overflow > 0) {
            particles.subList(0, overflow.coerceAtMost(particles.size)).clear()
        }
        particles.add(p)
    }

    private fun addProjectile(p: ProjectileEntity) {
        val maxP = maxProjectiles()
        val overflow = (projectiles.size + 1) - maxP
        if (overflow > 0) {
            projectiles.subList(0, overflow.coerceAtMost(projectiles.size)).clear()
        }
        projectiles.add(p)
    }

    private fun safeFloat(value: Float, fallback: Float = 0f): Float {
        return if (value.isFinite()) value else fallback
    }

    // === WEAPON ARSENAL ACTIONS ===
    fun cycleWeapon() {
        val list = WeaponType.entries.filter { it in unlockedWeapons }
        if (list.size <= 1) return
        val nextIdx = (list.indexOf(equippedWeapon) + 1) % list.size
        equippedWeapon = list[nextIdx]
        audio.playCarDoor()
        addFloatingText(player.x, player.y - 34f, equippedWeapon.shortName, equippedWeapon.color)
        saveNow()
        emitSnapshot()
    }

    fun buyOrEquipWeapon(weapon: WeaponType): Boolean {
        if (weapon in unlockedWeapons) {
            equippedWeapon = weapon
            audio.playCarDoor()
            saveNow()
            emitSnapshot()
            return true
        }
        if (cash < weapon.price) {
            addFloatingText(player.x, player.y - 30f, "Thiếu tiền!", Color(0xFFFF5E7E))
            return false
        }
        cash -= weapon.price
        unlockedWeapons.add(weapon)
        equippedWeapon = weapon
        weaponAmmo[weapon] = (weaponAmmo[weapon] ?: 0).coerceAtLeast(weapon.ammoPackSize).coerceAtMost(weapon.maxAmmo)
        audio.playPickup()
        addFloatingText(player.x, player.y - 32f, "MỞ KHÓA ${weapon.shortName}!", weapon.color)
        saveNow()
        emitSnapshot()
        return true
    }

    fun refillWeaponAmmo(weapon: WeaponType): Boolean {
        if (weapon == WeaponType.PIXEL_PISTOL) return false
        if (weapon !in unlockedWeapons) return false
        val current = weaponAmmo[weapon] ?: 0
        if (current >= weapon.maxAmmo) return false
        if (cash < weapon.ammoPrice) {
            addFloatingText(player.x, player.y - 30f, "Thiếu tiền!", Color(0xFFFF5E7E))
            return false
        }
        cash -= weapon.ammoPrice
        weaponAmmo[weapon] = (current + weapon.ammoPackSize).coerceAtMost(weapon.maxAmmo)
        audio.playPickup()
        addFloatingText(player.x, player.y - 30f, "+${weapon.ammoPackSize} ĐẠN", weapon.color)
        saveNow()
        emitSnapshot()
        return true
    }

    fun triggerFireOnce() {
        fireCurrentWeapon()
    }

    private fun fireCurrentWeapon() {
        if (dialogueQueue.isNotEmpty() || fireCooldown > 0f) return
        val w = equippedWeapon
        val currentAmmo = weaponAmmo[w] ?: 0
        if (w != WeaponType.PIXEL_PISTOL && currentAmmo <= 0) {
            // Auto switch back to unlimited pistol smoothly
            equippedWeapon = WeaponType.PIXEL_PISTOL
            addFloatingText(player.x, player.y - 34f, "Hết đạn → LỤC 86", Color(0xFFFFE09E))
            emitSnapshot()
            return
        }

        if (w != WeaponType.PIXEL_PISTOL) {
            weaponAmmo[w] = (currentAmmo - 1).coerceAtLeast(0)
        }
        fireCooldown = w.fireRateSec

        // Auto-aim assist toward nearest rival/drone/patrol within range
        val aimAngle = computeAutoAimAngle(w.range)
        if (player.vehicleId == null) {
            player.angle = aimAngle
        }

        val muzzleX = player.x + cos(aimAngle) * 26f
        val muzzleY = player.y + sin(aimAngle) * 26f
        spawnBurst(muzzleX, muzzleY, w.color, if (w == WeaponType.TROPIC_SHOTGUN) 6 else 3)

        val life = w.range / w.projectileSpeed
        repeat(w.pellets) { idx ->
            val spreadOffset = if (w.pellets > 1) {
                val frac = (idx.toFloat() / (w.pellets - 1)) - 0.5f
                frac * w.spreadRad * 2f + (Random.nextFloat() - 0.5f) * 0.05f
            } else {
                (Random.nextFloat() - 0.5f) * w.spreadRad
            }
            val a = aimAngle + spreadOffset
            addProjectile(
                ProjectileEntity(
                    x = muzzleX,
                    y = muzzleY,
                    vx = cos(a) * w.projectileSpeed,
                    vy = sin(a) * w.projectileSpeed,
                    life = life,
                    damage = w.damage,
                    color = w.color,
                    isSonic = w.isSonic,
                    fromPlayer = true,
                    radius = if (w.isSonic) 12f else 6.5f,
                ),
            )
        }

        cameraShake = when (w) {
            WeaponType.TROPIC_SHOTGUN -> 4.2f
            WeaponType.SONIC_LAUNCHER -> 5.0f
            WeaponType.SYNTH_SMG -> 1.8f
            else -> 1.5f
        }

        when (w) {
            WeaponType.PIXEL_PISTOL -> audio.playShotPistol()
            WeaponType.SYNTH_SMG -> audio.playShotSmg()
            WeaponType.TROPIC_SHOTGUN -> audio.playShotShotgun()
            WeaponType.SONIC_LAUNCHER -> audio.playSonicLaunch()
            WeaponType.NEON_KATANA -> audio.playSlash()
            WeaponType.PLASMA_RIFLE -> audio.playShotPlasma()
        }
    }

    private fun updateTargetLock(maxRange: Float): TargetLockInfo? {
        var best: TargetLockInfo? = null
        var bestScore = Float.MAX_VALUE

        rivalVehicleId?.let { id ->
            vehicles.firstOrNull { it.id == id }?.let { v ->
                val d = hypot(v.x - player.x, v.y - player.y)
                if (d < maxRange * 1.15f) {
                    bestScore = d * 0.4f
                    best = TargetLockInfo(v.x, v.y, v.type.displayName, (v.health / 220f).coerceIn(0f, 1f))
                }
            }
        }
        for (h in hostiles) {
            val d = hypot(h.x - player.x, h.y - player.y)
            if (d < maxRange && d < bestScore) {
                bestScore = d
                best = TargetLockInfo(h.x, h.y, if (h.isBoss) "TRÙM RẮN ĐỎ" else "RẮN ĐỎ", (h.health / h.maxHealth).coerceIn(0f, 1f))
            }
        }
        for (ed in ejectedDrivers) {
            if (!ed.retaliating) continue
            val d = hypot(ed.x - player.x, ed.y - player.y)
            if (d < maxRange && d < bestScore) {
                bestScore = d
                best = TargetLockInfo(ed.x, ed.y, if (ed.role == DriverRole.POLICE) "CẢNH SÁT" else "TÀI XẾ", (ed.health / ed.maxHealth).coerceIn(0f, 1f))
            }
        }
        for (drone in drones) {
            if (drone.respawnTimer > 0f) continue
            val d = hypot(drone.x - player.x, drone.y - player.y)
            if (d < maxRange && d < bestScore) {
                bestScore = d
                best = TargetLockInfo(drone.x, drone.y, "DRONE", (drone.health / drone.maxHealth).coerceIn(0f, 1f))
            }
        }
        if (wantedStars > 0) {
            for (v in vehicles) {
                if (!v.isPatrol || v.isPlayerControlled) continue
                val d = hypot(v.x - player.x, v.y - player.y)
                if (d < maxRange && d < bestScore) {
                    bestScore = d
                    best = TargetLockInfo(v.x, v.y, "TUẦN TRA", (v.health / v.type.maxHealth).coerceIn(0f, 1f))
                }
            }
        }
        return best
    }

    private fun computeAutoAimAngle(maxRange: Float): Float {
        val lock = updateTargetLock(maxRange)
        currentTargetLock = lock
        return if (lock != null) atan2(lock.y - player.y, lock.x - player.x) else player.angle
    }

    fun startMissionById(missionId: Int) {
        val idx = MissionCatalog.storyMissions.indexOfFirst { it.id == missionId }
        if (idx >= 0) {
            activeMissionIndex = idx
            beginMission(MissionCatalog.storyMissions[idx], showIntro = true)
            emitSnapshot()
        }
    }

    fun restartActiveMission() {
        val mission = activeMission
            ?: MissionCatalog.storyMissions.getOrNull(activeMissionIndex)
            ?: return
        player.health = 100f
        player.armor = 50f
        player.turboEnergy = 100f
        if (mission.type == MissionType.INTERCEPT_RIVAL || mission.type == MissionType.ESCAPE_AND_RESPRAY) {
            player.x = 760f
            player.y = 1440f
        }
        player.vehicleId?.let { vid ->
            vehicles.firstOrNull { it.id == vid }?.let { v ->
                v.x = player.x
                v.y = player.y
                v.speed = 0f
                v.vx = 0f
                v.vy = 0f
                v.health = v.type.maxHealth
            }
        }
        beginMission(mission, showIntro = false)
        showBanner(mission.chapterTitle, "Bắt đầu lại: ${mission.title}", null, isFailure = false)
        emitSnapshot()
    }

    private fun beginMission(mission: MissionDef, showIntro: Boolean) {
        rivalVehicleId?.let { rid -> vehicles.removeAll { it.id == rid } }
        rivalVehicleId = null

        activeMission = mission
        activeCheckpointIdx = 0
        missionTimer = mission.timeLimitSec
        bustProgress = 0f

        if (mission.startWantStars > 0) {
            setWanted(mission.startWantStars)
        }

        if (mission.type == MissionType.INTERCEPT_RIVAL) {
            val van = VehicleEntity(
                id = nextDynamicVehicleId++,
                type = VehicleType.BREEZE_VAN,
                x = 760f,
                y = 980f,
                angle = -1.57f,
                primaryColor = Color(0xFF4B3570),
                accentColor = Color(0xFFFF7F96),
                health = 220f,
                isRivalTarget = true,
                trafficAxisHorizontal = false,
                trafficDir = -1f,
            )
            vehicles.add(van)
            rivalVehicleId = van.id
        }

        if (showIntro && mission.introDialogue.isNotEmpty()) {
            showDialogue(mission.introDialogue)
        }
    }

    private fun showDialogue(lines: List<DialogueLine>, onComplete: (() -> Unit)? = null) {
        dialogueQueue = lines
        dialogueIndex = 0
        dialogueOnComplete = onComplete
        emitSnapshot()
    }

    fun advanceDialogue() {
        if (dialogueQueue.isEmpty()) return
        dialogueIndex++
        if (dialogueIndex >= dialogueQueue.size) {
            val callback = dialogueOnComplete
            dialogueQueue = emptyList()
            dialogueIndex = 0
            dialogueOnComplete = null
            callback?.invoke()
        }
        emitSnapshot()
    }

    fun skipDialogue() {
        if (dialogueQueue.isEmpty()) return
        val callback = dialogueOnComplete
        dialogueQueue = emptyList()
        dialogueIndex = 0
        dialogueOnComplete = null
        callback?.invoke()
        emitSnapshot()
    }

    private fun showBanner(title: String, subtitle: String?, reward: Int?, isFailure: Boolean, duration: Float = 3.2f) {
        bannerTitle = title
        bannerSubtitle = subtitle
        bannerReward = reward
        bannerIsFailure = isFailure
        bannerTimer = duration
    }

    private fun setWanted(stars: Int) {
        val clamped = stars.coerceIn(0, 5)
        if (clamped > wantedStars) {
            wantedCooldown = 22f
            spawnPatrolsForWanted(clamped)
            if (clamped >= 3) {
                spawnRoadblocksForWanted(clamped)
            }
            if (clamped >= 4 && !chopper.active) {
                chopper.active = true
                chopper.x = player.x + 320f
                chopper.y = player.y - 260f
            }
        } else if (clamped == 0) {
            wantedCooldown = 0f
            wantedEscalationTimer = 0f
            bustProgress = 0f
            vehicles.removeAll { it.isPatrol && !it.isPlayerControlled }
            roadblocks.clear()
            chopper.active = false
        } else if (clamped < 3) {
            roadblocks.clear()
            chopper.active = false
        } else if (clamped < 4) {
            chopper.active = false
        }
        wantedStars = clamped
    }

    private fun spawnPatrolsForWanted(stars: Int) {
        val maxPatrols = if (graphicsQuality == GraphicsQuality.ULTRA_LOW) stars.coerceAtMost(3) else stars.coerceAtMost(5)
        val currentCount = vehicles.count { it.isPatrol && !it.isPlayerControlled }
        val needed = (maxPatrols - currentCount).coerceAtLeast(0)
        repeat(needed) { idx ->
            val offsetAngle = idx * 1.45f + worldTime
            val dist = 520f + idx * 95f
            val sx = (player.x + cos(offsetAngle) * dist).coerceIn(WorldMap.BEACH_EDGE_X + 120f, WorldMap.WORLD_WIDTH - 220f)
            val sy = (player.y + sin(offsetAngle) * dist).coerceIn(460f, WorldMap.WORLD_HEIGHT - 220f)
            val resolved = WorldMap.resolveBuildingCollision(sx, sy, 32f)
            vehicles.add(
                VehicleEntity(
                    id = nextDynamicVehicleId++,
                    type = VehicleType.PATROL_CRUISER,
                    x = resolved.first,
                    y = resolved.second,
                    angle = atan2(player.y - resolved.second, player.x - resolved.first),
                    primaryColor = Color(0xFFFFF5EA),
                    accentColor = Color(0xFF392759),
                    isPatrol = true,
                ),
            )
        }
    }

    private fun spawnRoadblocksForWanted(stars: Int) {
        val maxBlocks = graphicsQuality.maxRoadblocks.coerceAtMost(stars)
        if (roadblocks.size >= maxBlocks) return
        val candidates = listOf(
            Triple(1560f, 1120f, true),
            Triple(1560f, 1740f, true),
            Triple(1160f, 1395f, false),
            Triple(1960f, 2135f, false),
            Triple(2360f, 1120f, true),
            Triple(760f, 1120f, true),
        )
        for ((bx, by, horiz) in candidates) {
            if (roadblocks.size >= maxBlocks) break
            val dPlayer = hypot(bx - player.x, by - player.y)
            if (dPlayer < 260f || dPlayer > 1400f) continue
            val exists = roadblocks.any { hypot(it.x - bx, it.y - by) < 120f }
            if (!exists) {
                roadblocks.add(RoadblockEntity(id = nextRoadblockId++, x = bx, y = by, horizontal = horiz))
            }
        }
    }

    fun triggerEnterExitVehicle() {
        if (dialogueQueue.isNotEmpty()) return
        val currentVid = player.vehicleId
        if (currentVid != null) {
            bankDriftCombo()
            lastRearLeft = null
            lastRearRight = null
            val v = vehicles.firstOrNull { it.id == currentVid }
            if (v != null) {
                v.isPlayerControlled = false
                // Smart exit side selection: test left door, right door, rear, front so player never gets stuck
                val candidates = listOf(
                    v.angle - (PI / 2.0).toFloat() to (v.type.width * 0.5f + 28f),
                    v.angle + (PI / 2.0).toFloat() to (v.type.width * 0.5f + 28f),
                    v.angle + PI.toFloat() to (v.type.length * 0.5f + 26f),
                    v.angle to (v.type.length * 0.5f + 26f),
                )
                var chosen = v.x to (v.y - 44f)
                for ((dir, dist) in candidates) {
                    val tx = v.x + cos(dir) * dist
                    val ty = v.y + sin(dir) * dist
                    if (v.type.isBoat || WorldMap.isWalkableSpot(tx, ty, 16f)) {
                        chosen = if (v.type.isBoat && WorldMap.isInOcean(tx, ty)) {
                            // Step out onto nearest safe shoreline/pier
                            WorldMap.OCEAN_EDGE_X + 26f to ty
                        } else {
                            tx to ty
                        }
                        break
                    }
                }
                player.x = chosen.first
                player.y = chosen.second
                player.angle = v.angle
                player.vx = 0f
                player.vy = 0f
                audio.playCarDoor()
            }
            player.vehicleId = null
        } else {
            val nearest = findNearestVehicle(108f) ?: return
            // Carjack tumble & eject if vehicle had a driver (traffic, patrol, or rival)
            if (nearest.isTraffic || nearest.isPatrol || nearest.isRivalTarget) {
                val ejectSide = nearest.angle - (PI / 2.0).toFloat()
                val role = when {
                    nearest.isPatrol -> DriverRole.POLICE
                    nearest.isRivalTarget -> DriverRole.RIVAL
                    nearest.type == VehicleType.COMET_TAXI -> DriverRole.CIVILIAN
                    else -> if (Random.nextFloat() < 0.28f) DriverRole.GANG else DriverRole.CIVILIAN
                }
                val shirtCol = when (role) {
                    DriverRole.POLICE -> Color(0xFF4CC9F0)
                    DriverRole.RIVAL -> Color(0xFFFF4D6D)
                    DriverRole.GANG -> Color(0xFFFF7F96)
                    DriverRole.CIVILIAN -> Color(0xFFFFE09E)
                }
                if (ejectedDrivers.size >= 6) ejectedDrivers.removeAt(0)
                ejectedDrivers.add(
                    EjectedDriver(
                        id = nextDynamicEnemyId++,
                        x = nearest.x + cos(ejectSide) * 26f,
                        y = nearest.y + sin(ejectSide) * 26f,
                        vx = cos(ejectSide) * 240f,
                        vy = sin(ejectSide) * 240f,
                        spinAngle = 0f,
                        tumbleTimer = 0.72f,
                        standUpTimer = 0.55f,
                        role = role,
                        shirtColor = shirtCol,
                        retaliating = role != DriverRole.CIVILIAN,
                    ),
                )
                audio.playEjectTumble()
                spawnBurst(nearest.x + cos(ejectSide) * 32f, nearest.y + sin(ejectSide) * 32f, Color(0xFFDFFAF7), 8)
                addFloatingText(nearest.x, nearest.y - 34f, "CƯỚP XE!", Color(0xFFFFE09E))
                if (role == DriverRole.POLICE && wantedStars < 2) {
                    setWanted(2)
                } else if (role != DriverRole.CIVILIAN && wantedStars < 1) {
                    setWanted(1)
                }
            }
            nearest.isPlayerControlled = true
            nearest.isTraffic = false
            player.vehicleId = nearest.id
            player.x = nearest.x
            player.y = nearest.y
            player.angle = nearest.angle
            audio.playCarDoor()
            spawnBurst(nearest.x, nearest.y, Color(0xFF6CE0CE), 8)
            addFloatingText(nearest.x, nearest.y - 26f, nearest.type.displayName, Color(0xFFFFE09E))
        }
        emitSnapshot()
    }

    fun triggerDash() {
        if (dialogueQueue.isNotEmpty() || player.vehicleId != null) return
        if (player.dashCooldown > 0f) return
        player.dashTimer = 0.22f
        player.dashCooldown = 1.15f
        audio.playTurbo()
        val dx = if (hypot(input.moveX, input.moveY) > 0.1f) input.moveX else cos(player.angle)
        val dy = if (hypot(input.moveX, input.moveY) > 0.1f) input.moveY else sin(player.angle)
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        player.vx = (dx / len) * 600f
        player.vy = (dy / len) * 600f
        player.angle = atan2(player.vy, player.vx)
        spawnBurst(player.x, player.y, Color(0xFF6CE0CE), 10)
    }

    fun triggerDodgeRoll() {
        if (dialogueQueue.isNotEmpty() || player.vehicleId != null) return
        if (player.rollCooldown > 0f) return
        player.rollTimer = 0.36f
        player.rollCooldown = 0.95f
        player.invulnTimer = 0.42f
        val dx = if (hypot(input.moveX, input.moveY) > 0.1f) input.moveX else cos(player.angle)
        val dy = if (hypot(input.moveX, input.moveY) > 0.1f) input.moveY else sin(player.angle)
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        player.vx = (dx / len) * 410f
        player.vy = (dy / len) * 410f
        player.angle = atan2(player.vy, player.vx)
        audio.playRoll()
        spawnBurst(player.x, player.y, Color(0xFFDFFAF7), 8)
    }

    fun triggerPulseWave() {
        if (dialogueQueue.isNotEmpty()) return
        if (player.waveCooldown > 0f) return
        player.waveCooldown = 1.6f
        cameraShake = 5.5f
        audio.playPulseWave()
        triggerSonicRingAt(player.x, player.y, 210f, 36f)
    }

    private fun triggerSonicRingAt(cx: Float, cy: Float, range: Float, damage: Float) {
        addParticle(
            Particle(x = cx, y = cy, vx = 0f, vy = 0f, life = 0.55f, maxLife = 0.55f, size = 24f, color = Color(0xFF6CE0CE), isRing = true),
        )
        addParticle(
            Particle(x = cx, y = cy, vx = 0f, vy = 0f, life = 0.42f, maxLife = 0.42f, size = 16f, color = Color(0xFFFF7F96), isRing = true),
        )

        var rivalHit: VehicleEntity? = null
        for (i in 0 until vehicles.size) {
            val v = vehicles[i]
            if (v.isPlayerControlled) continue
            val d = hypot(v.x - cx, v.y - cy)
            if (d.isFinite() && d < range && d > 1f) {
                val nx = (v.x - cx) / d
                val ny = (v.y - cy) / d
                v.vx = safeFloat(v.vx + nx * 240f)
                v.vy = safeFloat(v.vy + ny * 240f)
                v.speed *= 0.45f
                v.hitFlash = 0.3f
                if (v.isRivalTarget) {
                    rivalHit = v
                } else if (v.isPatrol) {
                    v.health = (v.health - damage * 0.6f).coerceAtLeast(20f)
                    addFloatingText(v.x, v.y - 26f, "KHỰNG LẠI!", Color(0xFF6CE0CE))
                }
            }
        }
        // Apply rival damage after loop to avoid ConcurrentModificationException
        rivalHit?.let { damageRivalVehicle(it, damage) }

        for (i in 0 until drones.size) {
            val drone = drones[i]
            if (drone.respawnTimer > 0f) continue
            if (hypot(drone.x - cx, drone.y - cy) < range) {
                damageDrone(drone, damage)
            }
        }
        for (i in 0 until pedestrians.size) {
            val ped = pedestrians[i]
            val d = hypot(ped.x - cx, ped.y - cy)
            if (d.isFinite() && d < range && d > 1f) {
                ped.angle = atan2(ped.y - cy, ped.x - cx)
                ped.panicTimer = 2.0f
            }
        }
    }

    fun applyGarageRepairAndPaint(swatchIndex: Int? = null): Boolean {
        val cost = 150
        if (cash < cost) {
            addFloatingText(player.x, player.y - 30f, "Thiếu tiền!", Color(0xFFFF5E7E))
            return false
        }
        cash -= cost
        carColorIndex = swatchIndex?.coerceIn(0, WorldMap.carPaintSwatches.lastIndex)
            ?: ((carColorIndex + 1) % WorldMap.carPaintSwatches.size)
        val swatch = WorldMap.carPaintSwatches[carColorIndex]
        val v = player.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
            ?: findNearestVehicle(160f)
            ?: vehicles.firstOrNull { it.id == 1 }
        v?.let {
            it.health = it.type.maxHealth
            it.primaryColor = swatch.first
            it.accentColor = swatch.second
            spawnBurst(it.x, it.y, swatch.first, 14)
        }
        player.health = player.maxHealth
        player.armor = player.maxArmor
        player.turboEnergy = player.maxTurboEnergy
        audio.playPickup()
        addFloatingText(player.x, player.y - 32f, "SỬA & ĐỔI MÀU!", Color(0xFF7BE8B3))

        if (activeMission?.type == MissionType.ESCAPE_AND_RESPRAY) {
            setWanted(0)
            completeCurrentMission()
        } else if (wantedStars > 0) {
            setWanted(0)
        }
        saveNow()
        emitSnapshot()
        return true
    }

    fun applyGarageClearHeat(): Boolean {
        val cost = 100
        if (wantedStars == 0) {
            addFloatingText(player.x, player.y - 26f, "Không có truy nã", Color(0xFF91DDF2))
            return false
        }
        if (cash < cost) {
            addFloatingText(player.x, player.y - 30f, "Thiếu tiền!", Color(0xFFFF5E7E))
            return false
        }
        cash -= cost
        setWanted(0)
        audio.playPickup()
        addFloatingText(player.x, player.y - 30f, "ĐÃ HẠ SAO!", Color(0xFF6CE0CE))
        if (activeMission?.type == MissionType.ESCAPE_AND_RESPRAY) {
            completeCurrentMission()
        }
        saveNow()
        emitSnapshot()
        return true
    }

    fun previewCarColor(index: Int) {
        carColorIndex = index.coerceIn(0, WorldMap.carPaintSwatches.lastIndex)
        val swatch = WorldMap.carPaintSwatches[carColorIndex]
        val v = player.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
            ?: vehicles.firstOrNull { it.id == 1 }
        v?.let {
            it.primaryColor = swatch.first
            it.accentColor = swatch.second
            spawnBurst(it.x, it.y, swatch.first, 8)
        }
        saveNow()
        emitSnapshot()
    }

    fun saveNow() {
        onAutoSave(
            GameSaveData(
                hasSave = true,
                cash = cash,
                completedMissions = completedMissions.toSet(),
                activeMissionIndex = activeMissionIndex,
                collectedCassettes = cassettes.filter { it.collected }.map { it.id }.toSet(),
                cameraMode = cameraMode,
                timeOfDay = timeOfDay,
                radioStation = radioStation,
                sfxEnabled = sfxEnabled,
                totalCashEarned = totalCashEarned,
                carColorIndex = carColorIndex,
                playerX = player.x,
                playerY = player.y,
                unlockedWeapons = unlockedWeapons.toSet(),
                equippedWeapon = equippedWeapon,
                weaponAmmo = weaponAmmo.toMap(),
                graphicsQuality = graphicsQuality,
                fpsTarget = fpsTarget,
                showFpsCounter = showFpsCounter,
                drivingControlMode = drivingControlMode,
                ownedVehicles = ownedVehicles.toSet(),
                activeGarageVehicle = activeGarageVehicle,
                upgrades = upgrades,
                driftSmokeIndex = driftSmokeIndex,
                ownedProperties = ownedProperties.toSet(),
                claimedTurfs = claimedTurfs.toSet(),
                bestSurvivalWave = bestSurvivalWave,
                introSeen = introSeen,
            ),
        )
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        worldTime += dt

        val targetTilt = if (cameraMode == CameraMode.ANGLED_3D) 1f else 0f
        cameraTilt += (targetTilt - cameraTilt) * (dt * 7.5f).coerceAtMost(1f)

        if (isPaused) return

        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) {
                bannerTitle = null
                bannerSubtitle = null
                bannerReward = null
            }
        }

        if (cameraShake > 0f) {
            cameraShake = (cameraShake - dt * 18f).coerceAtLeast(0f)
        }

        // Dynamic 1986 weather: always rains during NIGHT_RAIN, plus gentle passing night showers
        val dynamicShower = (timeOfDay == TimeOfDay.NIGHT || timeOfDay == TimeOfDay.TWILIGHT) &&
            sin(worldTime * 0.045f) > 0.72f
        val targetRain = when {
            timeOfDay == TimeOfDay.NIGHT_RAIN -> 1f
            dynamicShower -> 0.55f
            else -> 0f
        }
        val rainRate = if (targetRain > rainIntensity) 0.55f else 0.35f
        rainIntensity = (rainIntensity + (targetRain - rainIntensity) * (dt * rainRate).coerceAtMost(1f)).coerceIn(0f, 1f)
        if (lightningFlash > 0f) {
            lightningFlash = (lightningFlash - dt * 2.8f).coerceAtLeast(0f)
        }
        if (rainIntensity > 0.7f && graphicsQuality != GraphicsQuality.ULTRA_LOW && graphicsQuality != GraphicsQuality.LOW) {
            lightningTimer -= dt
            if (lightningTimer <= 0f) {
                lightningFlash = 0.75f
                lightningTimer = 11f + Random.nextFloat() * 10f
            }
        }

        if (dialogueQueue.isNotEmpty()) {
            updateParticles(dt)
            updateCamera(dt)
            snapshotTimer += dt
            if (snapshotTimer >= 0.1f) {
                snapshotTimer = 0f
                emitSnapshot()
            }
            return
        }

        if (player.dashCooldown > 0f) player.dashCooldown = (player.dashCooldown - dt).coerceAtLeast(0f)
        if (player.dashTimer > 0f) player.dashTimer = (player.dashTimer - dt).coerceAtLeast(0f)
        if (player.rollCooldown > 0f) player.rollCooldown = (player.rollCooldown - dt).coerceAtLeast(0f)
        if (player.rollTimer > 0f) {
            player.rollTimer = (player.rollTimer - dt).coerceAtLeast(0f)
            player.rollAngle += dt * 16f
        }
        if (player.invulnTimer > 0f) player.invulnTimer = (player.invulnTimer - dt).coerceAtLeast(0f)
        if (player.waveCooldown > 0f) player.waveCooldown = (player.waveCooldown - dt).coerceAtLeast(0f)
        if (player.hurtFlash > 0f) player.hurtFlash = (player.hurtFlash - dt).coerceAtLeast(0f)
        if (fireCooldown > 0f) fireCooldown = (fireCooldown - dt).coerceAtLeast(0f)
        if (bumpSfxCooldown > 0f) bumpSfxCooldown = (bumpSfxCooldown - dt).coerceAtLeast(0f)
        if (collisionSparkCooldown > 0f) collisionSparkCooldown = (collisionSparkCooldown - dt).coerceAtLeast(0f)

        currentTargetLock = updateTargetLock(equippedWeapon.range)

        if (input.fireHeld) {
            fireCurrentWeapon()
        }

        val currentVid = player.vehicleId
        if (currentVid != null) {
            val vehicle = vehicles.firstOrNull { it.id == currentVid }
            if (vehicle != null) {
                updatePlayerDriving(vehicle, dt)
            } else {
                player.vehicleId = null
                updatePlayerOnFoot(dt)
            }
        } else {
            updatePlayerOnFoot(dt)
            player.turboEnergy = (player.turboEnergy + dt * 14f).coerceAtMost(player.maxTurboEnergy)
            if (isDriftingNow) bankDriftCombo()
        }

        updateVehiclesAI(dt)
        updateEjectedDrivers(dt)
        updateHostiles(dt)
        updateChopper(dt)
        updateDrones(dt)
        updateProjectiles(dt)
        updatePedestrians(dt)
        updateWantedSystem(dt)
        updatePassiveIncome(dt)
        updateCassettesRingsAndCrates(dt)
        updateMissionLogic(dt)
        updateSkidMarks(dt)
        updateParticles(dt)
        updateFloatingTexts(dt)
        updateCamera(dt)

        autoSaveTimer += dt
        if (autoSaveTimer >= 12f) {
            autoSaveTimer = 0f
            saveNow()
        }

        snapshotTimer += dt
        if (snapshotTimer >= graphicsQuality.hudIntervalSec) {
            snapshotTimer = 0f
            emitSnapshot()
        }
    }

    private fun updatePlayerOnFoot(dt: Float) {
        val ix = input.moveX
        val iy = input.moveY
        val mag = hypot(ix, iy).coerceAtMost(1f)

        if (player.rollTimer > 0f || player.dashTimer > 0f) {
            player.vx *= (1f - dt * 1.9f).coerceAtLeast(0f)
            player.vy *= (1f - dt * 1.9f).coerceAtLeast(0f)
            particleSpawnAccum += dt
            if (particleSpawnAccum >= 0.04f) {
                particleSpawnAccum = 0f
                addParticle(
                    Particle(
                        x = player.x,
                        y = player.y,
                        vx = -player.vx * 0.1f,
                        vy = -player.vy * 0.1f,
                        life = 0.25f,
                        maxLife = 0.25f,
                        size = 7f,
                        color = if (player.rollTimer > 0f) Color(0xFFDFFAF7) else Color(0xFF6CE0CE),
                    ),
                )
            }
        } else {
            val maxSpeed = 205f
            val targetVx = ix * maxSpeed
            val targetVy = iy * maxSpeed
            val accel = if (mag > 0.08f) 15f else 12f
            player.vx += (targetVx - player.vx) * (dt * accel).coerceAtMost(1f)
            player.vy += (targetVy - player.vy) * (dt * accel).coerceAtMost(1f)

            if (mag > 0.08f) {
                val targetAngle = atan2(iy, ix)
                player.angle = lerpAngle(player.angle, targetAngle, (dt * 13f).coerceAtMost(1f))
                player.walkAnim += dt * (7.5f + mag * 5f)
            }
        }

        val resolved = WorldMap.resolveBuildingCollision(player.x + player.vx * dt, player.y + player.vy * dt, 17f)
        var px = resolved.first
        var py = resolved.second
        // Solid oriented-box collision against all vehicles so player cannot walk through cars
        for (i in 0 until vehicles.size) {
            val v = vehicles[i]
            val push = WorldMap.resolveCircleVsVehicleOBB(px, py, 16f, v)
            if (push != null) {
                px = push.first
                py = push.second
                val carSpeed = hypot(v.vx, v.vy)
                if (carSpeed > 140f && player.invulnTimer <= 0f) {
                    applyPlayerDamage((carSpeed * 0.055f).coerceIn(6f, 18f))
                    val away = atan2(py - v.y, px - v.x)
                    player.vx = cos(away) * 230f
                    player.vy = sin(away) * 230f
                    player.invulnTimer = 0.5f
                    if (bumpSfxCooldown <= 0f) {
                        bumpSfxCooldown = 0.25f
                        audio.playBump()
                    }
                }
            }
        }
        player.x = px
        player.y = py
    }

    private fun updatePlayerDriving(v: VehicleEntity, dt: Float) {
        val engineMult = 1f + upgrades.engineLv * 0.10f
        val accelMult = 1f + upgrades.engineLv * 0.12f
        val driftTurnMult = 1f + upgrades.driftLv * 0.12f
        val turboRegenMult = 1f + upgrades.turboLv * 0.25f

        val drifting = input.driftHeld
        val maxSpeed = v.type.maxSpeed * engineMult * (if (drifting) 0.94f else 1f)
        val accel = v.type.accel * accelMult

        val boosting: Boolean
        if (drivingControlMode == DrivingControlMode.BUTTONS) {
            val steer = (if (input.steerRightHeld) 1f else 0f) - (if (input.steerLeftHeld) 1f else 0f)
            val throttle = (if (input.gasHeld) 1f else 0f) - (if (input.brakeHeld) 0.65f else 0f)
            boosting = input.turboHeld && player.turboEnergy > 2f && throttle >= 0f
            val effMaxSpeed = maxSpeed * (if (boosting) 1.42f else 1f)
            val effAccel = accel * (if (boosting) 1.72f else 1f)

            val turnBoost = when {
                drifting && isRaining -> 1.72f
                drifting -> 1.62f
                isRaining -> 1.12f
                else -> 1.06f
            }
            val speedFactor = (0.55f + (abs(v.speed) / (v.type.maxSpeed * engineMult)).coerceIn(0f, 1f) * 0.45f)
            val steerSign = if (v.speed < -25f) -1f else 1f
            v.angle += steer * steerSign * v.type.turnRate * driftTurnMult * turnBoost * speedFactor * dt

            if (throttle > 0.05f || boosting) {
                val targetSpeed = effMaxSpeed * (if (boosting) 1f else throttle)
                v.speed += (targetSpeed - v.speed) * (dt * (effAccel / 245f)).coerceAtMost(1f)
            } else if (throttle < -0.05f) {
                val targetSpeed = -maxSpeed * 0.36f
                v.speed += (targetSpeed - v.speed) * (dt * 3.8f).coerceAtMost(1f)
            } else {
                val drag = if (drifting) 3.8f else 2.4f
                v.speed *= (1f - drag * dt).coerceAtLeast(0f)
                if (abs(v.speed) < 6f) v.speed = 0f
            }
        } else {
            val ix = input.moveX
            val iy = input.moveY
            val mag = hypot(ix, iy).coerceAtMost(1f)
            boosting = input.turboHeld && player.turboEnergy > 2f && mag > 0.05f
            val effMaxSpeed = maxSpeed * (if (boosting) 1.42f else 1f)
            val effAccel = accel * (if (boosting) 1.72f else 1f)

            if (mag > 0.08f) {
                val targetAngle = atan2(iy, ix)
                val turnBoost = when {
                    drifting && isRaining -> 1.72f
                    drifting -> 1.62f
                    isRaining -> 1.12f
                    else -> 1.04f
                }
                val speedFactor = (0.58f + (abs(v.speed) / (v.type.maxSpeed * engineMult)).coerceIn(0f, 1f) * 0.42f)
                v.angle = lerpAngle(
                    v.angle,
                    targetAngle,
                    (v.type.turnRate * driftTurnMult * turnBoost * speedFactor * dt).coerceAtMost(1f),
                )
                val aligned = cos(angleDiff(v.angle, targetAngle))
                val targetSpeed = effMaxSpeed * mag * aligned.coerceAtLeast(0.38f)
                v.speed += (targetSpeed - v.speed) * (dt * (effAccel / 250f)).coerceAtMost(1f)
            } else {
                val drag = if (drifting) 3.8f else 2.5f
                v.speed *= (1f - drag * dt).coerceAtLeast(0f)
                if (abs(v.speed) < 6f) v.speed = 0f
            }
        }

        // Smooth Vice City arcade drift slip vector blending (extra slippery in 1986 Night Rain!)
        val fx = cos(v.angle) * v.speed
        val fy = sin(v.angle) * v.speed
        val wetFactor = if (v.type.isBoat) 1f else 1f - rainIntensity * 0.34f
        val grip = if (drifting) 1.85f * wetFactor else v.type.grip * wetFactor
        v.vx += (fx - v.vx) * (dt * grip).coerceAtMost(1f)
        v.vy += (fy - v.vy) * (dt * grip).coerceAtMost(1f)

        // Compute true lateral slip velocity perpendicular to heading
        val rightX = -sin(v.angle)
        val rightY = cos(v.angle)
        val lateralSlip = abs(v.vx * rightX + v.vy * rightY)
        val actualSpeed = hypot(v.vx, v.vy)
        val activelyDrifting = actualSpeed > 135f && (lateralSlip > (if (isRaining) 36f else 46f) || (drifting && lateralSlip > 22f))

        if (boosting) {
            player.turboEnergy = (player.turboEnergy - dt * 32f).coerceAtLeast(0f)
        } else {
            val regenRate = (if (activelyDrifting) 36f else 13f) * turboRegenMult
            player.turboEnergy = (player.turboEnergy + dt * regenRate).coerceAtMost(player.maxTurboEnergy)
        }

        // Drift combo score & persistent asphalt tire skid marks
        if (activelyDrifting) {
            isDriftingNow = true
            driftEndGraceTimer = if (isRaining) 0.90f else 0.72f
            val driftBonusMult = (1f + upgrades.driftLv * 0.25f) * (if (isRaining) 1.25f else 1f)
            val gained = (lateralSlip * 0.48f + actualSpeed * 0.14f) * dt * driftBonusMult
            driftScore += gained
            driftMultiplier = (1 + (driftScore / 85f).toInt()).coerceIn(1, 5)

            // Leave twin rear tire skid marks (scaled by graphics quality budget)
            val maxSkids = graphicsQuality.maxSkidMarks
            if (maxSkids > 0) {
                driftSkidTimer += dt
                if (driftSkidTimer >= 0.032f) {
                    driftSkidTimer = 0f
                    val rearOffset = -v.type.length * 0.34f
                    val sideOffset = v.type.width * 0.32f
                    val rlx = v.x + cos(v.angle) * rearOffset - rightX * sideOffset
                    val rly = v.y + sin(v.angle) * rearOffset - rightY * sideOffset
                    val rrx = v.x + cos(v.angle) * rearOffset + rightX * sideOffset
                    val rry = v.y + sin(v.angle) * rearOffset + rightY * sideOffset
                    lastRearLeft?.let { prev ->
                        if (hypot(rlx - prev.first, rly - prev.second) < 60f) {
                            skidMarks.add(SkidMark(prev.first, prev.second, rlx, rly, life = 6.5f))
                        }
                    }
                    lastRearRight?.let { prev ->
                        if (hypot(rrx - prev.first, rry - prev.second) < 60f) {
                            skidMarks.add(SkidMark(prev.first, prev.second, rrx, rry, life = 6.5f))
                        }
                    }
                    lastRearLeft = rlx to rly
                    lastRearRight = rrx to rry
                    if (skidMarks.size > maxSkids) {
                        skidMarks.subList(0, skidMarks.size - maxSkids).clear()
                    }
                }
            }
        } else {
            lastRearLeft = null
            lastRearRight = null
            if (isDriftingNow) {
                driftEndGraceTimer -= dt
                if (driftEndGraceTimer <= 0f) {
                    bankDriftCombo()
                }
            }
        }

        val nextX = v.x + v.vx * dt
        val nextY = v.y + v.vy * dt
        val resolved = if (v.type.isBoat) {
            nextX.coerceIn(48f, WorldMap.OCEAN_EDGE_X - 18f) to nextY.coerceIn(420f, WorldMap.WORLD_HEIGHT - 80f)
        } else {
            WorldMap.resolveBuildingCollision(nextX, nextY, v.type.width * 0.56f)
        }
        if (abs(resolved.first - nextX) > 2f || abs(resolved.second - nextY) > 2f) {
            if (abs(v.speed) > 170f) {
                cameraShake = 3.5f
                if (bumpSfxCooldown <= 0f) {
                    bumpSfxCooldown = 0.26f
                    audio.playBump()
                }
                if (collisionSparkCooldown <= 0f) {
                    collisionSparkCooldown = 0.14f
                    spawnBurst(resolved.first, resolved.second, Color(0xFFFFE09E), 5)
                }
                if (driftScore > 25f) {
                    cancelDriftCombo()
                }
            }
            v.speed *= 0.44f
            v.vx *= 0.42f
            v.vy *= 0.42f
        }
        v.x = safeFloat(resolved.first, v.x)
        v.y = safeFloat(resolved.second, v.y)

        // Exhaust / turbo / drift smoke & sparks
        particleSpawnAccum += dt
        if (particleSpawnAccum >= 0.05f && actualSpeed > 105f) {
            particleSpawnAccum = 0f
            val tailX = v.x - cos(v.angle) * (v.type.length * 0.5f)
            val tailY = v.y - sin(v.angle) * (v.type.length * 0.5f)
            if (boosting) {
                addParticle(
                    Particle(
                        x = tailX + Random.nextFloat() * 8f - 4f,
                        y = tailY + Random.nextFloat() * 8f - 4f,
                        vx = -cos(v.angle) * 95f,
                        vy = -sin(v.angle) * 95f,
                        life = 0.28f,
                        maxLife = 0.28f,
                        size = 9f,
                        color = if (Random.nextBoolean()) Color(0xFFFF7F96) else Color(0xFFFFE09E),
                    ),
                )
            } else if (activelyDrifting) {
                val smokeColor = DriftSmokeColor.entries.getOrElse(driftSmokeIndex) { DriftSmokeColor.CLASSIC }.color
                addParticle(
                    Particle(
                        x = tailX,
                        y = tailY,
                        vx = Random.nextFloat() * 44f - 22f,
                        vy = Random.nextFloat() * 44f - 22f,
                        life = 0.42f,
                        maxLife = 0.42f,
                        size = 9f,
                        color = smokeColor,
                    ),
                )
                if (driftMultiplier >= 2 && graphicsQuality != GraphicsQuality.ULTRA_LOW) {
                    addParticle(
                        Particle(
                            x = tailX + Random.nextFloat() * 14f - 7f,
                            y = tailY + Random.nextFloat() * 14f - 7f,
                            vx = -cos(v.angle) * 60f + (Random.nextFloat() - 0.5f) * 50f,
                            vy = -sin(v.angle) * 60f + (Random.nextFloat() - 0.5f) * 50f,
                            life = 0.24f,
                            maxLife = 0.24f,
                            size = 5f,
                            color = if (driftMultiplier >= 4) Color(0xFFFF7F96) else Color(0xFFFFE09E),
                        ),
                    )
                }
            } else if (isRaining && !v.type.isBoat && graphicsQuality != GraphicsQuality.ULTRA_LOW) {
                // Cool misty tire water spray when speeding on wet asphalt
                addParticle(
                    Particle(
                        x = tailX + (Random.nextFloat() - 0.5f) * 18f,
                        y = tailY + (Random.nextFloat() - 0.5f) * 18f,
                        vx = -cos(v.angle) * 55f + (Random.nextFloat() - 0.5f) * 34f,
                        vy = -sin(v.angle) * 55f + (Random.nextFloat() - 0.5f) * 34f,
                        life = 0.26f,
                        maxLife = 0.26f,
                        size = 6.5f,
                        color = Color(0xFF9BF6FF),
                    ),
                )
            }
        }

        player.x = v.x
        player.y = v.y
        player.angle = v.angle
        player.vx = v.vx
        player.vy = v.vy
    }

    private fun bankDriftCombo() {
        val rawPts = driftScore.toInt()
        if (rawPts >= 18) {
            val bonus = (rawPts * driftMultiplier * 0.45f).toInt().coerceIn(15, 550)
            cash += bonus
            totalCashEarned += bonus
            audio.playDriftBank()
            addFloatingText(player.x, player.y - 36f, "DRIFT x$driftMultiplier +$$bonus!", Color(0xFF6CE0CE))
            activeContract?.let { c ->
                if (c.type == SideContractType.DRIFT_CONTRACT) {
                    val total = c.progressPoints + rawPts
                    if (total >= c.targetPoints) {
                        cash += c.type.rewardCash
                        totalCashEarned += c.type.rewardCash
                        activeContract = null
                        audio.playMissionSuccess()
                        showBanner("HOÀN THÀNH DRIFT!", "Kỹ năng đỉnh cao!", c.type.rewardCash, isFailure = false, duration = 3.2f)
                        saveNow()
                    } else {
                        activeContract = c.copy(progressPoints = total)
                    }
                }
            }
        }
        driftScore = 0f
        driftMultiplier = 1
        isDriftingNow = false
        driftEndGraceTimer = 0f
    }

    private fun cancelDriftCombo() {
        if (driftScore > 30f) {
            addFloatingText(player.x, player.y - 32f, "VA CHẠM!", Color(0xFFFF5E7E))
        }
        driftScore = 0f
        driftMultiplier = 1
        isDriftingNow = false
        driftEndGraceTimer = 0f
    }

    private fun updateDrones(dt: Float) {
        for (drone in drones) {
            if (drone.hitFlash > 0f) drone.hitFlash = (drone.hitFlash - dt).coerceAtLeast(0f)
            if (drone.respawnTimer > 0f) {
                drone.respawnTimer -= dt
                if (drone.respawnTimer <= 0f) {
                    drone.health = drone.maxHealth
                    drone.x = drone.homeX
                    drone.y = drone.homeY
                }
                continue
            }
            drone.orbitPhase += dt * 1.35f
            drone.x = drone.homeX + cos(drone.orbitPhase) * 68f
            drone.y = drone.homeY + sin(drone.orbitPhase * 1.4f) * 44f

            val dist = hypot(player.x - drone.x, player.y - drone.y)
            if (dist < 300f && dialogueQueue.isEmpty()) {
                drone.fireTimer -= dt
                if (drone.fireTimer <= 0f) {
                    drone.fireTimer = 2.6f
                    val a = atan2(player.y - drone.y, player.x - drone.x)
                    addProjectile(
                        ProjectileEntity(
                            x = drone.x,
                            y = drone.y,
                            vx = cos(a) * 320f,
                            vy = sin(a) * 320f,
                            life = 1.2f,
                            damage = 7f,
                            color = Color(0xFFFF5E7E),
                            fromPlayer = false,
                            radius = 6f,
                        ),
                    )
                }
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val it = projectiles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.life <= 0f) {
                if (p.isSonic && p.fromPlayer) triggerSonicRingAt(p.x, p.y, 145f, p.damage * 0.7f)
                it.remove()
                continue
            }

            // Building hit
            val res = WorldMap.resolveBuildingCollision(p.x, p.y, 4f)
            if (abs(res.first - p.x) > 1f || abs(res.second - p.y) > 1f) {
                spawnBurst(p.x, p.y, p.color, 4)
                if (p.isSonic && p.fromPlayer) triggerSonicRingAt(p.x, p.y, 145f, p.damage * 0.7f)
                it.remove()
                continue
            }

            if (p.fromPlayer) {
                var hit = false
                var rivalToDamage: VehicleEntity? = null
                var rivalDmg = 0f
                var sonicPos: Pair<Float, Float>? = null
                // Check hostile turf/survival enemies
                for (i in hostiles.indices.reversed()) {
                    val h = hostiles[i]
                    if (hypot(h.x - p.x, h.y - p.y) < 22f + p.radius) {
                        damageHostile(h, p.damage)
                        if (p.isSonic) sonicPos = p.x to p.y
                        hit = true
                        break
                    }
                }
                // Check retaliating ejected drivers
                if (!hit) {
                    for (i in ejectedDrivers.indices.reversed()) {
                        val ed = ejectedDrivers[i]
                        if (hypot(ed.x - p.x, ed.y - p.y) < 20f + p.radius) {
                            ed.health -= p.damage
                            ed.hitFlash = 0.2f
                            audio.playHitTarget()
                            spawnBurst(ed.x, ed.y, p.color, 4)
                            if (ed.health <= 0f) {
                                ejectedDrivers.removeAt(i)
                                cash += 35
                                totalCashEarned += 35
                                addFloatingText(ed.x, ed.y - 24f, "+$35", Color(0xFFFFE09E))
                            }
                            hit = true
                            break
                        }
                    }
                }
                // Check drone hits
                if (!hit) {
                    for (i in 0 until drones.size) {
                        val drone = drones[i]
                        if (drone.respawnTimer > 0f) continue
                        if (hypot(drone.x - p.x, drone.y - p.y) < 26f + p.radius) {
                            damageDrone(drone, p.damage)
                            if (p.isSonic) sonicPos = p.x to p.y
                            hit = true
                            break
                        }
                    }
                }
                // Check rival & patrol vehicle hits
                if (!hit) {
                    for (i in 0 until vehicles.size) {
                        val v = vehicles[i]
                        if (v.isPlayerControlled) continue
                        if (!v.isRivalTarget && !v.isPatrol) continue
                        if (hypot(v.x - p.x, v.y - p.y) < v.type.width * 0.78f + p.radius) {
                            v.hitFlash = 0.16f
                            spawnBurst(p.x, p.y, p.color, 5)
                            audio.playHitTarget()
                            if (v.isRivalTarget) {
                                rivalToDamage = v
                                rivalDmg = p.damage
                            } else if (v.isPatrol) {
                                v.speed *= 0.75f
                                v.vx *= 0.7f
                                v.vy *= 0.7f
                                addFloatingText(v.x, v.y - 26f, "-${p.damage.toInt()}", p.color)
                            }
                            if (p.isSonic) sonicPos = p.x to p.y
                            hit = true
                            break
                        }
                    }
                }
                if (hit) it.remove()
                // Execute mutations safely outside vehicles iteration
                rivalToDamage?.let { damageRivalVehicle(it, rivalDmg) }
                sonicPos?.let { (sx, sy) -> triggerSonicRingAt(sx, sy, 150f, p.damage * 0.6f) }
            } else {
                // Enemy drone pulse hitting player
                if (hypot(player.x - p.x, player.y - p.y) < 24f) {
                    applyPlayerDamage(p.damage)
                    spawnBurst(p.x, p.y, p.color, 4)
                    it.remove()
                }
            }
        }
    }

    private fun damageDrone(drone: SecurityDrone, amount: Float) {
        drone.health -= amount
        drone.hitFlash = 0.18f
        audio.playHitTarget()
        spawnBurst(drone.x, drone.y, Color(0xFFFFE09E), 5)
        if (drone.health <= 0f) {
            drone.respawnTimer = 24f
            defeatedDrones++
            cash += drone.rewardCash
            totalCashEarned += drone.rewardCash
            audio.playPickup()
            spawnBurst(drone.x, drone.y, Color(0xFF6CE0CE), 14)
            addFloatingText(drone.x, drone.y - 24f, "+$${drone.rewardCash}!", Color(0xFF6CE0CE))
            saveNow()
        }
    }

    private fun updateVehiclesAI(dt: Float) {
        val playerVehicle = player.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
        var pendingWantedStars: Int? = null
        var pendingWantedTextPos: Pair<Float, Float>? = null
        var pendingRivalHit: VehicleEntity? = null
        var pendingRivalDamage = 0f
        var pendingPlayerDamage = 0f
        var pendingBusted = false

        // Index-based loop with deferred structural mutations eliminates ConcurrentModificationException
        for (i in 0 until vehicles.size) {
            val v = vehicles[i]
            if (v.hitFlash > 0f) v.hitFlash = (v.hitFlash - dt).coerceAtLeast(0f)
            if (v.isPlayerControlled) continue

            if (v.isRivalTarget) {
                updateRivalVanAI(v, dt)
            } else if (v.isPatrol) {
                v.sirenPhase += dt * 7f
                val patrolResult = updatePatrolAI(v, dt)
                if (patrolResult.first > 0f) pendingPlayerDamage += patrolResult.first
                if (patrolResult.second) pendingBusted = true
            } else if (v.isTraffic) {
                updateTrafficAI(v, dt)
            } else {
                v.vx *= (1f - dt * 6f).coerceAtLeast(0f)
                v.vy *= (1f - dt * 6f).coerceAtLeast(0f)
                val pos = WorldMap.resolveBuildingCollision(v.x + v.vx * dt, v.y + v.vy * dt, v.type.width * 0.55f)
                v.x = safeFloat(pos.first, v.x)
                v.y = safeFloat(pos.second, v.y)
            }

            val dx = v.x - player.x
            val dy = v.y - player.y
            val dist = hypot(dx, dy)
            val hitDist = if (playerVehicle != null) {
                (v.type.width + playerVehicle.type.width) * 0.72f
            } else {
                v.type.width * 0.78f
            }
            if (dist.isFinite() && dist < hitDist && dist > 0.1f) {
                val nx = dx / dist
                val ny = dy / dist
                val push = ((hitDist - dist) * 0.55f).coerceIn(0f, 36f)
                v.x = safeFloat(v.x + nx * push, v.x)
                v.y = safeFloat(v.y + ny * push, v.y)
                if (playerVehicle != null) {
                    playerVehicle.x = safeFloat(playerVehicle.x - nx * push, playerVehicle.x)
                    playerVehicle.y = safeFloat(playerVehicle.y - ny * push, playerVehicle.y)
                    val resolvedPlayer = WorldMap.resolveBuildingCollision(
                        playerVehicle.x,
                        playerVehicle.y,
                        playerVehicle.type.width * 0.55f,
                    )
                    playerVehicle.x = safeFloat(resolvedPlayer.first, playerVehicle.x)
                    playerVehicle.y = safeFloat(resolvedPlayer.second, playerVehicle.y)
                    player.x = playerVehicle.x
                    player.y = playerVehicle.y
                    val impactSpeed = abs(playerVehicle.speed)
                    if (impactSpeed > 150f) {
                        cameraShake = 3.8f
                        v.hitFlash = 0.25f
                        if (bumpSfxCooldown <= 0f) {
                            bumpSfxCooldown = 0.26f
                            audio.playBump()
                        }
                        if (collisionSparkCooldown <= 0f) {
                            collisionSparkCooldown = 0.14f
                            spawnBurst((v.x + player.x) * 0.5f, (v.y + player.y) * 0.5f, Color(0xFFFFE09E), 5)
                        }
                        if (v.isRivalTarget) {
                            pendingRivalHit = v
                            pendingRivalDamage += (impactSpeed * 0.12f).coerceIn(22f, 52f)
                        } else if (v.isTraffic && impactSpeed > 320f && pendingWantedStars == null) {
                            if (wantedStars < 1) {
                                pendingWantedStars = 1
                                pendingWantedTextPos = v.x to (v.y - 24f)
                            } else if (wantedStars < 5 && wantedEscalationTimer <= 0f) {
                                pendingWantedStars = wantedStars + 1
                                wantedEscalationTimer = 9f
                                pendingWantedTextPos = v.x to (v.y - 24f)
                            }
                        }
                    }
                    playerVehicle.speed *= 0.74f
                } else {
                    player.x = safeFloat(player.x - nx * push * 1.1f, player.x)
                    player.y = safeFloat(player.y - ny * push * 1.1f, player.y)
                    if (v.isPatrol && wantedStars > 0) {
                        pendingPlayerDamage += 8f * dt * 8f
                    }
                }
            }
        }

        // Apply all structural & state mutations safely after iterating vehicles
        if (pendingWantedStars != null) {
            setWanted(pendingWantedStars)
            pendingWantedTextPos?.let { (tx, ty) ->
                addFloatingText(tx, ty, "TRUY NÃ $pendingWantedStars★!", Color(0xFFFF7F96))
            }
        }
        if (pendingRivalHit != null && pendingRivalDamage > 0f) {
            damageRivalVehicle(pendingRivalHit, pendingRivalDamage)
        }
        if (pendingPlayerDamage > 0f) {
            applyPlayerDamage(pendingPlayerDamage)
        }
        if (pendingBusted) {
            triggerBusted()
        }

        // Roadblock barricade collisions (safe outside vehicles loop)
        if (wantedEscalationTimer > 0f) wantedEscalationTimer = (wantedEscalationTimer - dt).coerceAtLeast(0f)
        for (rb in roadblocks) {
            rb.flashPhase += dt * 7f
            val halfW = if (rb.horizontal) rb.halfLength else 18f
            val halfH = if (rb.horizontal) 18f else rb.halfLength
            val dx = player.x - rb.x
            val dy = player.y - rb.y
            val pad = if (playerVehicle != null) playerVehicle.type.width * 0.55f else 18f
            if (abs(dx) < halfW + pad && abs(dy) < halfH + pad) {
                if (rb.horizontal) {
                    val pushY = if (dy >= 0f) halfH + pad else -(halfH + pad)
                    player.y = safeFloat(rb.y + pushY, player.y)
                } else {
                    val pushX = if (dx >= 0f) halfW + pad else -(halfW + pad)
                    player.x = safeFloat(rb.x + pushX, player.x)
                }
                if (playerVehicle != null) {
                    playerVehicle.x = player.x
                    playerVehicle.y = player.y
                    if (abs(playerVehicle.speed) > 150f) {
                        cameraShake = 4.2f
                        if (bumpSfxCooldown <= 0f) {
                            bumpSfxCooldown = 0.28f
                            audio.playBump()
                        }
                        if (collisionSparkCooldown <= 0f) {
                            collisionSparkCooldown = 0.14f
                            spawnBurst(player.x, player.y, Color(0xFFFF7F96), 5)
                        }
                        applyPlayerDamage(6f)
                    }
                    playerVehicle.speed *= 0.35f
                    playerVehicle.vx *= 0.35f
                    playerVehicle.vy *= 0.35f
                }
            }
        }
    }

    private fun updateTrafficAI(v: VehicleEntity, dt: Float) {
        val trafficIdx = vehicles.indexOf(v).coerceAtLeast(0)
        // Skip extra AI traffic on low-end tiers to save CPU/RAM
        var activeTrafficIndex = 0
        for (k in 0 until trafficIdx) {
            if (vehicles[k].isTraffic) activeTrafficIndex++
        }
        if (activeTrafficIndex >= graphicsQuality.maxTrafficCount) {
            v.speed = 0f
            return
        }

        val cruise = 155f
        val dPlayer = hypot(v.x - player.x, v.y - player.y)
        var slowDown = if (dPlayer < 130f) 0.30f else 1f

        // Car-to-car traffic avoidance: brake/slow smoothly for vehicles ahead in the same corridor
        for (j in 0 until vehicles.size) {
            val other = vehicles[j]
            if (other.id == v.id) continue
            val dx = other.x - v.x
            val dy = other.y - v.y
            val dist = hypot(dx, dy)
            if (dist < 135f && dist > 1f) {
                val ahead = if (v.trafficAxisHorizontal) {
                    dx * v.trafficDir > 12f && abs(dy) < 52f
                } else {
                    dy * v.trafficDir > 12f && abs(dx) < 52f
                }
                if (ahead) {
                    slowDown = minOf(slowDown, if (dist < 82f) 0.05f else 0.42f)
                }
                // Gentle separation prevents overlapping stacks at intersections
                if (dist < 62f) {
                    val push = (62f - dist) * dt * 1.4f
                    if (v.trafficAxisHorizontal) {
                        v.y -= (if (dy >= 0f) push else -push) * 0.25f
                    } else {
                        v.x -= (if (dx >= 0f) push else -push) * 0.25f
                    }
                }
            }
        }

        val targetSpeed = cruise * slowDown
        v.speed += (targetSpeed - v.speed) * (dt * 3.5f).coerceAtMost(1f)
        if (v.trafficAxisHorizontal) {
            v.angle = if (v.trafficDir >= 0f) 0f else PI.toFloat()
            v.x += v.trafficDir * v.speed * dt
            if (v.x > 2400f) v.trafficDir = -1f
            if (v.x < 710f) v.trafficDir = 1f
        } else {
            v.angle = if (v.trafficDir >= 0f) (PI / 2.0).toFloat() else (-PI / 2.0).toFloat()
            v.y += v.trafficDir * v.speed * dt
            if (v.y > 2800f) v.trafficDir = -1f
            if (v.y < 430f) v.trafficDir = 1f
        }
        v.x += v.vx * dt
        v.y += v.vy * dt
        v.vx *= (1f - dt * 5f).coerceAtLeast(0f)
        v.vy *= (1f - dt * 5f).coerceAtLeast(0f)
    }

    private fun updateRivalVanAI(v: VehicleEntity, dt: Float) {
        val speed = 260f
        val idx = ((worldTime / 5.5f).toInt()) % rivalWaypoints.size
        val target = rivalWaypoints[idx]
        val desiredAngle = atan2(target.second - v.y, target.first - v.x)
        v.angle = lerpAngle(v.angle, desiredAngle, (dt * 3.8f).coerceAtMost(1f))
        v.vx += (cos(v.angle) * speed - v.vx) * (dt * 4f).coerceAtMost(1f)
        v.vy += (sin(v.angle) * speed - v.vy) * (dt * 4f).coerceAtMost(1f)
        val pos = WorldMap.resolveBuildingCollision(v.x + v.vx * dt, v.y + v.vy * dt, v.type.width * 0.56f)
        v.x = safeFloat(pos.first, v.x)
        v.y = safeFloat(pos.second, v.y)
    }

    private fun updatePatrolAI(v: VehicleEntity, dt: Float): Pair<Float, Boolean> {
        val dx = player.x - v.x
        val dy = player.y - v.y
        val dist = hypot(dx, dy)
        if (wantedStars == 0) {
            v.speed *= (1f - dt * 3f).coerceAtLeast(0f)
            return 0f to false
        }
        val chaseSpeed = (225f + wantedStars * 40f).coerceAtMost(350f)
        val desiredAngle = atan2(dy, dx)
        v.angle = lerpAngle(v.angle, desiredAngle, (dt * 3.6f).coerceAtMost(1f))
        v.vx += (cos(v.angle) * chaseSpeed - v.vx) * (dt * 3.5f).coerceAtMost(1f)
        v.vy += (sin(v.angle) * chaseSpeed - v.vy) * (dt * 3.5f).coerceAtMost(1f)
        val pos = WorldMap.resolveBuildingCollision(v.x + v.vx * dt, v.y + v.vy * dt, v.type.width * 0.55f)
        v.x = safeFloat(pos.first, v.x)
        v.y = safeFloat(pos.second, v.y)

        if (dist < 105f) {
            bustProgress = (bustProgress + dt * 0.42f).coerceAtMost(1f)
            return (dt * (7f + wantedStars * 3f)) to (bustProgress >= 1f)
        } else {
            bustProgress = (bustProgress - dt * 0.35f).coerceAtLeast(0f)
            return 0f to false
        }
    }

    private fun applyPlayerDamage(rawAmount: Float) {
        if (rawAmount <= 0f || player.invulnTimer > 0f) return
        val dmgMult = (1f - upgrades.armorLv * 0.15f).coerceAtLeast(0.55f)
        val amount = rawAmount * dmgMult
        player.hurtFlash = 0.25f
        if (player.armor > 0f) {
            val absorbed = amount.coerceAtMost(player.armor)
            player.armor -= absorbed
            player.health = (player.health - (amount - absorbed)).coerceAtLeast(0f)
        } else {
            player.health = (player.health - amount).coerceAtLeast(0f)
        }
        if (player.health <= 0f) {
            triggerBusted()
        }
    }

    private fun triggerBusted() {
        audio.playMissionFail()
        setWanted(0)
        cancelDriftCombo()
        val fine = (cash * 0.1f).toInt().coerceAtMost(120)
        cash = (cash - fine).coerceAtLeast(0)
        player.vehicleId?.let { vid ->
            vehicles.firstOrNull { it.id == vid }?.isPlayerControlled = false
        }
        player.vehicleId = null
        player.x = 760f
        player.y = 1620f
        player.health = 100f
        player.armor = (50f + upgrades.armorLv * 15f).coerceAtMost(player.maxArmor)
        player.turboEnergy = player.maxTurboEnergy
        showBanner("BỊ GIỮ LẠI!", "Đưa về Khách Sạn Vịnh 86 (-$$fine)", null, isFailure = true, duration = 3.5f)
        saveNow()
        emitSnapshot()
    }

    private fun damageRivalVehicle(v: VehicleEntity, amount: Float) {
        v.health = (v.health - amount).coerceAtLeast(0f)
        addFloatingText(v.x, v.y - 34f, "-${amount.toInt()}", Color(0xFFFF7F96))
        spawnBurst(v.x, v.y, Color(0xFFFFC890), 7)
        if (v.health <= 0f && activeMission?.type == MissionType.INTERCEPT_RIVAL) {
            spawnBurst(v.x, v.y, Color(0xFFFF7F96), 22)
            vehicles.removeAll { it.id == v.id }
            rivalVehicleId = null
            completeCurrentMission()
        }
    }

    private fun updatePedestrians(dt: Float) {
        val pedLimit = graphicsQuality.maxPedCount.coerceAtMost(pedestrians.size)
        for (i in 0 until pedLimit) {
            val ped = pedestrians[i]
            ped.turnTimer -= dt
            ped.walkTimer += dt * (if (ped.panicTimer > 0f) 11f else 5.5f)
            if (ped.panicTimer > 0f) {
                ped.panicTimer -= dt
            } else if (ped.turnTimer <= 0f) {
                ped.turnTimer = 2.0f + Random.nextFloat() * 2.5f
                val dxHome = ped.homeX - ped.x
                val dyHome = ped.homeY - ped.y
                if (hypot(dxHome, dyHome) > 160f) {
                    ped.angle = atan2(dyHome, dxHome)
                } else {
                    ped.angle += (Random.nextFloat() - 0.5f) * 2.2f
                }
            }
            val moveSpeed = ped.speed * (if (ped.panicTimer > 0f) 2.2f else 1f)
            val next = WorldMap.resolveBuildingCollision(
                ped.x + cos(ped.angle) * moveSpeed * dt,
                ped.y + sin(ped.angle) * moveSpeed * dt,
                14f,
            )
            var px = next.first
            var py = next.second
            for (vIdx in 0 until vehicles.size) {
                val v = vehicles[vIdx]
                val push = WorldMap.resolveCircleVsVehicleOBB(px, py, 13f, v)
                if (push != null) {
                    px = push.first
                    py = push.second
                    ped.panicTimer = 1.8f
                    ped.angle = atan2(py - v.y, px - v.x)
                }
            }
            ped.x = px
            ped.y = py
        }
    }

    private fun updateEjectedDrivers(dt: Float) {
        for (i in ejectedDrivers.indices.reversed()) {
            val ed = ejectedDrivers[i]
            ed.life -= dt
            if (ed.hitFlash > 0f) ed.hitFlash = (ed.hitFlash - dt).coerceAtLeast(0f)
            if (ed.life <= 0f) {
                ejectedDrivers.removeAt(i)
                continue
            }
            if (ed.tumbleTimer > 0f) {
                ed.tumbleTimer -= dt
                ed.spinAngle += dt * 15f
                ed.vx *= (1f - dt * 3.8f).coerceAtLeast(0f)
                ed.vy *= (1f - dt * 3.8f).coerceAtLeast(0f)
                val pos = WorldMap.resolveBuildingCollision(ed.x + ed.vx * dt, ed.y + ed.vy * dt, 14f)
                ed.x = pos.first
                ed.y = pos.second
                if (Random.nextFloat() < 0.25f) {
                    addParticle(Particle(ed.x, ed.y, vx = 0f, vy = 0f, life = 0.28f, maxLife = 0.28f, size = 6f, color = Color(0xFFDFFAF7)))
                }
            } else if (ed.standUpTimer > 0f) {
                ed.standUpTimer -= dt
            } else {
                val dx = player.x - ed.x
                val dy = player.y - ed.y
                val dist = hypot(dx, dy).coerceAtLeast(1f)
                if (ed.retaliating) {
                    if (dist > 140f) {
                        val pos = WorldMap.resolveBuildingCollision(ed.x + (dx / dist) * 72f * dt, ed.y + (dy / dist) * 72f * dt, 14f)
                        ed.x = pos.first
                        ed.y = pos.second
                    }
                    ed.fireCooldown -= dt
                    if (ed.fireCooldown <= 0f && dist < 340f) {
                        ed.fireCooldown = 2.0f
                        val a = atan2(dy, dx)
                        addProjectile(
                            ProjectileEntity(
                                x = ed.x,
                                y = ed.y,
                                vx = cos(a) * 340f,
                                vy = sin(a) * 340f,
                                life = 1.1f,
                                damage = 6f,
                                color = Color(0xFFFF7F96),
                                fromPlayer = false,
                                radius = 5f,
                            ),
                        )
                    }
                } else {
                    val pos = WorldMap.resolveBuildingCollision(ed.x - (dx / dist) * 110f * dt, ed.y - (dy / dist) * 110f * dt, 14f)
                    ed.x = pos.first
                    ed.y = pos.second
                }
            }
        }
    }

    private fun damageHostile(h: HostileEnemy, amount: Float) {
        h.health -= amount
        h.hitFlash = 0.16f
        audio.playHitTarget()
        spawnBurst(h.x, h.y, Color(0xFFFFE09E), 4)
        if (h.health <= 0f) {
            hostiles.remove(h)
            val reward = if (h.isBoss) 140 else 65
            cash += reward
            totalCashEarned += reward
            addFloatingText(h.x, h.y - 24f, "+$$reward", Color(0xFF7BE8B3))
            spawnBurst(h.x, h.y, Color(0xFFFF7F96), 10)
            h.turfId?.let { tid ->
                val left = hostiles.count { it.turfId == tid }
                activeTurfWar?.let { tw ->
                    if (left <= 0) {
                        claimedTurfs.add(tid)
                        activeTurfWar = null
                        cash += 450
                        totalCashEarned += 450
                        audio.playMissionSuccess()
                        showBanner("ĐÃ CHIẾM ${tw.turfName.uppercase()}!", "Cống nạp +$85 mỗi 45s", 450, isFailure = false, duration = 3.6f)
                        saveNow()
                    } else {
                        activeTurfWar = tw.copy(remainingEnemies = left)
                    }
                }
            }
            if (h.isSurvival) {
                val left = hostiles.count { it.isSurvival }
                activeSurvival?.let { surv ->
                    if (left <= 0) {
                        val bonus = 150 + surv.wave * 60
                        cash += bonus
                        totalCashEarned += bonus
                        audio.playMissionSuccess()
                        spawnSurvivalWave(surv.wave + 1)
                    } else {
                        activeSurvival = surv.copy(remainingEnemies = left)
                    }
                }
            }
        }
    }

    private fun updateHostiles(dt: Float) {
        for (i in 0 until hostiles.size) {
            val h = hostiles[i]
            if (h.hitFlash > 0f) h.hitFlash = (h.hitFlash - dt).coerceAtLeast(0f)
            val dx = player.x - h.x
            val dy = player.y - h.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            if (dist > 130f) {
                val spd = if (h.isBoss) 82f else 95f
                val pos = WorldMap.resolveBuildingCollision(h.x + (dx / dist) * spd * dt, h.y + (dy / dist) * spd * dt, 15f)
                h.x = pos.first
                h.y = pos.second
                h.walkAnim += dt * 7f
            }
            h.fireTimer -= dt
            if (h.fireTimer <= 0f && dist < 380f) {
                h.fireTimer = if (h.isBoss) 1.35f else 2.1f
                val a = atan2(dy, dx)
                addProjectile(
                    ProjectileEntity(
                        x = h.x,
                        y = h.y,
                        vx = cos(a) * 350f,
                        vy = sin(a) * 350f,
                        life = 1.25f,
                        damage = if (h.isBoss) 10f else 6f,
                        color = Color(0xFFFF5E7E),
                        fromPlayer = false,
                        radius = 5.5f,
                    ),
                )
            }
        }
    }

    private fun updateChopper(dt: Float) {
        if (!chopper.active) return
        chopper.orbitAngle += dt * 0.72f
        chopper.rotorPhase += dt * 28f
        val targetX = player.x + cos(chopper.orbitAngle) * 240f
        val targetY = player.y + sin(chopper.orbitAngle) * 190f
        chopper.x += (targetX - chopper.x) * (dt * 2.2f).coerceAtMost(1f)
        chopper.y += (targetY - chopper.y) * (dt * 2.2f).coerceAtMost(1f)
        chopper.spotlightX += (player.x - chopper.spotlightX) * (dt * 4.2f).coerceAtMost(1f)
        chopper.spotlightY += (player.y - chopper.spotlightY) * (dt * 4.2f).coerceAtMost(1f)
    }

    private fun updatePassiveIncome(dt: Float) {
        if (ownedProperties.isNotEmpty()) {
            passiveIncomeTimer -= dt
            if (passiveIncomeTimer <= 0f) {
                passiveIncomeTimer = 60f
                val payout = WorldMap.properties.filter { it.id in ownedProperties }.sumOf { it.incomePerCycle }
                if (payout > 0) {
                    cash += payout
                    totalCashEarned += payout
                    audio.playPickup()
                    addFloatingText(player.x, player.y - 42f, "THU NHẬP +$$payout!", Color(0xFF7BE8B3))
                    saveNow()
                }
            }
        }
        if (claimedTurfs.isNotEmpty()) {
            turfTributeTimer -= dt
            if (turfTributeTimer <= 0f) {
                turfTributeTimer = 45f
                val tribute = claimedTurfs.size * 85
                cash += tribute
                totalCashEarned += tribute
                addFloatingText(player.x, player.y - 54f, "CỐNG NẠP +$$tribute!", Color(0xFFFFE09E))
                saveNow()
            }
        }
    }

    private fun updateWantedSystem(dt: Float) {
        if (wantedStars <= 0) return
        val nearestPatrolDist = vehicles
            .filter { it.isPatrol && !it.isPlayerControlled }
            .minOfOrNull { hypot(it.x - player.x, it.y - player.y) } ?: 9999f

        if (nearestPatrolDist > 420f) {
            wantedCooldown -= dt
            if (wantedCooldown <= 0f) {
                setWanted(wantedStars - 1)
                if (wantedStars > 0) {
                    wantedCooldown = 14f
                } else {
                    addFloatingText(player.x, player.y - 34f, "ĐÃ THOÁT TRUY NÃ!", Color(0xFF7BE8B3))
                }
            }
        } else {
            wantedCooldown = (wantedCooldown + dt * 0.6f).coerceAtMost(20f)
        }
    }

    private fun updateCassettesRingsAndCrates(dt: Float) {
        for (c in cassettes) {
            if (c.collected) continue
            if (hypot(c.x - player.x, c.y - player.y) < 46f) {
                c.collected = true
                cash += c.reward
                totalCashEarned += c.reward
                audio.playPickup()
                spawnBurst(c.x, c.y, Color(0xFFFFE09E), 14)
                addFloatingText(c.x, c.y - 26f, "+$${c.reward} • ${c.name}", Color(0xFFFFE09E))
                saveNow()
            }
        }
        for (ring in sideRings) {
            if (ring.cooldown > 0f) {
                ring.cooldown = (ring.cooldown - dt).coerceAtLeast(0f)
                continue
            }
            if (hypot(ring.x - player.x, ring.y - player.y) < 58f) {
                ring.cooldown = 35f
                cash += ring.reward
                totalCashEarned += ring.reward
                player.turboEnergy = player.maxTurboEnergy
                audio.playPickup()
                spawnBurst(ring.x, ring.y, Color(0xFF6CE0CE), 12)
                addFloatingText(ring.x, ring.y - 24f, "BOOST +$${ring.reward}!", Color(0xFF6CE0CE))
                saveNow()
            }
        }
        for (crate in ammoCrates) {
            if (crate.cooldown > 0f) {
                crate.cooldown = (crate.cooldown - dt).coerceAtLeast(0f)
                continue
            }
            if (hypot(crate.x - player.x, crate.y - player.y) < 48f) {
                crate.cooldown = 28f
                unlockedWeapons.forEach { w ->
                    if (w != WeaponType.PIXEL_PISTOL) {
                        weaponAmmo[w] = ((weaponAmmo[w] ?: 0) + w.ammoPackSize / 2).coerceAtMost(w.maxAmmo)
                    }
                }
                player.armor = (player.armor + 20f).coerceAtMost(player.maxArmor)
                audio.playPickup()
                spawnBurst(crate.x, crate.y, Color(0xFFC09BFF), 10)
                addFloatingText(crate.x, crate.y - 26f, "+ĐẠN & GIÁP!", Color(0xFFC09BFF))
                saveNow()
            }
        }
    }

    private fun updateMissionLogic(dt: Float) {
        activeContract?.let { contract ->
            val nextTime = contract.timeLeftSec - dt
            if (nextTime <= 0f) {
                activeContract = null
                audio.playMissionFail()
                showBanner(
                    "HẾT GIỜ HỢP ĐỒNG",
                    contract.type.titleVi,
                    null,
                    isFailure = true,
                    duration = 2.8f,
                )
            } else if (
                (contract.type == SideContractType.DELIVERY_CONTRACT || contract.type == SideContractType.PARAMEDIC_CONTRACT) &&
                contract.destX != null &&
                contract.destY != null &&
                hypot(contract.destX - player.x, contract.destY - player.y) < 76f
            ) {
                cash += contract.type.rewardCash
                totalCashEarned += contract.type.rewardCash
                activeContract = null
                audio.playMissionSuccess()
                spawnBurst(contract.destX, contract.destY, Color(0xFF6CE0CE), 14)
                addFloatingText(player.x, player.y - 34f, "+$${contract.type.rewardCash}!", Color(0xFF7BE8B3))
                showBanner(
                    "GIAO HÀNG XONG!",
                    contract.destLabel ?: "Điểm hẹn",
                    contract.type.rewardCash,
                    isFailure = false,
                    duration = 3.0f,
                )
                saveNow()
            } else {
                activeContract = contract.copy(timeLeftSec = nextTime)
            }
        }

        val mission = activeMission ?: return

        missionTimer?.let { t ->
            val next = t - dt
            missionTimer = next
            if (next <= 0f) {
                audio.playMissionFail()
                showBanner("HẾT GIỜ!", "Nhấn Làm Lại để thử lại ${mission.title}.", null, isFailure = true, duration = 4f)
                missionTimer = mission.timeLimitSec
                activeCheckpointIdx = 0
                if (mission.type == MissionType.INTERCEPT_RIVAL) {
                    beginMission(mission, showIntro = false)
                }
                return
            }
        }

        if (mission.type == MissionType.INTERCEPT_RIVAL) return

        val cp = mission.checkpoints.getOrNull(activeCheckpointIdx) ?: return
        val dist = hypot(cp.x - player.x, cp.y - player.y)
        if (dist <= cp.radius) {
            spawnBurst(cp.x, cp.y, Color(0xFFFFE09E), 14)
            audio.playPickup()
            if (mission.type == MissionType.ESCAPE_AND_RESPRAY) {
                setWanted(0)
                val nextIdx = (carColorIndex + 1) % WorldMap.carPaintSwatches.size
                carColorIndex = nextIdx
                val swatch = WorldMap.carPaintSwatches[nextIdx]
                player.vehicleId?.let { vid ->
                    vehicles.firstOrNull { it.id == vid }?.let {
                        it.primaryColor = swatch.first
                        it.accentColor = swatch.second
                        it.health = it.type.maxHealth
                    }
                }
                completeCurrentMission()
                return
            }
            activeCheckpointIdx++
            if (activeCheckpointIdx >= mission.checkpoints.size) {
                completeCurrentMission()
            } else {
                val nextCp = mission.checkpoints[activeCheckpointIdx]
                addFloatingText(player.x, player.y - 30f, "Tiếp theo: ${nextCp.label}", Color(0xFF6CE0CE))
            }
        }
    }

    private fun completeCurrentMission() {
        val mission = activeMission ?: return
        completedMissions.add(mission.id)
        cash += mission.rewardCash
        totalCashEarned += mission.rewardCash
        audio.playMissionSuccess()

        showBanner(
            "HOÀN THÀNH ${mission.chapterTitle}!",
            mission.title,
            mission.rewardCash,
            isFailure = false,
            duration = 3.8f,
        )

        val nextIdx = MissionCatalog.storyMissions.indexOfFirst { it.id == mission.id } + 1
        activeMissionIndex = nextIdx
        activeMission = null
        missionTimer = null
        activeCheckpointIdx = 0
        rivalVehicleId?.let { rid -> vehicles.removeAll { it.id == rid } }
        rivalVehicleId = null
        if (mission.type == MissionType.TOWER_FINALE) {
            setWanted(0)
        }
        saveNow()

        val nextMission = MissionCatalog.storyMissions.getOrNull(nextIdx)
        val afterOutro = {
            if (nextMission != null) {
                beginMission(nextMission, showIntro = true)
            }
            emitSnapshot()
        }
        if (mission.outroDialogue.isNotEmpty()) {
            showDialogue(mission.outroDialogue, onComplete = afterOutro)
        } else {
            afterOutro()
        }
        emitSnapshot()
    }

    private fun updateSkidMarks(dt: Float) {
        val it = skidMarks.iterator()
        while (it.hasNext()) {
            val s = it.next()
            s.life -= dt
            if (s.life <= 0f) it.remove()
        }
    }

    private fun updateParticles(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            if (p.life <= 0f) {
                it.remove()
                continue
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.isRing) {
                p.size += dt * 360f
            }
        }
        val maxP = graphicsQuality.maxParticles
        if (particles.size > maxP) {
            particles.subList(0, particles.size - maxP).clear()
        }
    }

    private fun updateFloatingTexts(dt: Float) {
        val it = floatingTexts.iterator()
        while (it.hasNext()) {
            val f = it.next()
            f.life -= dt
            f.y -= dt * 32f
            if (f.life <= 0f) it.remove()
        }
    }

    private fun updateCamera(dt: Float) {
        val lookAheadScale = if (player.vehicleId != null) 0.28f else 0.14f
        val targetX = safeFloat(player.x + player.vx * lookAheadScale, cameraX)
        val targetY = safeFloat(player.y + player.vy * lookAheadScale, cameraY)
        val smooth = (dt * 7.6f).coerceAtMost(1f)
        cameraX = safeFloat(cameraX + (targetX - cameraX) * smooth, targetX)
        cameraY = safeFloat(cameraY + (targetY - cameraY) * smooth, targetY)
    }

    fun getCurrentObjectiveTarget(): Pair<Float, Float>? {
        val pinX = gpsPinX
        val pinY = gpsPinY
        if (pinX != null && pinY != null) {
            return pinX to pinY
        }
        val contract = activeContract
        if ((contract?.type == SideContractType.DELIVERY_CONTRACT || contract?.type == SideContractType.PARAMEDIC_CONTRACT) &&
            contract.destX != null && contract.destY != null
        ) {
            return contract.destX to contract.destY
        }
        val mission = activeMission ?: return null
        if (mission.type == MissionType.INTERCEPT_RIVAL) {
            val rival = rivalVehicleId?.let { id -> vehicles.firstOrNull { it.id == id } }
            return rival?.let { it.x to it.y }
        }
        val cp = mission.checkpoints.getOrNull(activeCheckpointIdx) ?: return null
        return cp.x to cp.y
    }

    private fun findNearestVehicle(maxDist: Float): VehicleEntity? {
        return vehicles
            .filter { !it.isRivalTarget }
            .minByOrNull { hypot(it.x - player.x, it.y - player.y) }
            ?.takeIf { hypot(it.x - player.x, it.y - player.y) <= maxDist }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        val maxP = graphicsQuality.maxParticles
        if (maxP <= 0) return
        val scaledCount = when (graphicsQuality) {
            GraphicsQuality.ULTRA_LOW -> (count / 3).coerceAtLeast(1)
            GraphicsQuality.LOW -> (count / 2).coerceAtLeast(2)
            GraphicsQuality.MEDIUM -> count
            GraphicsQuality.HIGH -> count
        }
        val overflow = (particles.size + scaledCount) - maxP
        if (overflow > 0) {
            val toDrop = overflow.coerceAtMost(particles.size)
            particles.subList(0, toDrop).clear()
        }
        repeat(scaledCount) {
            val a = Random.nextFloat() * 6.283f
            val spd = 45f + Random.nextFloat() * 145f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd,
                    life = 0.32f + Random.nextFloat() * 0.22f,
                    maxLife = 0.54f,
                    size = 5f + Random.nextFloat() * 4f,
                    color = color,
                ),
            )
        }
    }

    private fun addFloatingText(x: Float, y: Float, text: String, color: Color) {
        val maxTexts = maxFloatingTexts()
        val overflow = (floatingTexts.size + 1) - maxTexts
        if (overflow > 0) {
            floatingTexts.subList(0, overflow.coerceAtMost(floatingTexts.size)).clear()
        }
        floatingTexts.add(FloatingText(x, y, text, color, life = 1.35f, maxLife = 1.35f))
    }

    private fun emitSnapshot() {
        val veh = player.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
        val nearVeh = if (veh == null) findNearestVehicle(96f) else null
        val nearGarage = hypot(player.x - WorldMap.garage.x, player.y - WorldMap.garage.y) < WorldMap.garage.radius + 46f
        val nearArmory = hypot(player.x - WorldMap.armory.x, player.y - WorldMap.armory.y) < WorldMap.armory.radius + 44f
        val target = getCurrentObjectiveTarget()
        val targetDist = target?.let { (hypot(it.first - player.x, it.second - player.y) / 3.2f).toInt() } ?: 0
        val rivalHealthRatio = if (activeMission?.type == MissionType.INTERCEPT_RIVAL) {
            rivalVehicleId?.let { id -> vehicles.firstOrNull { it.id == id } }?.let { (it.health / 220f).coerceIn(0f, 1f) }
        } else {
            null
        }
        val cp = activeMission?.checkpoints?.getOrNull(activeCheckpointIdx)
        val progressText = activeMission?.let { m ->
            if (m.checkpoints.size > 1) "${(activeCheckpointIdx + 1).coerceAtMost(m.checkpoints.size)}/${m.checkpoints.size}" else null
        }

        val gpsDist = if (gpsPinX != null && gpsPinY != null) {
            (hypot(gpsPinX!! - player.x, gpsPinY!! - player.y) / 3.2f).toInt()
        } else {
            0
        }
        val passiveRate = WorldMap.properties.filter { it.id in ownedProperties }.sumOf { it.incomePerCycle }

        onHudSnapshot?.invoke(
            HudSnapshot(
                inVehicle = veh != null,
                vehicleName = veh?.type?.displayName ?: "",
                isBoat = veh?.type?.isBoat == true,
                isMoto = veh?.type?.isMoto == true,
                speedKmh = veh?.let { (hypot(it.vx, it.vy) * 0.34f).toInt() } ?: 0,
                health = player.health.toInt(),
                armor = player.armor.toInt(),
                maxArmor = player.maxArmor.toInt(),
                turbo = player.turboEnergy.toInt(),
                maxTurbo = player.maxTurboEnergy.toInt(),
                cash = cash,
                wantedStars = wantedStars,
                wantedCooldownProgress = if (wantedStars > 0) (wantedCooldown / 22f).coerceIn(0f, 1f) else 0f,
                districtName = WorldMap.districtAt(player.x, player.y).labelVi,
                nearVehicleName = nearVeh?.type?.displayName,
                nearGarage = nearGarage,
                nearArmory = nearArmory,
                cameraMode = cameraMode,
                timeOfDay = timeOfDay,
                radioStation = radioStation,
                sfxEnabled = sfxEnabled,
                activeMissionId = activeMission?.id,
                activeMissionTitle = activeMission?.let { "${it.chapterTitle}: ${it.title}" },
                activeObjectiveLabel = cp?.label ?: activeMission?.subtitle,
                missionProgressText = progressText,
                missionTimerSec = missionTimer,
                targetHealthRatio = rivalHealthRatio,
                targetDistanceM = targetDist,
                completedMissionCount = completedMissions.size,
                totalMissionCount = MissionCatalog.storyMissions.size,
                collectedCassetteCount = cassettes.count { it.collected },
                totalCassetteCount = cassettes.size,
                activeDialogue = dialogueQueue.getOrNull(dialogueIndex),
                dialogueIndex = dialogueIndex,
                dialogueTotal = dialogueQueue.size,
                bannerTitle = bannerTitle,
                bannerSubtitle = bannerSubtitle,
                bannerReward = bannerReward,
                bannerIsFailure = bannerIsFailure,
                allStoryCleared = completedMissions.size >= MissionCatalog.storyMissions.size,
                playerX = player.x,
                playerY = player.y,
                targetX = target?.first,
                targetY = target?.second,
                gpsPinX = gpsPinX,
                gpsPinY = gpsPinY,
                gpsDistanceM = gpsDist,
                dashReady = player.dashCooldown <= 0f,
                rollReady = player.rollCooldown <= 0f,
                waveReady = player.waveCooldown <= 0f,
                carColorIndex = carColorIndex,
                equippedWeapon = equippedWeapon,
                unlockedWeapons = unlockedWeapons.toSet(),
                currentAmmo = weaponAmmo[equippedWeapon] ?: 0,
                weaponAmmoMap = weaponAmmo.toMap(),
                driftScore = driftScore.toInt(),
                driftMultiplier = driftMultiplier,
                isDrifting = isDriftingNow && driftScore >= 10f,
                defeatedDrones = defeatedDrones,
                graphicsQuality = graphicsQuality,
                fpsTarget = fpsTarget,
                showFpsCounter = showFpsCounter,
                currentFps = currentFps,
                drivingControlMode = drivingControlMode,
                ownedVehicles = ownedVehicles.toSet(),
                activeGarageVehicle = activeGarageVehicle,
                upgrades = upgrades,
                driftSmokeIndex = driftSmokeIndex,
                activeContract = activeContract,
                roadblockCount = roadblocks.size,
                ownedProperties = ownedProperties.toSet(),
                passiveIncomeRate = passiveRate,
                claimedTurfs = claimedTurfs.toSet(),
                activeTurfWar = activeTurfWar,
                activeSurvival = activeSurvival,
                bestSurvivalWave = bestSurvivalWave,
                chopperActive = chopper.active,
                targetLock = currentTargetLock,
                isRaining = isRaining,
            ),
        )
    }

    private fun angleDiff(from: Float, to: Float): Float {
        var diff = (to - from) % (2f * PI.toFloat())
        if (diff > PI) diff -= (2f * PI).toFloat()
        if (diff < -PI) diff += (2f * PI).toFloat()
        return diff
    }

    private fun lerpAngle(from: Float, to: Float, t: Float): Float {
        return from + angleDiff(from, to) * t
    }
}
