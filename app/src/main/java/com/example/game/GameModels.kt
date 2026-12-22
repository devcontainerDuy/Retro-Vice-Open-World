package com.example.game

import androidx.compose.ui.graphics.Color

enum class CameraMode {
    TOP_DOWN,
    ANGLED_3D,
}

enum class DrivingControlMode(val labelVi: String) {
    JOYSTICK("Joystick"),
    BUTTONS("Nút lái"),
}

enum class GraphicsQuality(
    val labelVi: String,
    val shortLabelVi: String,
    val autoFps: Int,
    val maxParticles: Int,
    val maxSkidMarks: Int,
    val drawShadows: Boolean,
    val drawScanlines: Boolean,
    val drawVignette: Boolean,
    val drawLampGlow: Boolean,
    val drawHeadlights: Boolean,
    val drawGrassTiles: Boolean,
    val drawWindows: Boolean,
    val drawOceanShimmer: Boolean,
    val drawAtmosphereGradient: Boolean,
    val cullMargin: Float,
    val hudIntervalSec: Float,
    val maxTrafficCount: Int,
    val maxPedCount: Int,
    val maxRoadblocks: Int,
) {
    ULTRA_LOW(
        labelVi = "Cực thấp",
        shortLabelVi = "CỰC THẤP",
        autoFps = 30,
        maxParticles = 14,
        maxSkidMarks = 0,
        drawShadows = false,
        drawScanlines = false,
        drawVignette = false,
        drawLampGlow = false,
        drawHeadlights = false,
        drawGrassTiles = false,
        drawWindows = false,
        drawOceanShimmer = false,
        drawAtmosphereGradient = false,
        cullMargin = 95f,
        hudIntervalSec = 0.14f,
        maxTrafficCount = 3,
        maxPedCount = 6,
        maxRoadblocks = 2,
    ),
    LOW(
        labelVi = "Thấp",
        shortLabelVi = "THẤP",
        autoFps = 45,
        maxParticles = 30,
        maxSkidMarks = 32,
        drawShadows = false,
        drawScanlines = false,
        drawVignette = false,
        drawLampGlow = false,
        drawHeadlights = false,
        drawGrassTiles = false,
        drawWindows = true,
        drawOceanShimmer = false,
        drawAtmosphereGradient = false,
        cullMargin = 130f,
        hudIntervalSec = 0.11f,
        maxTrafficCount = 4,
        maxPedCount = 10,
        maxRoadblocks = 3,
    ),
    MEDIUM(
        labelVi = "Trung bình",
        shortLabelVi = "TRUNG BÌNH",
        autoFps = 60,
        maxParticles = 64,
        maxSkidMarks = 85,
        drawShadows = true,
        drawScanlines = false,
        drawVignette = true,
        drawLampGlow = false,
        drawHeadlights = true,
        drawGrassTiles = true,
        drawWindows = true,
        drawOceanShimmer = true,
        drawAtmosphereGradient = false,
        cullMargin = 190f,
        hudIntervalSec = 0.08f,
        maxTrafficCount = 6,
        maxPedCount = 18,
        maxRoadblocks = 4,
    ),
    HIGH(
        labelVi = "Cao",
        shortLabelVi = "CAO",
        autoFps = 60,
        maxParticles = 130,
        maxSkidMarks = 160,
        drawShadows = true,
        drawScanlines = true,
        drawVignette = true,
        drawLampGlow = true,
        drawHeadlights = true,
        drawGrassTiles = true,
        drawWindows = true,
        drawOceanShimmer = true,
        drawAtmosphereGradient = true,
        cullMargin = 250f,
        hudIntervalSec = 0.07f,
        maxTrafficCount = 6,
        maxPedCount = 18,
        maxRoadblocks = 5,
    ),
}

enum class FpsTarget(val labelVi: String, val fpsCap: Int?) {
    AUTO("Tự động", null),
    FPS_30("30 FPS", 30),
    FPS_45("45 FPS", 45),
    FPS_60("60 FPS", 60),
}

enum class TimeOfDay(val labelVi: String) {
    SUNSET("Hoàng hôn"),
    DAY("Nắng biển"),
    TWILIGHT("Chập tối"),
    NIGHT("Đêm 86"),
    NIGHT_RAIN("Mưa đêm 86"),
}

