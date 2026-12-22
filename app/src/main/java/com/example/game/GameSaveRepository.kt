package com.example.game

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "game_save")
data class GameSaveEntity(
    @PrimaryKey val slotId: Int = 0,
    val cash: Int = 250,
    val completedMissionsCsv: String = "",
    val activeMissionIndex: Int = 0,
    val collectedCassettesCsv: String = "",
    val cameraMode: String = CameraMode.ANGLED_3D.name,
    val timeOfDay: String = TimeOfDay.SUNSET.name,
    val radioStation: String = RadioStation.PINK_FM.name,
    val sfxEnabled: Boolean = true,
    val totalCashEarned: Int = 250,
    val carColorIndex: Int = 0,
    val playerX: Float = 760f,
    val playerY: Float = 1650f,
    val unlockedWeaponsCsv: String = WeaponType.PIXEL_PISTOL.name,
    val equippedWeapon: String = WeaponType.PIXEL_PISTOL.name,
    val weaponAmmoCsv: String = "PIXEL_PISTOL:999,SYNTH_SMG:120,TROPIC_SHOTGUN:24,SONIC_LAUNCHER:8",
    val graphicsQuality: String = GraphicsQuality.MEDIUM.name,
    val fpsTarget: String = FpsTarget.AUTO.name,
    val showFpsCounter: Boolean = true,
    val drivingControlMode: String = DrivingControlMode.JOYSTICK.name,
    val ownedVehiclesCsv: String = VehicleType.FLAMINGO_GT.name,
    val activeGarageVehicle: String = VehicleType.FLAMINGO_GT.name,
    val engineLv: Int = 0,
    val driftLv: Int = 0,
    val armorLv: Int = 0,
    val turboLv: Int = 0,
    val driftSmokeIndex: Int = 0,
    val ownedPropertiesCsv: String = "",
    val claimedTurfsCsv: String = "",
    val bestSurvivalWave: Int = 0,
    val introSeen: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Dao
interface GameSaveDao {
    @Query("SELECT * FROM game_save WHERE slotId = 0 LIMIT 1")
    fun observeSave(): Flow<GameSaveEntity?>

    @Query("SELECT * FROM game_save WHERE slotId = 0 LIMIT 1")
    suspend fun loadSave(): GameSaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(entity: GameSaveEntity)

    @Query("DELETE FROM game_save WHERE slotId = 0")
    suspend fun clearSave()
}

@Database(entities = [GameSaveEntity::class], version = 5, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameSaveDao(): GameSaveDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "sunset_bay_86.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class GameSaveRepository(private val dao: GameSaveDao) {
    val saveFlow: Flow<GameSaveData> = dao.observeSave().map { entity ->
        entity?.toSaveData() ?: GameSaveData(hasSave = false)
    }

    suspend fun load(): GameSaveData {
        return dao.loadSave()?.toSaveData() ?: GameSaveData(hasSave = false)
    }

    suspend fun save(data: GameSaveData) {
        dao.upsertSave(data.toEntity())
    }

    suspend fun clear() {
        dao.clearSave()
    }

    private fun GameSaveEntity.toSaveData(): GameSaveData {
        val missions = completedMissionsCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        val cassettes = collectedCassettesCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        val unlocked = unlockedWeaponsCsv.split(",")
            .mapNotNull { name -> runCatching { WeaponType.valueOf(name.trim()) }.getOrNull() }
            .toSet()
            .ifEmpty { setOf(WeaponType.PIXEL_PISTOL) }
        val equipped = runCatching { WeaponType.valueOf(equippedWeapon) }
            .getOrDefault(WeaponType.PIXEL_PISTOL)
            .let { if (it in unlocked) it else WeaponType.PIXEL_PISTOL }
        val ammoMap = mutableMapOf(
            WeaponType.PIXEL_PISTOL to 999,
            WeaponType.SYNTH_SMG to 120,
            WeaponType.TROPIC_SHOTGUN to 24,
            WeaponType.SONIC_LAUNCHER to 8,
            WeaponType.NEON_KATANA to 999,
            WeaponType.PLASMA_RIFLE to 30,
        )
        weaponAmmoCsv.split(",").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val type = runCatching { WeaponType.valueOf(parts[0].trim()) }.getOrNull()
                val count = parts[1].trim().toIntOrNull()
                if (type != null && count != null) {
                    ammoMap[type] = count.coerceIn(0, type.maxAmmo)
                }
            }
        }
        val owned = ownedVehiclesCsv.split(",")
            .mapNotNull { name -> runCatching { VehicleType.valueOf(name.trim()) }.getOrNull() }
            .toSet()
            .ifEmpty { setOf(VehicleType.FLAMINGO_GT) }
        val activeCar = runCatching { VehicleType.valueOf(activeGarageVehicle) }
            .getOrDefault(VehicleType.FLAMINGO_GT)
            .let { if (it in owned) it else VehicleType.FLAMINGO_GT }

        return GameSaveData(
            hasSave = true,
            cash = cash,
            completedMissions = missions,
            activeMissionIndex = activeMissionIndex.coerceIn(0, MissionCatalog.storyMissions.size),
            collectedCassettes = cassettes,
            cameraMode = runCatching { CameraMode.valueOf(cameraMode) }.getOrDefault(CameraMode.ANGLED_3D),
            timeOfDay = runCatching { TimeOfDay.valueOf(timeOfDay) }.getOrDefault(TimeOfDay.SUNSET),
            radioStation = runCatching { RadioStation.valueOf(radioStation) }.getOrDefault(RadioStation.PINK_FM),
            sfxEnabled = sfxEnabled,
            totalCashEarned = totalCashEarned,
            carColorIndex = carColorIndex.coerceIn(0, WorldMap.carPaintSwatches.lastIndex),
            playerX = playerX,
            playerY = playerY,
            unlockedWeapons = unlocked,
            equippedWeapon = equipped,
            weaponAmmo = ammoMap,
            graphicsQuality = runCatching { GraphicsQuality.valueOf(graphicsQuality) }.getOrDefault(GraphicsQuality.MEDIUM),
            fpsTarget = runCatching { FpsTarget.valueOf(fpsTarget) }.getOrDefault(FpsTarget.AUTO),
            showFpsCounter = showFpsCounter,
            drivingControlMode = runCatching { DrivingControlMode.valueOf(drivingControlMode) }.getOrDefault(DrivingControlMode.JOYSTICK),
            ownedVehicles = owned,
            activeGarageVehicle = activeCar,
            upgrades = CarUpgrades(
                engineLv = engineLv.coerceIn(0, CarUpgrades.MAX_LEVEL),
                driftLv = driftLv.coerceIn(0, CarUpgrades.MAX_LEVEL),
                armorLv = armorLv.coerceIn(0, CarUpgrades.MAX_LEVEL),
                turboLv = turboLv.coerceIn(0, CarUpgrades.MAX_LEVEL),
            ),
            driftSmokeIndex = driftSmokeIndex.coerceIn(0, DriftSmokeColor.entries.lastIndex),
            ownedProperties = ownedPropertiesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
            claimedTurfs = claimedTurfsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
            bestSurvivalWave = bestSurvivalWave.coerceAtLeast(0),
            introSeen = introSeen,
        )
    }

    private fun GameSaveData.toEntity(): GameSaveEntity = GameSaveEntity(
        slotId = 0,
        cash = cash,
        completedMissionsCsv = completedMissions.sorted().joinToString(","),
        activeMissionIndex = activeMissionIndex,
        collectedCassettesCsv = collectedCassettes.sorted().joinToString(","),
        cameraMode = cameraMode.name,
        timeOfDay = timeOfDay.name,
        radioStation = radioStation.name,
        sfxEnabled = sfxEnabled,
        totalCashEarned = totalCashEarned,
        carColorIndex = carColorIndex,
        playerX = playerX,
        playerY = playerY,
        unlockedWeaponsCsv = unlockedWeapons.joinToString(",") { it.name },
        equippedWeapon = equippedWeapon.name,
        weaponAmmoCsv = weaponAmmo.entries.joinToString(",") { "${it.key.name}:${it.value}" },
        graphicsQuality = graphicsQuality.name,
        fpsTarget = fpsTarget.name,
        showFpsCounter = showFpsCounter,
        drivingControlMode = drivingControlMode.name,
        ownedVehiclesCsv = ownedVehicles.joinToString(",") { it.name },
        activeGarageVehicle = activeGarageVehicle.name,
        engineLv = upgrades.engineLv,
        driftLv = upgrades.driftLv,
        armorLv = upgrades.armorLv,
        turboLv = upgrades.turboLv,
        driftSmokeIndex = driftSmokeIndex,
        ownedPropertiesCsv = ownedProperties.sorted().joinToString(","),
        claimedTurfsCsv = claimedTurfs.sorted().joinToString(","),
        bestSurvivalWave = bestSurvivalWave,
        introSeen = introSeen,
        updatedAt = System.currentTimeMillis(),
    )
}