enum class RadioStation(val labelVi: String) {
    PINK_FM("Sóng Hồng FM"),
    NIGHT_86("Biển Đêm 86"),
    OFF("Tắt đài"),
}

enum class District(val labelVi: String) {
    CORAL_BEACH("Bãi Biển Ngọc"),
    PALM_BOULEVARD("Đại Lộ Cọ"),
    OLD_TOWN("Khu Phố Cũ"),
    SILVER_HARBOR("Bến Cảng Bạc"),
    SUNSET_HILLS("Đồi Đài Phát Thanh"),
    NEON_GARAGE("Xưởng Xe Retro"),
}

enum class VehicleType(
    val displayName: String,
    val length: Float,
    val width: Float,
    val height: Float,
    val maxSpeed: Float,
    val accel: Float,
    val turnRate: Float,
    val grip: Float,
    val maxHealth: Float,
    val convertible: Boolean = false,
    val isVan: Boolean = false,
    val isPatrol: Boolean = false,
    val isMoto: Boolean = false,
    val isBoat: Boolean = false,
    val price: Int = 0,
    val inShowroom: Boolean = true,
) {
    FLAMINGO_GT(
        displayName = "Flamingo GT",
        length = 74f,
        width = 38f,
        height = 19f,
        maxSpeed = 520f,
        accel = 560f,
        turnRate = 3.1f,
        grip = 4.6f,
        maxHealth = 110f,
        convertible = true,
        price = 0,
    ),
    OCEANIC_SEDAN(
        displayName = "Oceanic '86",
        length = 78f,
        width = 40f,
        height = 24f,
        maxSpeed = 435f,
        accel = 450f,
        turnRate = 2.65f,
        grip = 5.4f,
        maxHealth = 135f,
        price = 280,
    ),
    BREEZE_VAN(
        displayName = "Breeze Van",
        length = 86f,
        width = 44f,
        height = 34f,
        maxSpeed = 385f,
        accel = 390f,
        turnRate = 2.25f,
        grip = 5.8f,
        maxHealth = 190f,
        isVan = true,
        price = 480,
    ),
    COMET_TAXI(
        displayName = "Comet Taxi",
        length = 76f,
        width = 39f,
        height = 24f,
        maxSpeed = 460f,
        accel = 485f,
        turnRate = 2.9f,
        grip = 5.0f,
        maxHealth = 125f,
        price = 360,
    ),
    PATROL_CRUISER(
        displayName = "Tuần Tra 86",
        length = 80f,
        width = 41f,
        height = 25f,
        maxSpeed = 485f,
        accel = 520f,
        turnRate = 2.95f,
        grip = 5.2f,
        maxHealth = 160f,
        isPatrol = true,
        price = 0,
        inShowroom = false,
    ),
    MIRAGE_TURBO(
        displayName = "Mirage Turbo",
        length = 78f,
        width = 40f,
        height = 20f,
        maxSpeed = 590f,
        accel = 650f,
        turnRate = 3.3f,
        grip = 4.4f,
        maxHealth = 115f,
        convertible = false,
        price = 780,
    ),
    SOLSTICE_86(
        displayName = "Solstice '86",
        length = 80f,
        width = 41f,
        height = 18f,
        maxSpeed = 655f,
        accel = 720f,
        turnRate = 3.5f,
        grip = 4.25f,
        maxHealth = 135f,
        convertible = true,
        price = 1250,
    ),
    NEON_MOTO(
        displayName = "Neon Moto",
        length = 56f,
        width = 22f,
        height = 20f,
        maxSpeed = 610f,
        accel = 760f,
        turnRate = 4.15f,
        grip = 4.9f,
        maxHealth = 78f,
        isMoto = true,
        price = 620,
    ),
    WAVE_JET(
        displayName = "Ca Nô Sóng Bạc",
        length = 84f,
        width = 36f,
        height = 16f,
        maxSpeed = 540f,
        accel = 580f,
        turnRate = 3.2f,
        grip = 3.9f,
        maxHealth = 150f,
        isBoat = true,
        price = 950,
        inShowroom = false,
    ),
}

enum class BuildingStyle {
    ART_DECO_HOTEL,
    RETRO_DINER,
    TOWN_HOUSE,
    WAREHOUSE,
    GARAGE,
    VILLA,
    RADIO_TOWER,
    KIOSK,
}

data class Building(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val height: Float,
    val roofColor: Color,
    val wallColor: Color,
    val trimColor: Color,
    val awningColor: Color? = null,
    val style: BuildingStyle = BuildingStyle.ART_DECO_HOTEL,
    val signText: String? = null,
    val signColor: Color = Color(0xFFFFA0B2),
    val hasPool: Boolean = false,
)

data class PalmTree(
    val x: Float,
    val y: Float,
    val height: Float,
    val swayOffset: Float,
    val scale: Float = 1f,
)

data class StreetLamp(
    val x: Float,
    val y: Float,
)

data class BeachProp(
    val x: Float,
    val y: Float,
    val isUmbrella: Boolean,
    val color: Color,
)

data class RoadRect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val horizontal: Boolean,
)

data class ZoneRect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val district: District,
)

data class VehicleEntity(
    val id: Int,
    val type: VehicleType,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = 0f,
    var speed: Float = 0f,
    var primaryColor: Color,
    var accentColor: Color,
    var health: Float = type.maxHealth,
    var isPlayerControlled: Boolean = false,
    var isTraffic: Boolean = false,
    var isPatrol: Boolean = type.isPatrol,
    var isRivalTarget: Boolean = false,
    var trafficAxisHorizontal: Boolean = true,
    var trafficDir: Float = 1f,
    var sirenPhase: Float = 0f,
    var hitFlash: Float = 0f,
    var spawnX: Float = x,
    var spawnY: Float = y,
    var spawnAngle: Float = angle,
)

data class PlayerEntity(
    var x: Float = 760f,
    var y: Float = 1600f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = -1.57f,
    var health: Float = 100f,
    val maxHealth: Float = 100f,
    var armor: Float = 50f,
    val maxArmor: Float = 100f,
    var turboEnergy: Float = 100f,
    val maxTurboEnergy: Float = 100f,
    var dashCooldown: Float = 0f,
    var dashTimer: Float = 0f,
    var rollTimer: Float = 0f,
    var rollCooldown: Float = 0f,
    var rollAngle: Float = 0f,
    var invulnTimer: Float = 0f,
    var waveCooldown: Float = 0f,
    var walkAnim: Float = 0f,
    var vehicleId: Int? = null,
    var hurtFlash: Float = 0f,
)

data class PedestrianEntity(
    var x: Float,
    var y: Float,
    var angle: Float,
    var speed: Float,
    val shirtColor: Color,
    val hairColor: Color,
    val pantsColor: Color,
    var walkTimer: Float = 0f,
    var turnTimer: Float = 2f,
    var homeX: Float = x,
    var homeY: Float = y,
    var panicTimer: Float = 0f,
)

data class CassettePickup(
    val id: Int,
    val name: String,
    val x: Float,
    val y: Float,
    val reward: Int,
    var collected: Boolean = false,
)

data class SideRaceRing(
    val id: Int,
    val x: Float,
    val y: Float,
    val reward: Int,
    var cooldown: Float = 0f,
)

data class Particle(
    var x: Float,
    var y: Float,
    var z: Float = 0f,
    var vx: Float,
    var vy: Float,
    var vz: Float = 0f,
    var life: Float,
    var maxLife: Float,
    var size: Float,
    var color: Color,
    var isRing: Boolean = false,
)

data class FloatingText(
    var x: Float,
    var y: Float,
    var text: String,
    var color: Color,
    var life: Float,
    var maxLife: Float = 1.4f,
)

data class MissionCheckpoint(
    val x: Float,
    val y: Float,
    val label: String,
    val radius: Float = 72f,
)

enum class MissionType {
    REACH_POINT,
    TIMED_DELIVERY,
    INTERCEPT_RIVAL,
    ESCAPE_AND_RESPRAY,
    ESCORT_RESCUE,
    TOWER_FINALE,
}

enum class PortraitId {
    MINH,
    LINH,
    VICTOR,
    KHAI,
}

data class DialogueLine(
    val speaker: String,
    val portrait: PortraitId,
    val text: String,
)

data class MissionDef(
    val id: Int,
    val chapterTitle: String,
    val title: String,
    val subtitle: String,
    val type: MissionType,
    val rewardCash: Int,
    val timeLimitSec: Float?,
    val checkpoints: List<MissionCheckpoint>,
    val introDialogue: List<DialogueLine>,
    val outroDialogue: List<DialogueLine>,
    val startWantStars: Int = 0,
)

enum class WeaponType(
    val displayName: String,
    val shortName: String,
    val price: Int,
    val ammoPrice: Int,
    val maxAmmo: Int,
    val ammoPackSize: Int,
    val fireRateSec: Float,
    val damage: Float,
    val projectileSpeed: Float,
    val pellets: Int,
    val spreadRad: Float,
    val range: Float,
    val color: Color,
    val isMelee: Boolean = false,
    val isSonic: Boolean = false,
) {
    PIXEL_PISTOL(
        displayName = "Súng Lục Ánh Sáng",
        shortName = "LỤC 86",
        price = 0,
        ammoPrice = 0,
        maxAmmo = 999,
        ammoPackSize = 999,
        fireRateSec = 0.28f,
        damage = 22f,
        projectileSpeed = 780f,
        pellets = 1,
        spreadRad = 0.04f,
        range = 460f,
        color = Color(0xFF6CE0CE),
    ),
    SYNTH_SMG(
        displayName = "Tiểu Liên Sóng Hồng",
        shortName = "TIỂU LIÊN",
        price = 320,
        ammoPrice = 80,
        maxAmmo = 240,
        ammoPackSize = 80,
        fireRateSec = 0.11f,
        damage = 14f,
        projectileSpeed = 860f,
        pellets = 1,
        spreadRad = 0.11f,
        range = 430f,
        color = Color(0xFFFF7F96),
    ),
    TROPIC_SHOTGUN(
        displayName = "Súng Săn Bão Biển",
        shortName = "SHOTGUN",
        price = 500,
        ammoPrice = 100,
        maxAmmo = 60,
        ammoPackSize = 20,
        fireRateSec = 0.62f,
        damage = 13f,
        projectileSpeed = 690f,
        pellets = 5,
        spreadRad = 0.34f,
        range = 280f,
        color = Color(0xFFFFE09E),
    ),
    SONIC_LAUNCHER(
        displayName = "Pháo Sóng Âm",
        shortName = "PHÁO ÂM",
        price = 850,
        ammoPrice = 140,
        maxAmmo = 24,
        ammoPackSize = 8,
        fireRateSec = 0.85f,
        damage = 55f,
        projectileSpeed = 520f,
        pellets = 1,
        spreadRad = 0f,
        range = 520f,
        color = Color(0xFFC09BFF),
        isSonic = true,
    ),
    NEON_KATANA(
        displayName = "Gậy Đèn Neon",
        shortName = "GẬY NEON",
        price = 240,
        ammoPrice = 0,
        maxAmmo = 999,
        ammoPackSize = 999,
        fireRateSec = 0.34f,
        damage = 38f,
        projectileSpeed = 620f,
        pellets = 1,
        spreadRad = 0f,
        range = 105f,
        color = Color(0xFFFFA0B2),
        isMelee = true,
    ),
    PLASMA_RIFLE(
        displayName = "Trường Plasma '86",
        shortName = "PLASMA",
        price = 1150,
        ammoPrice = 160,
        maxAmmo = 90,
        ammoPackSize = 30,
        fireRateSec = 0.19f,
        damage = 32f,
        projectileSpeed = 980f,
        pellets = 1,
        spreadRad = 0.03f,
        range = 590f,
        color = Color(0xFF7BE8B3),
    ),
}

data class ProjectileEntity(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var life: Float,
    val damage: Float,
    val color: Color,
    val isSonic: Boolean = false,
    val fromPlayer: Boolean = true,
    val radius: Float = 7f,
)

data class SkidMark(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    var life: Float,
    val maxLife: Float = 6.5f,
    val color: Color = Color(0xFF1E172E),
)

data class AmmoCratePickup(
    val id: Int,
    val x: Float,
    val y: Float,
    var cooldown: Float = 0f,
)

data class SecurityDrone(
    val id: Int,
    var x: Float,
    var y: Float,
    val homeX: Float,
    val homeY: Float,
    var health: Float = 65f,
    val maxHealth: Float = 65f,
    var hitFlash: Float = 0f,
    var orbitPhase: Float = 0f,
    var fireTimer: Float = 2.4f,
    var respawnTimer: Float = 0f,
    val rewardCash: Int = 90,
)

data class ArmoryInfo(
    val x: Float = 1320f,
    val y: Float = 1400f,
    val radius: Float = 80f,
)

enum class CarUpgradeStat(val labelVi: String, val descVi: String, val baseCost: Int) {
    ENGINE("Tốc độ", "+10% tốc độ & tăng tốc", 220),
    DRIFT("Bám Drift", "+12% góc cua & +25% điểm", 200),
    ARMOR("Giáp xe", "+25 giáp tối đa & chống va chạm", 180),
    TURBO("Turbo", "+25 năng lượng & hồi nhanh hơn", 210),
}

data class CarUpgrades(
    val engineLv: Int = 0,
    val driftLv: Int = 0,
    val armorLv: Int = 0,
    val turboLv: Int = 0,
) {
    fun levelOf(stat: CarUpgradeStat): Int = when (stat) {
        CarUpgradeStat.ENGINE -> engineLv
        CarUpgradeStat.DRIFT -> driftLv
        CarUpgradeStat.ARMOR -> armorLv
        CarUpgradeStat.TURBO -> turboLv
    }

    fun nextCost(stat: CarUpgradeStat): Int {
        val lv = levelOf(stat)
        return stat.baseCost * (lv + 1)
    }

    fun upgrade(stat: CarUpgradeStat): CarUpgrades = when (stat) {
        CarUpgradeStat.ENGINE -> copy(engineLv = (engineLv + 1).coerceAtMost(MAX_LEVEL))
        CarUpgradeStat.DRIFT -> copy(driftLv = (driftLv + 1).coerceAtMost(MAX_LEVEL))
        CarUpgradeStat.ARMOR -> copy(armorLv = (armorLv + 1).coerceAtMost(MAX_LEVEL))
        CarUpgradeStat.TURBO -> copy(turboLv = (turboLv + 1).coerceAtMost(MAX_LEVEL))
    }

    companion object {
        const val MAX_LEVEL = 3
    }
}

enum class SideContractType(val titleVi: String, val rewardCash: Int, val timeLimitSec: Float) {
    DRIFT_CONTRACT("Thử thách Drift", 320, 45f),
    DELIVERY_CONTRACT("Giao hàng nhanh", 280, 42f),
    PARAMEDIC_CONTRACT("Cứu thương", 300, 50f),
}

data class SideContractState(
    val type: SideContractType,
    val timeLeftSec: Float,
    val targetPoints: Int = 260,
    val progressPoints: Int = 0,
    val destX: Float? = null,
    val destY: Float? = null,
    val destLabel: String? = null,
)

data class RoadblockEntity(
    val id: Int,
    val x: Float,
    val y: Float,
    val horizontal: Boolean,
    val halfLength: Float = 66f,
    var flashPhase: Float = 0f,
)

data class GameInputState(
    var moveX: Float = 0f,
    var moveY: Float = 0f,
    var steerLeftHeld: Boolean = false,
    var steerRightHeld: Boolean = false,
    var gasHeld: Boolean = false,
    var brakeHeld: Boolean = false,
    var turboHeld: Boolean = false,
    var driftHeld: Boolean = false,
    var fireHeld: Boolean = false,
)

data class GarageInfo(
    val x: Float = 2000f,
    val y: Float = 2470f,
    val radius: Float = 96f,
)

enum class DriftSmokeColor(val labelVi: String, val color: Color) {
    CLASSIC("Trắng kem", Color(0xFFDFFAF7)),
    FLAMINGO("Hồng đào", Color(0xFFFF7F96)),
    MINT("Bạc hà", Color(0xFF6CE0CE)),
    GOLD("Hoàng hôn", Color(0xFFFFE09E)),
    LAVENDER("Tím đêm", Color(0xFFC09BFF)),
}

enum class DriverRole {
    CIVILIAN,
    POLICE,
    GANG,
    RIVAL,
}

data class EjectedDriver(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var spinAngle: Float,
    var tumbleTimer: Float,
    var standUpTimer: Float,
    val role: DriverRole,
    val shirtColor: Color,
    val hairColor: Color = Color(0xFF2D1E47),
    var retaliating: Boolean = false,
    var fireCooldown: Float = 1.6f,
    var health: Float = 45f,
    val maxHealth: Float = 45f,
    var hitFlash: Float = 0f,
    var life: Float = 14f,
)

data class ChopperEntity(
    var x: Float = 1500f,
    var y: Float = 1500f,
    var orbitAngle: Float = 0f,
    var rotorPhase: Float = 0f,
    var spotlightX: Float = 1500f,
    var spotlightY: Float = 1500f,
    var active: Boolean = false,
)

data class HostileEnemy(
    val id: Int,
    var x: Float,
    var y: Float,
    var health: Float,
    val maxHealth: Float,
    val isBoss: Boolean = false,
    val isSurvival: Boolean = false,
    val turfId: String? = null,
    val shirtColor: Color = Color(0xFFE05263),
    var hitFlash: Float = 0f,
    var fireTimer: Float = 1.8f,
    var walkAnim: Float = 0f,
)

data class PropertyDef(
    val id: String,
    val name: String,
    val price: Int,
    val incomePerCycle: Int,
    val x: Float,
    val y: Float,
    val color: Color,
)

data class TurfZoneDef(
    val id: String,
    val name: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val centerX: Float,
    val centerY: Float,
    val tributePerCycle: Int = 85,
)

data class TurfWarState(
    val turfId: String,
    val turfName: String,
    val remainingEnemies: Int,
    val totalEnemies: Int,
)

data class SurvivalState(
    val wave: Int,
    val remainingEnemies: Int,
    val timeInWave: Float = 0f,
)

data class TargetLockInfo(
    val x: Float,
    val y: Float,
    val label: String,
    val healthRatio: Float,
)

data class CharacterProfile(
    val name: String,
    val role: String,
    val bio: String,
    val portrait: PortraitId,
    val accent: Color,
)

data class ChronicleChapter(
    val title: String,
    val summary: String,
)

data class GameSaveData(
    val hasSave: Boolean = false,
    val cash: Int = 250,
    val completedMissions: Set<Int> = emptySet(),
    val activeMissionIndex: Int = 0,
    val collectedCassettes: Set<Int> = emptySet(),
    val cameraMode: CameraMode = CameraMode.ANGLED_3D,
    val timeOfDay: TimeOfDay = TimeOfDay.SUNSET,
    val radioStation: RadioStation = RadioStation.PINK_FM,
    val sfxEnabled: Boolean = true,
    val totalCashEarned: Int = 250,
    val carColorIndex: Int = 0,
    val playerX: Float = 760f,
    val playerY: Float = 1650f,
    val unlockedWeapons: Set<WeaponType> = setOf(WeaponType.PIXEL_PISTOL),
    val equippedWeapon: WeaponType = WeaponType.PIXEL_PISTOL,
    val weaponAmmo: Map<WeaponType, Int> = mapOf(
        WeaponType.PIXEL_PISTOL to 999,
        WeaponType.SYNTH_SMG to 120,
        WeaponType.TROPIC_SHOTGUN to 24,
        WeaponType.SONIC_LAUNCHER to 8,
        WeaponType.NEON_KATANA to 999,
        WeaponType.PLASMA_RIFLE to 30,
    ),
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val fpsTarget: FpsTarget = FpsTarget.AUTO,
    val showFpsCounter: Boolean = true,
    val drivingControlMode: DrivingControlMode = DrivingControlMode.JOYSTICK,
    val ownedVehicles: Set<VehicleType> = setOf(VehicleType.FLAMINGO_GT),
    val activeGarageVehicle: VehicleType = VehicleType.FLAMINGO_GT,
    val upgrades: CarUpgrades = CarUpgrades(),
    val driftSmokeIndex: Int = 0,
    val ownedProperties: Set<String> = emptySet(),
    val claimedTurfs: Set<String> = emptySet(),
    val bestSurvivalWave: Int = 0,
    val introSeen: Boolean = false,
)

data class HudSnapshot(
    val inVehicle: Boolean = false,
    val vehicleName: String = "",
    val isBoat: Boolean = false,
    val isMoto: Boolean = false,
    val speedKmh: Int = 0,
    val health: Int = 100,
    val armor: Int = 50,
    val maxArmor: Int = 100,
    val turbo: Int = 100,
    val maxTurbo: Int = 100,
    val cash: Int = 250,
    val wantedStars: Int = 0,
    val wantedCooldownProgress: Float = 0f,
    val districtName: String = District.PALM_BOULEVARD.labelVi,
    val nearVehicleName: String? = null,
    val nearGarage: Boolean = false,
    val nearArmory: Boolean = false,
    val cameraMode: CameraMode = CameraMode.ANGLED_3D,
    val timeOfDay: TimeOfDay = TimeOfDay.SUNSET,
    val radioStation: RadioStation = RadioStation.PINK_FM,
    val sfxEnabled: Boolean = true,
    val activeMissionId: Int? = null,
    val activeMissionTitle: String? = null,
    val activeObjectiveLabel: String? = null,
    val missionProgressText: String? = null,
    val missionTimerSec: Float? = null,
    val targetHealthRatio: Float? = null,
    val targetDistanceM: Int = 0,
    val completedMissionCount: Int = 0,
    val totalMissionCount: Int = 8,
    val collectedCassetteCount: Int = 0,
    val totalCassetteCount: Int = 10,
    val activeDialogue: DialogueLine? = null,
    val dialogueIndex: Int = 0,
    val dialogueTotal: Int = 0,
    val bannerTitle: String? = null,
    val bannerSubtitle: String? = null,
    val bannerReward: Int? = null,
    val bannerIsFailure: Boolean = false,
    val allStoryCleared: Boolean = false,
    val playerX: Float = 760f,
    val playerY: Float = 1650f,
    val targetX: Float? = null,
    val targetY: Float? = null,
    val gpsPinX: Float? = null,
    val gpsPinY: Float? = null,
    val gpsDistanceM: Int = 0,
    val dashReady: Boolean = true,
    val rollReady: Boolean = true,
    val waveReady: Boolean = true,
    val carColorIndex: Int = 0,
    val equippedWeapon: WeaponType = WeaponType.PIXEL_PISTOL,
    val unlockedWeapons: Set<WeaponType> = setOf(WeaponType.PIXEL_PISTOL),
    val currentAmmo: Int = 999,
    val weaponAmmoMap: Map<WeaponType, Int> = emptyMap(),
    val driftScore: Int = 0,
    val driftMultiplier: Int = 1,
    val isDrifting: Boolean = false,
    val defeatedDrones: Int = 0,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val fpsTarget: FpsTarget = FpsTarget.AUTO,
    val showFpsCounter: Boolean = true,
    val currentFps: Int = 60,
    val drivingControlMode: DrivingControlMode = DrivingControlMode.JOYSTICK,
    val ownedVehicles: Set<VehicleType> = setOf(VehicleType.FLAMINGO_GT),
    val activeGarageVehicle: VehicleType = VehicleType.FLAMINGO_GT,
    val upgrades: CarUpgrades = CarUpgrades(),
    val driftSmokeIndex: Int = 0,
    val activeContract: SideContractState? = null,
    val roadblockCount: Int = 0,
    val ownedProperties: Set<String> = emptySet(),
    val passiveIncomeRate: Int = 0,
    val claimedTurfs: Set<String> = emptySet(),
    val activeTurfWar: TurfWarState? = null,
    val activeSurvival: SurvivalState? = null,
    val bestSurvivalWave: Int = 0,
    val chopperActive: Boolean = false,
    val targetLock: TargetLockInfo? = null,
    val isRaining: Boolean = false,
)
