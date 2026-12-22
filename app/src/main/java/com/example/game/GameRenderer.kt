package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import com.example.ui.theme.BoardwalkPlank
import com.example.ui.theme.BoardwalkWood
import com.example.ui.theme.GrassHighlight
import com.example.ui.theme.GrassSoft
import com.example.ui.theme.HarborConcrete
import com.example.ui.theme.HarborGrid
import com.example.ui.theme.LagoonMint
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanFoam
import com.example.ui.theme.OceanMid
import com.example.ui.theme.OceanShallow
import com.example.ui.theme.PlazaTile
import com.example.ui.theme.PlazaTileAlt
import com.example.ui.theme.RoadAsphalt
import com.example.ui.theme.RoadAsphaltLight
import com.example.ui.theme.RoadSidewalk
import com.example.ui.theme.RoadStripe
import com.example.ui.theme.SandWarm
import com.example.ui.theme.SandWet
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.SunsetPeach
import com.example.ui.theme.TwilightNight
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Dual-perspective (2D Top-Down & 2.5D Angled Retro Third-Person) soft pastel 80s pixel renderer.
 */
object GameRenderer {
    private val signPaint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val floatingTextPaint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        setShadowLayer(4f, 0f, 2f, 0xCC1F1633.toInt())
    }

    // Reusable paths & cached brushes eliminate per-frame heap allocations (critical for 1GB RAM)
    private val reusableBeamPath = Path()
    private val reusableArrowPath = Path()
    private val arrowStroke = Stroke(width = 3f)
    private val sunsetGradient = Brush.verticalGradient(
        colors = listOf(Color(0x2EFF7F96), Color(0x16FFC890), Color(0x142D1E47)),
    )
    private val twilightGradient = Brush.verticalGradient(
        colors = listOf(Color(0x45392759), Color(0x22FF7F96), Color(0x281F1633)),
    )
    private var cachedVignetteW = -1f
    private var cachedVignetteH = -1f
    private var cachedVignetteBrush: Brush? = null

    private const val KIND_BUILDING = 0
    private const val KIND_UMBRELLA = 1
    private const val KIND_LAMP = 2
    private const val KIND_CASSETTE = 3
    private const val KIND_CRATE = 4
    private const val KIND_DRONE = 5
    private const val KIND_PED = 6
    private const val KIND_VEHICLE = 7
    private const val KIND_PLAYER = 8
    private const val KIND_PALM = 9
    private const val KIND_EJECTED = 10
    private const val KIND_HOSTILE = 11

    private class DepthEntry(var kind: Int = 0, var sortY: Float = 0f, var index: Int = 0)
    private val depthPool = ArrayList<DepthEntry>(112)
    private val activeDrawables = ArrayList<DepthEntry>(112)
    private var depthPoolUsed = 0

    private fun obtainEntry(kind: Int, sortY: Float, index: Int): DepthEntry {
        val entry = if (depthPoolUsed < depthPool.size) {
            depthPool[depthPoolUsed]
        } else {
            DepthEntry().also { depthPool.add(it) }
        }
        depthPoolUsed++
        entry.kind = kind
        entry.sortY = sortY
        entry.index = index
        return entry
    }

    fun DrawScope.renderWorld(engine: GameEngine, frameTick: Long) {
        // Keep frameTick referenced to drive continuous recomposition/redraw
        val t = engine.worldTime + (frameTick and 0L).toFloat()
        val tilt = engine.cameraTilt // 0f = TOP_DOWN, 1f = ANGLED_3D
        val yScale = 1f - tilt * 0.24f // gentle foreshortening in 2.5D mode
        val extrudeScale = tilt * 1.0f // building/tree/car extrusion height multiplier

        val w = size.width
        val h = size.height
        val zoom = if (engine.player.vehicleId != null) 0.90f else 1.08f
        val shakeX = if (engine.cameraShake > 0f) (Random.nextFloat() - 0.5f) * engine.cameraShake * 2f else 0f
        val shakeY = if (engine.cameraShake > 0f) (Random.nextFloat() - 0.5f) * engine.cameraShake * 2f else 0f

        val camX = engine.cameraX + shakeX
        val camY = engine.cameraY + shakeY

        fun toScreen(wx: Float, wy: Float, wz: Float = 0f): Offset {
            val sx = (wx - camX) * zoom + w * 0.5f
            val sy = (wy - camY) * zoom * yScale - wz * extrudeScale * zoom + h * 0.52f
            return Offset(sx, sy)
        }

        val gfx = engine.graphicsQuality

        fun inView(wx: Float, wy: Float, margin: Float = gfx.cullMargin): Boolean {
            val sx = (wx - camX) * zoom + w * 0.5f
            val sy = (wy - camY) * zoom * yScale + h * 0.52f
            return sx > -margin && sx < w + margin && sy > -margin && sy < h + margin
        }

        // Background twilight sea base
        drawRect(OceanDeep)

        // 1. Ground Terrain & Coastline
        drawTerrainAndCoast(engine, gfx, t, zoom, yScale, ::toScreen)

        // 2. Wide 80s Coastal Road Grid
        drawRoads(zoom, yScale, ::toScreen)

        // 2a. Wet asphalt sheen & neon-reflecting rain puddles during 1986 rain
        if (engine.rainIntensity > 0.08f && gfx != GraphicsQuality.ULTRA_LOW) {
            drawRainPuddles(engine, gfx, t, zoom, yScale, ::toScreen)
        }

        // 2b. Persistent asphalt tire skid marks from drifting
        if (gfx.maxSkidMarks > 0) {
            drawSkidMarks(engine, zoom, ::toScreen)
        }

        // 3. Garage Floor Pad, Armory Pad, Side Race Rings & Mission Checkpoint Beacon
        drawWorldMarkers(engine, t, zoom, yScale, ::toScreen)

        // 3b. Police Roadblocks (3★ - 5★)
        if (engine.roadblocks.isNotEmpty()) {
            drawRoadblocks(engine, zoom, yScale, extrudeScale, ::toScreen)
        }

        // 4. Particles on ground (tire smoke, rings)
        drawGroundParticles(engine, zoom, yScale, ::toScreen)

        // 5. Zero-allocation depth-sorted entities using pooled DepthEntry slots
        activeDrawables.clear()
        depthPoolUsed = 0

        for (i in 0 until WorldMap.buildings.size) {
            val b = WorldMap.buildings[i]
            if (!inView(b.x + b.w * 0.5f, b.y + b.h * 0.5f, margin = maxOf(b.w, b.h) + gfx.cullMargin * 0.7f)) continue
            activeDrawables.add(obtainEntry(KIND_BUILDING, b.y + b.h, i))
        }

        if (gfx != GraphicsQuality.ULTRA_LOW) {
            for (i in 0 until WorldMap.beachProps.size) {
                val prop = WorldMap.beachProps[i]
                if (!inView(prop.x, prop.y, 90f)) continue
                activeDrawables.add(obtainEntry(KIND_UMBRELLA, prop.y, i))
            }
            for (i in 0 until WorldMap.streetLamps.size) {
                val lamp = WorldMap.streetLamps[i]
                if (!inView(lamp.x, lamp.y, gfx.cullMargin * 0.7f)) continue
                activeDrawables.add(obtainEntry(KIND_LAMP, lamp.y, i))
            }
        }

        for (i in 0 until engine.cassettes.size) {
            val c = engine.cassettes[i]
            if (c.collected || !inView(c.x, c.y, 95f)) continue
            activeDrawables.add(obtainEntry(KIND_CASSETTE, c.y, i))
        }

        for (i in 0 until engine.ammoCrates.size) {
            val crate = engine.ammoCrates[i]
            if (crate.cooldown > 0f || !inView(crate.x, crate.y, 95f)) continue
            activeDrawables.add(obtainEntry(KIND_CRATE, crate.y, i))
        }

        for (i in 0 until engine.drones.size) {
            val drone = engine.drones[i]
            if (drone.respawnTimer > 0f || !inView(drone.x, drone.y, 110f)) continue
            activeDrawables.add(obtainEntry(KIND_DRONE, drone.y, i))
        }

        val pedMargin = if (gfx == GraphicsQuality.ULTRA_LOW) 60f else 100f
        val pedLimit = engine.pedestrians.size.coerceAtMost(gfx.maxPedCount)
        for (i in 0 until pedLimit) {
            val ped = engine.pedestrians[i]
            if (!inView(ped.x, ped.y, pedMargin)) continue
            activeDrawables.add(obtainEntry(KIND_PED, ped.y, i))
        }

        for (i in 0 until engine.ejectedDrivers.size) {
            val ed = engine.ejectedDrivers[i]
            if (!inView(ed.x, ed.y, 100f)) continue
            activeDrawables.add(obtainEntry(KIND_EJECTED, ed.y, i))
        }

        for (i in 0 until engine.hostiles.size) {
            val h = engine.hostiles[i]
            if (!inView(h.x, h.y, 110f)) continue
            activeDrawables.add(obtainEntry(KIND_HOSTILE, h.y, i))
        }

        var trafficDrawn = 0
        for (i in 0 until engine.vehicles.size) {
            val v = engine.vehicles[i]
            if (v.isTraffic && !v.isPlayerControlled && !v.isPatrol && !v.isRivalTarget) {
                if (trafficDrawn >= gfx.maxTrafficCount) continue
                trafficDrawn++
            }
            if (!inView(v.x, v.y, 140f)) continue
            activeDrawables.add(obtainEntry(KIND_VEHICLE, v.y + 10f, i))
        }

        if (engine.player.vehicleId == null) {
            activeDrawables.add(obtainEntry(KIND_PLAYER, engine.player.y + 4f, 0))
        }

        for (i in 0 until WorldMap.palms.size) {
            val palm = WorldMap.palms[i]
            if (!inView(palm.x, palm.y, gfx.cullMargin)) continue
            activeDrawables.add(obtainEntry(KIND_PALM, palm.y + 12f, i))
        }

        // In-place insertion sort is nearly O(n) for small frame-coherent depth lists with zero allocations
        for (i in 1 until activeDrawables.size) {
            val key = activeDrawables[i]
            var j = i - 1
            while (j >= 0 && activeDrawables[j].sortY > key.sortY) {
                activeDrawables[j + 1] = activeDrawables[j]
                j--
            }
            activeDrawables[j + 1] = key
        }

        for (i in 0 until activeDrawables.size) {
            val entry = activeDrawables[i]
            when (entry.kind) {
                KIND_BUILDING -> drawBuilding(WorldMap.buildings[entry.index], engine.timeOfDay, gfx, t, zoom, yScale, extrudeScale, ::toScreen)
                KIND_UMBRELLA -> drawBeachUmbrella(WorldMap.beachProps[entry.index], zoom, extrudeScale, ::toScreen)
                KIND_LAMP -> drawStreetLamp(WorldMap.streetLamps[entry.index], engine.timeOfDay, gfx, zoom, extrudeScale, ::toScreen)
                KIND_CASSETTE -> drawCassettePickup(engine.cassettes[entry.index], t, zoom, extrudeScale, ::toScreen)
                KIND_CRATE -> drawAmmoCrate(engine.ammoCrates[entry.index], t, zoom, extrudeScale, ::toScreen)
                KIND_DRONE -> drawDrone(engine.drones[entry.index], t, zoom, extrudeScale, ::toScreen)
                KIND_PED -> drawPedestrian(engine.pedestrians[entry.index], zoom, extrudeScale, ::toScreen)
                KIND_EJECTED -> {
                    val ed = engine.ejectedDrivers.getOrNull(entry.index)
                    if (ed != null) drawEjectedDriver(ed, zoom, extrudeScale, ::toScreen)
                }
                KIND_HOSTILE -> {
                    val he = engine.hostiles.getOrNull(entry.index)
                    if (he != null) drawHostile(he, t, zoom, extrudeScale, ::toScreen)
                }
                KIND_VEHICLE -> {
                    val v = engine.vehicles.getOrNull(entry.index)
                    if (v != null) drawVehicle(v, engine.timeOfDay, gfx, t, zoom, yScale, extrudeScale, ::toScreen)
                }
                KIND_PLAYER -> drawPlayer(engine.player, zoom, extrudeScale, ::toScreen)
                KIND_PALM -> drawPalmTree(WorldMap.palms[entry.index], t, zoom, extrudeScale, ::toScreen)
            }
        }

        // 5b. Glowing retro weapon projectiles & sonic orbs
        drawProjectiles(engine, zoom, extrudeScale, ::toScreen)

        // 5c. Target auto-aim lock-on indicator
        engine.currentTargetLock?.let { lock ->
            drawTargetLockReticle(lock, t, zoom, extrudeScale, ::toScreen)
        }

        // 5d. Overhead Police Helicopter & sweeping spotlight at 4-5 stars
        if (engine.chopper.active) {
            drawChopper(engine.chopper, zoom, yScale, extrudeScale, ::toScreen)
        }

        // 6. Floating reward/hit texts
        drawFloatingTexts(engine, zoom, extrudeScale, ::toScreen)

        // 7. Time-of-day atmospheric grading & gentle 80s sunset glow
        drawAtmosphereOverlay(engine.timeOfDay, gfx, engine.player.hurtFlash, engine.lightningFlash, w, h)

        // 7b. Angled 1986 neon rain streaks
        if (engine.rainIntensity > 0.08f) {
            drawRainStreaks(engine.rainIntensity, gfx, t, w, h)
        }

        // 8. Soft retro scanlines & subtle vignette
        if (gfx.drawScanlines || gfx.drawVignette) {
            drawRetroScanlinesAndVignette(gfx, w, h)
        }

        // 9. Off-screen objective directional chevron arrow
        drawObjectiveArrow(engine, w, h, zoom, yScale, camX, camY, t)
    }

    private fun DrawScope.drawTerrainAndCoast(
        engine: GameEngine,
        gfx: GraphicsQuality,
        t: Float,
        zoom: Float,
        yScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val sx = zoom
        val sy = zoom * yScale

        // Lush coastal meadow base (east of beach)
        val grassTL = toScreen(WorldMap.BEACH_EDGE_X, 0f, 0f)
        drawRect(
            color = GrassSoft,
            topLeft = grassTL,
            size = Size((WorldMap.WORLD_WIDTH - WorldMap.BEACH_EDGE_X) * sx, WorldMap.WORLD_HEIGHT * sy),
        )

        // Subtle pixel grass stripes in Sunset Hills & Palm Blvd (skipped on low/ultra-low)
        if (gfx.drawGrassTiles) {
            val tileStep = 140f
            var gy = 400f
            while (gy < WorldMap.WORLD_HEIGHT) {
                var gx = WorldMap.BEACH_EDGE_X + 20f
                while (gx < WorldMap.WORLD_WIDTH) {
                    if (((gx / tileStep).toInt() + (gy / tileStep).toInt()) % 2 == 0) {
                        val p = toScreen(gx, gy, 0f)
                        drawRect(
                            color = GrassHighlight.copy(alpha = 0.25f),
                            topLeft = p,
                            size = Size(tileStep * sx, tileStep * sy),
                        )
                    }
                    gx += tileStep
                }
                gy += tileStep
            }
        }

        // Old Town warm plaza district
        val plazaTL = toScreen(1640f, 1480f, 0f)
        drawRect(
            color = PlazaTile,
            topLeft = plazaTL,
            size = Size(640f * sx, 580f * sy),
        )
        drawRect(
            color = PlazaTileAlt.copy(alpha = 0.35f),
            topLeft = toScreen(1660f, 1500f, 0f),
            size = Size(600f * sx, 540f * sy),
            style = Stroke(width = 4f * zoom),
        )

        // Silver Harbor concrete docklands
        val harborTL = toScreen(2440f, 1480f, 0f)
        drawRect(
            color = HarborConcrete,
            topLeft = harborTL,
            size = Size(560f * sx, 1300f * sy),
        )
        var hx = 2480f
        while (hx < 2960f) {
            drawLine(
                color = HarborGrid.copy(alpha = 0.45f),
                start = toScreen(hx, 1480f, 0f),
                end = toScreen(hx, 2780f, 0f),
                strokeWidth = 2f * zoom,
            )
            hx += 90f
        }

        // Shallow turquoise ocean & animated pixel foam waves
        val shallowTL = toScreen(WorldMap.OCEAN_EDGE_X - 110f, 0f, 0f)
        drawRect(
            color = OceanMid,
            topLeft = shallowTL,
            size = Size(160f * sx, WorldMap.WORLD_HEIGHT * sy),
        )
        val shoreTL = toScreen(WorldMap.OCEAN_EDGE_X - 42f, 0f, 0f)
        drawRect(
            color = OceanShallow,
            topLeft = shoreTL,
            size = Size(68f * sx, WorldMap.WORLD_HEIGHT * sy),
        )

        // Animated gentle foam lines along Coral Beach
        val waveShift = sin(t * 2.1f) * 14f
        var wy = 180f
        while (wy < WorldMap.WORLD_HEIGHT) {
            val offset = sin(wy * 0.015f + t * 1.9f) * 10f
            drawLine(
                color = OceanFoam.copy(alpha = 0.78f),
                start = toScreen(WorldMap.OCEAN_EDGE_X - 8f + offset + waveShift * 0.3f, wy, 0f),
                end = toScreen(WorldMap.OCEAN_EDGE_X - 2f - offset * 0.5f, wy + 72f, 0f),
                strokeWidth = 6f * zoom,
            )
            if (gfx.drawOceanShimmer) {
                // Sparkling ocean sun-glints
                val glintX = 110f + ((wy.toInt() * 37) % 160).toFloat()
                val alpha = 0.25f + 0.35f * ((sin(t * 2.8f + wy * 0.03f) + 1f) * 0.5f)
                val shimmerColor = if (engine.timeOfDay == TimeOfDay.SUNSET) SunsetPeach else OceanFoam
                drawRect(
                    color = shimmerColor.copy(alpha = alpha),
                    topLeft = toScreen(glintX, wy + 25f, 0f),
                    size = Size(24f * sx, 6f * sy),
                )
            }
            wy += 120f
        }

        // Golden wet sand & warm dry sand strip
        drawRect(
            color = SandWet,
            topLeft = toScreen(WorldMap.OCEAN_EDGE_X, 0f, 0f),
            size = Size(48f * sx, WorldMap.WORLD_HEIGHT * sy),
        )
        drawRect(
            color = SandWarm,
            topLeft = toScreen(WorldMap.OCEAN_EDGE_X + 38f, 0f, 0f),
            size = Size((WorldMap.BEACH_EDGE_X - WorldMap.OCEAN_EDGE_X - 38f) * sx, WorldMap.WORLD_HEIGHT * sy),
        )

        // Coastal Wooden Boardwalk Pier
        val pier = WorldMap.pierRect
        val pierTL = toScreen(pier.x, pier.y, 0f)
        drawRect(
            color = Color(0x551F1633),
            topLeft = toScreen(pier.x + 8f, pier.y + 12f, 0f),
            size = Size(pier.w * sx, pier.h * sy),
        )
        drawRect(
            color = BoardwalkWood,
            topLeft = pierTL,
            size = Size(pier.w * sx, pier.h * sy),
        )
        var px = pier.x + 18f
        while (px < pier.x + pier.w) {
            drawLine(
                color = BoardwalkPlank,
                start = toScreen(px, pier.y, 0f),
                end = toScreen(px, pier.y + pier.h, 0f),
                strokeWidth = 3f * zoom,
            )
            px += 22f
        }
        // Pier edge rail highlights
        drawLine(
            color = SunsetGold.copy(alpha = 0.7f),
            start = toScreen(pier.x, pier.y + 6f, 0f),
            end = toScreen(pier.x + pier.w, pier.y + 6f, 0f),
            strokeWidth = 4f * zoom,
        )
        drawLine(
            color = SunsetGold.copy(alpha = 0.7f),
            start = toScreen(pier.x, pier.y + pier.h - 6f, 0f),
            end = toScreen(pier.x + pier.w, pier.y + pier.h - 6f, 0f),
            strokeWidth = 4f * zoom,
        )
    }

    private fun DrawScope.drawRoads(
        zoom: Float,
        yScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val sx = zoom
        val sy = zoom * yScale
        // 1. Sidewalk border pass
        for (r in WorldMap.roads) {
            drawRect(
                color = RoadSidewalk,
                topLeft = toScreen(r.x - 16f, r.y - 16f, 0f),
                size = Size((r.w + 32f) * sx, (r.h + 32f) * sy),
            )
        }
        // 2. Asphalt surface pass
        for (r in WorldMap.roads) {
            drawRect(
                color = RoadAsphalt,
                topLeft = toScreen(r.x, r.y, 0f),
                size = Size(r.w * sx, r.h * sy),
            )
            drawRect(
                color = RoadAsphaltLight.copy(alpha = 0.35f),
                topLeft = toScreen(r.x + 8f, r.y + 8f, 0f),
                size = Size((r.w - 16f).coerceAtLeast(0f) * sx, (r.h - 16f).coerceAtLeast(0f) * sy),
            )
        }
        // 3. Soft golden dashed centerlines
        for (r in WorldMap.roads) {
            if (r.horizontal) {
                var x = r.x + 28f
                val cy = r.y + r.h * 0.5f - 3f
                while (x < r.x + r.w - 40f) {
                    drawRect(
                        color = RoadStripe.copy(alpha = 0.78f),
                        topLeft = toScreen(x, cy, 0f),
                        size = Size(34f * sx, 6f * sy),
                    )
                    x += 66f
                }
            } else {
                var y = r.y + 28f
                val cx = r.x + r.w * 0.5f - 3f
                while (y < r.y + r.h - 40f) {
                    drawRect(
                        color = RoadStripe.copy(alpha = 0.78f),
                        topLeft = toScreen(cx, y, 0f),
                        size = Size(6f * sx, 34f * sy),
                    )
                    y += 66f
                }
            }
        }
    }

    private fun DrawScope.drawWorldMarkers(
        engine: GameEngine,
        t: Float,
        zoom: Float,
        yScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        // Neon Garage service pad
        val g = WorldMap.garage
        val gCenter = toScreen(g.x, g.y, 0f)
        val gPulse = 0.75f + 0.25f * sin(t * 3.5f)
        drawOval(
            color = LagoonMint.copy(alpha = 0.22f * gPulse),
            topLeft = Offset(gCenter.x - 86f * zoom, gCenter.y - 68f * zoom * yScale),
            size = Size(172f * zoom, 136f * zoom * yScale),
        )
        drawOval(
            color = LagoonMint.copy(alpha = 0.85f),
            topLeft = Offset(gCenter.x - 74f * zoom, gCenter.y - 58f * zoom * yScale),
            size = Size(148f * zoom, 116f * zoom * yScale),
            style = Stroke(width = 4f * zoom),
        )

        // Retro Armory weapon shop pad
        val a = WorldMap.armory
        val aCenter = toScreen(a.x, a.y, 0f)
        val aPulse = 0.72f + 0.28f * sin(t * 4.2f)
        drawOval(
            color = Color(0xFFC09BFF).copy(alpha = 0.22f * aPulse),
            topLeft = Offset(aCenter.x - 66f * zoom, aCenter.y - 52f * zoom * yScale),
            size = Size(132f * zoom, 104f * zoom * yScale),
        )
        drawOval(
            color = SunsetCoral.copy(alpha = 0.85f),
            topLeft = Offset(aCenter.x - 56f * zoom, aCenter.y - 44f * zoom * yScale),
            size = Size(112f * zoom, 88f * zoom * yScale),
            style = Stroke(width = 3.5f * zoom),
        )

        // Side race boost rings
        for (ring in engine.sideRings) {
            if (ring.cooldown > 0f) continue
            val p = toScreen(ring.x, ring.y, 0f)
            val pulse = 1f + 0.12f * sin(t * 4.5f + ring.id)
            drawOval(
                color = LagoonMint.copy(alpha = 0.2f),
                topLeft = Offset(p.x - 46f * pulse * zoom, p.y - 46f * pulse * zoom * yScale),
                size = Size(92f * pulse * zoom, 92f * pulse * zoom * yScale),
            )
            drawOval(
                color = SunsetGold,
                topLeft = Offset(p.x - 36f * pulse * zoom, p.y - 36f * pulse * zoom * yScale),
                size = Size(72f * pulse * zoom, 72f * pulse * zoom * yScale),
                style = Stroke(width = 4f * zoom),
            )
        }

        // Turf zone subtle tint overlays
        for (zone in WorldMap.turfZones) {
            val claimed = zone.id in engine.claimedTurfs
            val zoneColor = if (claimed) Color(0x166CE0CE) else Color(0x14FF5E7E)
            val borderColor = if (claimed) Color(0x556CE0CE) else Color(0x44FF5E7E)
            val tl = toScreen(zone.x, zone.y, 0f)
            val sz = Size(zone.w * zoom, zone.h * zoom * yScale)
            drawRect(zoneColor, tl, sz)
            drawRect(borderColor, tl, sz, style = Stroke(width = 3f * zoom))
        }

        // Buyable Real Estate landmark pads
        for (prop in WorldMap.properties) {
            val owned = prop.id in engine.ownedProperties
            val pc = toScreen(prop.x, prop.y, 0f)
            val col = if (owned) LagoonMint else prop.color
            val pulse = 0.72f + 0.28f * sin(t * 3.1f + prop.x * 0.01f)
            drawOval(
                color = col.copy(alpha = (if (owned) 0.26f else 0.16f) * pulse),
                topLeft = Offset(pc.x - 52f * zoom, pc.y - 42f * zoom * yScale),
                size = Size(104f * zoom, 84f * zoom * yScale),
            )
            drawOval(
                color = col.copy(alpha = 0.85f),
                topLeft = Offset(pc.x - 40f * zoom, pc.y - 32f * zoom * yScale),
                size = Size(80f * zoom, 64f * zoom * yScale),
                style = Stroke(width = 3.5f * zoom),
            )
            signPaint.textSize = (10f * zoom).coerceAtLeast(8f)
            signPaint.color = if (owned) 0xFF6CE0CE.toInt() else 0xFFFFE09E.toInt()
            drawContext.canvas.nativeCanvas.drawText(if (owned) "★ ${prop.name}" else "$${prop.price}", pc.x, pc.y + 4f * zoom, signPaint)
        }

        // Hospital drop-off cross pad
        val hosp = toScreen(WorldMap.HOSPITAL_X, WorldMap.HOSPITAL_Y, 0f)
        drawOval(
            color = Color(0x28FF7F96),
            topLeft = Offset(hosp.x - 54f * zoom, hosp.y - 44f * zoom * yScale),
            size = Size(108f * zoom, 88f * zoom * yScale),
        )
        drawRect(Color(0xFFFFF5EA), Offset(hosp.x - 6f * zoom, hosp.y - 18f * zoom * yScale), Size(12f * zoom, 36f * zoom * yScale))
        drawRect(Color(0xFFFF5E7E), Offset(hosp.x - 18f * zoom, hosp.y - 6f * zoom * yScale), Size(36f * zoom, 12f * zoom * yScale))

        // Night Survival Arena ring at Silver Harbor
        val arena = toScreen(WorldMap.SURVIVAL_ARENA_X, WorldMap.SURVIVAL_ARENA_Y, 0f)
        val arenaColor = if (engine.activeSurvival != null) SunsetCoral else Color(0xFFC09BFF)
        val aRingPulse = 0.85f + 0.15f * sin(t * 4.5f)
        drawOval(
            color = arenaColor.copy(alpha = 0.18f * aRingPulse),
            topLeft = Offset(arena.x - 130f * zoom, arena.y - 104f * zoom * yScale),
            size = Size(260f * zoom, 208f * zoom * yScale),
        )
        drawOval(
            color = arenaColor.copy(alpha = 0.78f),
            topLeft = Offset(arena.x - 122f * zoom, arena.y - 98f * zoom * yScale),
            size = Size(244f * zoom, 196f * zoom * yScale),
            style = Stroke(width = 4f * zoom),
        )

        // Active mission checkpoint, delivery, or GPS pin beacon
        val target = engine.getCurrentObjectiveTarget()
        if (target != null) {
            val p = toScreen(target.first, target.second, 0f)
            val pulse = 0.85f + 0.22f * sin(t * 5.2f)
            val isGps = engine.gpsPinX != null && engine.gpsPinY != null
            val isDelivery = engine.activeContract?.type == SideContractType.DELIVERY_CONTRACT ||
                engine.activeContract?.type == SideContractType.PARAMEDIC_CONTRACT
            val color = when {
                isGps -> Color(0xFF9BF6FF)
                isDelivery -> LagoonMint
                engine.activeMission?.type == MissionType.INTERCEPT_RIVAL -> SunsetCoral
                else -> SunsetGold
            }
            drawOval(
                color = color.copy(alpha = 0.24f),
                topLeft = Offset(p.x - 76f * pulse * zoom, p.y - 76f * pulse * zoom * yScale),
                size = Size(152f * pulse * zoom, 152f * pulse * zoom * yScale),
            )
            drawOval(
                color = color,
                topLeft = Offset(p.x - 52f * pulse * zoom, p.y - 52f * pulse * zoom * yScale),
                size = Size(104f * pulse * zoom, 104f * pulse * zoom * yScale),
                style = Stroke(width = 5f * zoom),
            )
            if (isGps) {
                signPaint.textSize = (12f * zoom).coerceAtLeast(10f)
                signPaint.color = 0xFF9BF6FF.toInt()
                drawContext.canvas.nativeCanvas.drawText("GPS", p.x, p.y - 42f * zoom, signPaint)
            }
            // Vertical soft beacon beam in 2.5D mode
            if (engine.cameraTilt > 0.1f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, color.copy(alpha = 0.34f * engine.cameraTilt)),
                        startY = p.y - 180f * zoom,
                        endY = p.y,
                    ),
                    topLeft = Offset(p.x - 24f * zoom, p.y - 180f * zoom),
                    size = Size(48f * zoom, 180f * zoom),
                )
            }
        }
    }

    private fun DrawScope.drawRoadblocks(
        engine: GameEngine,
        zoom: Float,
        yScale: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val sx = zoom
        val sy = zoom * yScale
        for (rb in engine.roadblocks) {
            val w = if (rb.horizontal) rb.halfLength * 2f else 20f
            val h = if (rb.horizontal) 20f else rb.halfLength * 2f
            val topLeft = toScreen(rb.x - w * 0.5f, rb.y - h * 0.5f, 10f * extrudeScale)
            val baseTL = toScreen(rb.x - w * 0.5f, rb.y - h * 0.5f, 0f)

            // Contact shadow
            drawRect(
                color = Color(0x4A1B122E),
                topLeft = Offset(baseTL.x + 5f * zoom, baseTL.y + 6f * zoom),
                size = Size(w * sx, h * sy),
            )
            // Barricade body
            drawRoundRect(
                color = Color(0xFFFFF5EA),
                topLeft = topLeft,
                size = Size(w * sx, h * sy),
                cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
            )
            // Diagonal-look alternating coral warning stripes
            if (rb.horizontal) {
                var offset = -rb.halfLength + 10f
                var stripeIdx = 0
                while (offset < rb.halfLength - 12f) {
                    if (stripeIdx % 2 == 0) {
                        drawRect(
                            color = SunsetCoral,
                            topLeft = toScreen(rb.x + offset, rb.y - h * 0.45f, 10f * extrudeScale),
                            size = Size(16f * sx, (h * 0.9f) * sy),
                        )
                    }
                    offset += 18f
                    stripeIdx++
                }
            } else {
                var offset = -rb.halfLength + 10f
                var stripeIdx = 0
                while (offset < rb.halfLength - 12f) {
                    if (stripeIdx % 2 == 0) {
                        drawRect(
                            color = SunsetCoral,
                            topLeft = toScreen(rb.x - w * 0.45f, rb.y + offset, 10f * extrudeScale),
                            size = Size((w * 0.9f) * sx, 16f * sy),
                        )
                    }
                    offset += 18f
                    stripeIdx++
                }
            }
            // Alternating red & blue police beacon lights on both ends
            val redOn = sin(rb.flashPhase) > 0f
            val leftColor = if (redOn) Color(0xFFFF4D6D) else Color(0xFF4CC9F0)
            val rightColor = if (!redOn) Color(0xFFFF4D6D) else Color(0xFF4CC9F0)
            val p1 = if (rb.horizontal) {
                toScreen(rb.x - rb.halfLength + 12f, rb.y, 16f * extrudeScale)
            } else {
                toScreen(rb.x, rb.y - rb.halfLength + 12f, 16f * extrudeScale)
            }
            val p2 = if (rb.horizontal) {
                toScreen(rb.x + rb.halfLength - 12f, rb.y, 16f * extrudeScale)
            } else {
                toScreen(rb.x, rb.y + rb.halfLength - 12f, 16f * extrudeScale)
            }
            drawCircle(leftColor.copy(alpha = 0.32f), radius = 16f * zoom, center = p1)
            drawCircle(leftColor, radius = 5.5f * zoom, center = p1)
            drawCircle(rightColor.copy(alpha = 0.32f), radius = 16f * zoom, center = p2)
            drawCircle(rightColor, radius = 5.5f * zoom, center = p2)
        }
    }

    private fun DrawScope.drawGroundParticles(
        engine: GameEngine,
        zoom: Float,
        yScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        for (p in engine.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val s = toScreen(p.x, p.y, p.z)
            if (p.isRing) {
                drawOval(
                    color = p.color.copy(alpha = alpha * 0.8f),
                    topLeft = Offset(s.x - p.size * zoom, s.y - p.size * zoom * yScale),
                    size = Size(p.size * 2f * zoom, p.size * 2f * zoom * yScale),
                    style = Stroke(width = 5f * zoom * alpha + 2f),
                )
            } else {
                drawRect(
                    color = p.color.copy(alpha = alpha * 0.85f),
                    topLeft = Offset(s.x - p.size * 0.5f * zoom, s.y - p.size * 0.5f * zoom),
                    size = Size(p.size * zoom, p.size * zoom),
                )
            }
        }
    }

    private fun DrawScope.drawBuilding(
        b: Building,
        timeOfDay: TimeOfDay,
        gfx: GraphicsQuality,
        t: Float,
        zoom: Float,
        yScale: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val sx = zoom
        val sy = zoom * yScale
        val roofZ = b.height

        // Ground contact shadow
        if (gfx.drawShadows) {
            drawRect(
                color = Color(0x4A1B122E),
                topLeft = toScreen(b.x + 18f, b.y + 18f, 0f),
                size = Size(b.w * sx, b.h * sy),
            )
        }

        val frontTopLeft = toScreen(b.x, b.y + b.h, roofZ)
        val frontBottomLeft = toScreen(b.x, b.y + b.h, 0f)
        val wallPixelH = (frontBottomLeft.y - frontTopLeft.y).coerceAtLeast(0f)

        // Extruded front south facade (visible in 2.5D mode)
        if (wallPixelH > 1f) {
            drawRect(
                color = b.wallColor,
                topLeft = frontTopLeft,
                size = Size(b.w * sx, wallPixelH),
            )
            // Art Deco trim horizontal band
            drawRect(
                color = b.trimColor,
                topLeft = Offset(frontTopLeft.x, frontTopLeft.y + wallPixelH * 0.14f),
                size = Size(b.w * sx, (wallPixelH * 0.1f).coerceAtLeast(3f)),
            )
            // Soft pixel windows on facade
            if (gfx.drawWindows) {
                val winCols = (b.w / 34f).toInt().coerceAtLeast(2)
                val winRows = (b.height / 28f).toInt().coerceAtLeast(1)
                val isLit = timeOfDay == TimeOfDay.TWILIGHT || timeOfDay == TimeOfDay.NIGHT || timeOfDay == TimeOfDay.NIGHT_RAIN || timeOfDay == TimeOfDay.SUNSET
                val winColor = when (timeOfDay) {
                    TimeOfDay.NIGHT_RAIN -> if ((b.x.toInt() + b.y.toInt()) % 2 == 0) Color(0xFFFF7F96).copy(alpha = 0.88f) else LagoonMint.copy(alpha = 0.88f)
                    else -> if (isLit) SunsetGold.copy(alpha = 0.85f) else Color(0xFF4F5D78).copy(alpha = 0.65f)
                }
                val padX = b.w * sx / (winCols + 1f)
                val padY = wallPixelH / (winRows + 1.4f)
                for (r in 0 until winRows) {
                    for (c in 0 until winCols) {
                        val wx = frontTopLeft.x + padX * (c + 1f) - 6f * zoom
                        val wy = frontTopLeft.y + wallPixelH * 0.28f + padY * r
                        if (wy + 8f * zoom < frontBottomLeft.y - 4f * zoom) {
                            drawRect(
                                color = winColor,
                                topLeft = Offset(wx, wy),
                                size = Size(12f * zoom, (10f * zoom).coerceAtMost(wallPixelH * 0.26f)),
                            )
                        }
                    }
                }
            }
            // Striped awning
            b.awningColor?.let { awning ->
                drawRect(
                    color = awning,
                    topLeft = Offset(frontTopLeft.x + 8f * zoom, frontBottomLeft.y - 10f * zoom),
                    size = Size((b.w - 16f) * sx, 9f * zoom),
                )
            }
        }

        // Building roof
        val roofTL = toScreen(b.x, b.y, roofZ)
        drawRect(
            color = b.roofColor,
            topLeft = roofTL,
            size = Size(b.w * sx, b.h * sy),
        )
        // Roof parapet outline
        drawRect(
            color = b.trimColor,
            topLeft = roofTL,
            size = Size(b.w * sx, b.h * sy),
            style = Stroke(width = 4f * zoom),
        )
        // Rooftop pool detail for villas & hotels
        if (b.hasPool) {
            val poolTL = toScreen(b.x + 28f, b.y + 32f, roofZ)
            drawRect(
                color = OceanShallow,
                topLeft = poolTL,
                size = Size((b.w * 0.48f) * sx, (b.h * 0.38f) * sy),
            )
            drawRect(
                color = OceanFoam.copy(alpha = 0.6f),
                topLeft = Offset(poolTL.x + 6f * zoom, poolTL.y + 6f * zoom),
                size = Size((b.w * 0.18f) * sx, 4f * sy),
            )
        }
        // Radio tower spire for FM HQ finale landmark
        if (b.style == BuildingStyle.RADIO_TOWER) {
            val towerBase = toScreen(b.x + b.w * 0.5f, b.y + b.h * 0.5f, roofZ)
            val towerTop = Offset(towerBase.x, towerBase.y - 95f * extrudeScale * zoom - 20f * zoom)
            drawLine(Color(0xFFFFF5EA), Offset(towerBase.x - 16f * zoom, towerBase.y), towerTop, strokeWidth = 5f * zoom)
            drawLine(Color(0xFFFFF5EA), Offset(towerBase.x + 16f * zoom, towerBase.y), towerTop, strokeWidth = 5f * zoom)
            val blink = if (sin(t * 7f) > 0f) SunsetCoral else SunsetGold
            drawCircle(blink.copy(alpha = 0.45f), radius = 16f * zoom, center = towerTop)
            drawCircle(blink, radius = 7f * zoom, center = towerTop)
        }
        // Neon rooftop sign
        b.signText?.let { text ->
            val signCenter = toScreen(b.x + b.w * 0.5f, b.y + b.h * 0.62f, roofZ)
            signPaint.textSize = (13.5f * zoom).coerceAtLeast(10f)
            signPaint.color = android.graphics.Color.argb(
                235,
                (b.signColor.red * 255).toInt(),
                (b.signColor.green * 255).toInt(),
                (b.signColor.blue * 255).toInt(),
            )
            drawContext.canvas.nativeCanvas.drawText(text, signCenter.x, signCenter.y, signPaint)
        }
    }

    private fun DrawScope.drawPalmTree(
        palm: PalmTree,
        t: Float,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(palm.x, palm.y, 0f)
        val sway = sin(t * 1.9f + palm.swayOffset) * 5f * zoom
        val top = toScreen(palm.x + 4f, palm.y, palm.height * palm.scale)
        val canopy = Offset(top.x + sway, top.y)

        // Soft palm ground shadow
        drawOval(
            color = Color(0x381B122E),
            topLeft = Offset(base.x - 18f * zoom, base.y - 10f * zoom),
            size = Size(54f * zoom, 28f * zoom),
        )

        // Trunk (visible especially in 2.5D angled view)
        if (extrudeScale > 0.08f) {
            drawLine(
                color = Color(0xFF9C6E52),
                start = base,
                end = canopy,
                strokeWidth = 9f * zoom * palm.scale,
            )
            drawLine(
                color = Color(0xFFC2906C),
                start = Offset(base.x - 2f * zoom, base.y),
                end = Offset(canopy.x - 2f * zoom, canopy.y),
                strokeWidth = 3f * zoom * palm.scale,
            )
        }

        // Swaying pastel retro palm fronds
        val frondCount = 6
        val frondLen = 30f * zoom * palm.scale
        for (i in 0 until frondCount) {
            val a = (i * (2f * PI.toFloat() / frondCount)) + sin(t * 1.4f + palm.swayOffset + i) * 0.08f
            val tip = Offset(canopy.x + cos(a) * frondLen, canopy.y + sin(a) * frondLen * 0.78f)
            val frondColor = if (i % 2 == 0) Color(0xFF5FB892) else Color(0xFF7FD6AA)
            drawLine(frondColor, canopy, tip, strokeWidth = 9f * zoom * palm.scale)
            drawCircle(frondColor, radius = 4.5f * zoom, center = tip)
        }
        drawCircle(Color(0xFF8C5A3E), radius = 5.5f * zoom, center = canopy)
    }

    private fun DrawScope.drawBeachUmbrella(
        prop: BeachProp,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(prop.x, prop.y, 0f)
        val top = toScreen(prop.x, prop.y, 20f * extrudeScale)
        drawCircle(Color(0x331B122E), radius = 20f * zoom, center = Offset(base.x + 6f * zoom, base.y + 5f * zoom))
        drawLine(Color(0xFFFFF5EA), base, top, strokeWidth = 3f * zoom)
        drawCircle(prop.color, radius = 20f * zoom, center = top)
        drawCircle(Color(0xFFFFF5EA), radius = 12f * zoom, center = top, style = Stroke(width = 3f * zoom))
    }

    private fun DrawScope.drawStreetLamp(
        lamp: StreetLamp,
        timeOfDay: TimeOfDay,
        gfx: GraphicsQuality,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(lamp.x, lamp.y, 0f)
        val top = toScreen(lamp.x, lamp.y, 38f * extrudeScale)
        if (extrudeScale > 0.1f) {
            drawLine(Color(0xFF4B4261), base, top, strokeWidth = 4f * zoom)
        }
        val glowActive = timeOfDay != TimeOfDay.DAY
        if (glowActive) {
            val haloColor = if (timeOfDay == TimeOfDay.SUNSET) SunsetPeach else SunsetGold
            if (gfx.drawLampGlow) {
                drawCircle(haloColor.copy(alpha = 0.22f), radius = 34f * zoom, center = top)
            }
            drawCircle(haloColor.copy(alpha = 0.9f), radius = 5.5f * zoom, center = top)
        } else {
            drawCircle(Color(0xFFFFF5EA), radius = 4f * zoom, center = top)
        }
    }

    private fun DrawScope.drawCassettePickup(
        c: CassettePickup,
        t: Float,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val bob = sin(t * 4f + c.id) * 6f
        val base = toScreen(c.x, c.y, 0f)
        val center = toScreen(c.x, c.y, 16f * extrudeScale + 8f + bob)
        drawCircle(SunsetGold.copy(alpha = 0.26f), radius = 24f * zoom, center = center)
        drawOval(
            color = Color(0x441B122E),
            topLeft = Offset(base.x - 12f * zoom, base.y - 6f * zoom),
            size = Size(24f * zoom, 12f * zoom),
        )
        // Retro pixel cassette body
        drawRoundRect(
            color = SunsetCoral,
            topLeft = Offset(center.x - 13f * zoom, center.y - 9f * zoom),
            size = Size(26f * zoom, 18f * zoom),
            cornerRadius = CornerRadius(3f * zoom, 3f * zoom),
        )
        drawRect(
            color = SunsetGold,
            topLeft = Offset(center.x - 10f * zoom, center.y - 6f * zoom),
            size = Size(20f * zoom, 7f * zoom),
        )
        drawCircle(TwilightNight, radius = 2.6f * zoom, center = Offset(center.x - 5f * zoom, center.y + 3f * zoom))
        drawCircle(TwilightNight, radius = 2.6f * zoom, center = Offset(center.x + 5f * zoom, center.y + 3f * zoom))
    }

    private fun DrawScope.drawVehicle(
        v: VehicleEntity,
        timeOfDay: TimeOfDay,
        gfx: GraphicsQuality,
        t: Float,
        zoom: Float,
        yScale: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(v.x, v.y, 0f)
        val roof = toScreen(v.x, v.y, v.type.height * 0.65f * extrudeScale)
        val angleDeg = Math.toDegrees(v.angle.toDouble()).toFloat()
        val len = v.type.length * zoom
        val wid = v.type.width * zoom

        // Ground shadow
        if (gfx.drawShadows) {
            rotate(degrees = angleDeg, pivot = Offset(base.x + 6f * zoom, base.y + 8f * zoom)) {
                drawRoundRect(
                    color = Color(0x521B122E),
                    topLeft = Offset(base.x - len * 0.5f, base.y - wid * 0.5f * yScale + 4f * zoom),
                    size = Size(len, wid * yScale),
                    cornerRadius = CornerRadius(8f * zoom, 8f * zoom),
                )
            }
        }

        // Headlight beams in Sunset/Twilight/Night
        if (gfx.drawHeadlights && timeOfDay != TimeOfDay.DAY) {
            rotate(degrees = angleDeg, pivot = base) {
                reusableBeamPath.reset()
                reusableBeamPath.moveTo(base.x + len * 0.45f, base.y - wid * 0.35f)
                reusableBeamPath.lineTo(base.x + len * 1.9f, base.y - wid * 0.9f)
                reusableBeamPath.lineTo(base.x + len * 1.9f, base.y + wid * 0.9f)
                reusableBeamPath.lineTo(base.x + len * 0.45f, base.y + wid * 0.35f)
                reusableBeamPath.close()
                drawPath(reusableBeamPath, color = SunsetGold.copy(alpha = 0.16f))
            }
        }

        val bodyColor = if (v.hitFlash > 0f) Color(0xFFFFF5EA) else v.primaryColor

        // Custom sleek silhouette for WAVE_JET speedboat
        if (v.type.isBoat) {
            rotate(degrees = angleDeg, pivot = base) {
                if (kotlin.math.abs(v.speed) > 40f) {
                    val wakeShift = sin(t * 14f) * 4f * zoom
                    drawOval(
                        color = OceanFoam.copy(alpha = 0.55f),
                        topLeft = Offset(base.x - len * 0.92f, base.y - wid * 0.42f + wakeShift * 0.25f),
                        size = Size(len * 0.55f, wid * 0.84f),
                    )
                }
                // Hull
                reusableBeamPath.reset()
                reusableBeamPath.moveTo(base.x + len * 0.56f, base.y)
                reusableBeamPath.lineTo(base.x + len * 0.18f, base.y - wid * 0.52f)
                reusableBeamPath.lineTo(base.x - len * 0.50f, base.y - wid * 0.44f)
                reusableBeamPath.lineTo(base.x - len * 0.50f, base.y + wid * 0.44f)
                reusableBeamPath.lineTo(base.x + len * 0.18f, base.y + wid * 0.52f)
                reusableBeamPath.close()
                drawPath(reusableBeamPath, color = bodyColor)
                drawPath(reusableBeamPath, color = v.accentColor, style = Stroke(width = 3f * zoom))
                // Stripe & windshield
                drawRect(v.accentColor, Offset(base.x - len * 0.35f, base.y - wid * 0.14f), Size(len * 0.65f, wid * 0.28f))
                drawRoundRect(
                    color = Color(0xFF91DDF2).copy(alpha = 0.88f),
                    topLeft = Offset(base.x - len * 0.05f, base.y - wid * 0.30f),
                    size = Size(len * 0.22f, wid * 0.60f),
                    cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
                )
            }
            return
        }

        // Custom sleek silhouette for NEON_MOTO sportbike
        if (v.type.isMoto) {
            rotate(degrees = angleDeg, pivot = base) {
                // Rear & front wheels
                drawRoundRect(TwilightNight, Offset(base.x - len * 0.48f, base.y - 4f * zoom), Size(14f * zoom, 8f * zoom), CornerRadius(3f * zoom, 3f * zoom))
                drawRoundRect(TwilightNight, Offset(base.x + len * 0.26f, base.y - 4f * zoom), Size(14f * zoom, 8f * zoom), CornerRadius(3f * zoom, 3f * zoom))
                // Slim fairing body
                drawRoundRect(
                    color = bodyColor,
                    topLeft = Offset(base.x - len * 0.36f, base.y - wid * 0.38f),
                    size = Size(len * 0.72f, wid * 0.76f),
                    cornerRadius = CornerRadius(8f * zoom, 8f * zoom),
                )
                drawRect(v.accentColor, Offset(base.x - len * 0.25f, base.y - wid * 0.14f), Size(len * 0.52f, wid * 0.28f))
                // Handlebars
                drawLine(Color(0xFFFFF5EA), Offset(base.x + len * 0.22f, base.y - wid * 0.62f), Offset(base.x + len * 0.22f, base.y + wid * 0.62f), strokeWidth = 3.5f * zoom)
                // Headlight & tail
                drawCircle(SunsetGold, radius = 4f * zoom, center = Offset(base.x + len * 0.38f, base.y))
                drawRect(SunsetCoral, Offset(base.x - len * 0.42f, base.y - 4f * zoom), Size(4f * zoom, 8f * zoom))
                if (v.isPlayerControlled) {
                    // Rider helmet
                    drawCircle(Color(0xFFFF7F96), radius = 7.5f * zoom, center = Offset(base.x - 4f * zoom, base.y))
                    drawCircle(Color(0xFF91DDF2), radius = 4f * zoom, center = Offset(base.x - 1f * zoom, base.y))
                }
            }
            return
        }

        // Lower chassis body
        rotate(degrees = angleDeg, pivot = base) {
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(base.x - len * 0.5f, base.y - wid * 0.5f),
                size = Size(len, wid),
                cornerRadius = CornerRadius(9f * zoom, 9f * zoom),
            )
            // Retro racing stripe
            drawRect(
                color = v.accentColor.copy(alpha = 0.85f),
                topLeft = Offset(base.x - len * 0.42f, base.y - wid * 0.12f),
                size = Size(len * 0.84f, wid * 0.24f),
            )
            // Headlights & taillights
            drawRect(SunsetGold, Offset(base.x + len * 0.44f, base.y - wid * 0.38f), Size(5f * zoom, 7f * zoom))
            drawRect(SunsetGold, Offset(base.x + len * 0.44f, base.y + wid * 0.20f), Size(5f * zoom, 7f * zoom))
            drawRect(SunsetCoral, Offset(base.x - len * 0.49f, base.y - wid * 0.36f), Size(4f * zoom, 8f * zoom))
            drawRect(SunsetCoral, Offset(base.x - len * 0.49f, base.y + wid * 0.16f), Size(4f * zoom, 8f * zoom))
        }

        // Upper cabin / roof layer for crisp 2.5D depth
        rotate(degrees = angleDeg, pivot = roof) {
            val cabW = wid * 0.82f
            val cabL = if (v.type.isVan) len * 0.72f else len * 0.52f
            val cabOffset = if (v.type.isVan) -len * 0.04f else -len * 0.08f
            if (v.type.convertible) {
                // Open interior + windshield
                drawRoundRect(
                    color = Color(0xFF392759),
                    topLeft = Offset(roof.x - cabL * 0.45f, roof.y - cabW * 0.45f),
                    size = Size(cabL * 0.82f, cabW * 0.9f),
                    cornerRadius = CornerRadius(5f * zoom, 5f * zoom),
                )
                drawRect(
                    color = Color(0xFF91DDF2).copy(alpha = 0.8f),
                    topLeft = Offset(roof.x + cabL * 0.22f, roof.y - cabW * 0.46f),
                    size = Size(8f * zoom, cabW * 0.92f),
                )
            } else {
                drawRoundRect(
                    color = Color(0xFF91DDF2).copy(alpha = 0.85f),
                    topLeft = Offset(roof.x + cabOffset - cabL * 0.5f, roof.y - cabW * 0.5f),
                    size = Size(cabL, cabW),
                    cornerRadius = CornerRadius(6f * zoom, 6f * zoom),
                )
                drawRoundRect(
                    color = bodyColor.copy(alpha = 0.96f),
                    topLeft = Offset(roof.x + cabOffset - cabL * 0.36f, roof.y - cabW * 0.42f),
                    size = Size(cabL * 0.68f, cabW * 0.84f),
                    cornerRadius = CornerRadius(5f * zoom, 5f * zoom),
                )
            }

            // Patrol Cruiser flashing red & blue lightbar
            if (v.isPatrol) {
                val redOn = sin(v.sirenPhase) > 0f
                val leftCol = if (redOn) Color(0xFFFF4D6D) else Color(0xFF38304C)
                val rightCol = if (!redOn) Color(0xFF4CC9F0) else Color(0xFF38304C)
                drawRect(leftCol, Offset(roof.x - 4f * zoom, roof.y - 12f * zoom), Size(8f * zoom, 11f * zoom))
                drawRect(rightCol, Offset(roof.x - 4f * zoom, roof.y + 1f * zoom), Size(8f * zoom, 11f * zoom))
                val glowCol = if (redOn) Color(0xFFFF4D6D) else Color(0xFF4CC9F0)
                drawCircle(glowCol.copy(alpha = 0.30f), radius = 26f * zoom, center = roof)
            }

            // Rival target van indicator arrow
            if (v.isRivalTarget) {
                val bob = sin(t * 7f) * 5f * zoom
                drawCircle(
                    color = SunsetCoral,
                    radius = 9f * zoom,
                    center = Offset(roof.x, roof.y - 36f * zoom + bob),
                )
            }
        }
    }

    private fun DrawScope.drawPlayer(
        p: PlayerEntity,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(p.x, p.y, 0f)
        val stride = sin(p.walkAnim) * 4f * zoom
        val body = toScreen(p.x, p.y, 14f * extrudeScale)
        val head = toScreen(p.x, p.y, 26f * extrudeScale)

        // Shadow
        drawOval(
            color = Color(0x4D1B122E),
            topLeft = Offset(base.x - 12f * zoom, base.y - 6f * zoom),
            size = Size(24f * zoom, 12f * zoom),
        )
        // Subtle player ring so Minh stands out cleanly
        drawCircle(
            color = LagoonMint.copy(alpha = 0.5f),
            radius = 16f * zoom,
            center = base,
            style = Stroke(width = 2.5f * zoom),
        )

        val jacketColor = if (p.hurtFlash > 0f) Color(0xFFFF5E7E) else Color(0xFFFF7F96)
        if (p.rollTimer > 0f) {
            val rollDeg = Math.toDegrees(p.rollAngle.toDouble()).toFloat()
            rotate(degrees = rollDeg, pivot = body) {
                drawCircle(LagoonMint.copy(alpha = 0.32f), radius = 18f * zoom, center = body)
                drawRoundRect(
                    color = jacketColor,
                    topLeft = Offset(body.x - 10f * zoom, body.y - 9f * zoom),
                    size = Size(20f * zoom, 18f * zoom),
                    cornerRadius = CornerRadius(7f * zoom, 7f * zoom),
                )
                drawRect(LagoonMint, Offset(body.x - 5f * zoom, body.y - 4f * zoom), Size(10f * zoom, 8f * zoom))
            }
            return
        }
        // Legs/feet
        drawCircle(Color(0xFFFFF5EA), radius = 4.5f * zoom, center = Offset(base.x - 5f * zoom, base.y + stride))
        drawCircle(Color(0xFFFFF5EA), radius = 4.5f * zoom, center = Offset(base.x + 5f * zoom, base.y - stride))
        // Retro pastel coral jacket torso
        drawRoundRect(
            color = jacketColor,
            topLeft = Offset(body.x - 9f * zoom, body.y - 10f * zoom),
            size = Size(18f * zoom, 18f * zoom),
            cornerRadius = CornerRadius(5f * zoom, 5f * zoom),
        )
        // Mint T-shirt collar accent
        drawRect(LagoonMint, Offset(body.x - 4f * zoom, body.y - 7f * zoom), Size(8f * zoom, 8f * zoom))
        // Head & dark retro hair
        drawCircle(Color(0xFFFFD8BD), radius = 7.5f * zoom, center = head)
        drawCircle(Color(0xFF2D1E47), radius = 7.5f * zoom, center = Offset(head.x - cos(p.angle) * 2f * zoom, head.y - 2.5f * zoom))
    }

    private fun DrawScope.drawPedestrian(
        ped: PedestrianEntity,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(ped.x, ped.y, 0f)
        val body = toScreen(ped.x, ped.y, 12f * extrudeScale)
        val head = toScreen(ped.x, ped.y, 21f * extrudeScale)
        val bob = sin(ped.walkTimer) * 2.5f * zoom
        drawOval(
            color = Color(0x3A1B122E),
            topLeft = Offset(base.x - 8f * zoom, base.y - 4f * zoom),
            size = Size(16f * zoom, 8f * zoom),
        )
        drawRoundRect(
            color = ped.pantsColor,
            topLeft = Offset(base.x - 5f * zoom, base.y - 6f * zoom + bob),
            size = Size(10f * zoom, 9f * zoom),
            cornerRadius = CornerRadius(3f * zoom, 3f * zoom),
        )
        drawRoundRect(
            color = ped.shirtColor,
            topLeft = Offset(body.x - 7f * zoom, body.y - 8f * zoom + bob * 0.5f),
            size = Size(14f * zoom, 13f * zoom),
            cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
        )
        drawCircle(Color(0xFFFAD3B9), radius = 5.5f * zoom, center = Offset(head.x, head.y + bob * 0.4f))
        drawCircle(ped.hairColor, radius = 5.2f * zoom, center = Offset(head.x, head.y - 2f * zoom + bob * 0.4f))
    }

    private fun DrawScope.drawFloatingTexts(
        engine: GameEngine,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        for (ft in engine.floatingTexts) {
            val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
            val pos = toScreen(ft.x, ft.y, 32f * extrudeScale)
            floatingTextPaint.textSize = (18f * zoom).coerceAtLeast(15f)
            floatingTextPaint.color = android.graphics.Color.argb(
                (alpha * 255).toInt(),
                (ft.color.red * 255).toInt(),
                (ft.color.green * 255).toInt(),
                (ft.color.blue * 255).toInt(),
            )
            drawContext.canvas.nativeCanvas.drawText(ft.text, pos.x, pos.y, floatingTextPaint)
        }
    }

    private class NeonPuddle(val x: Float, val y: Float, val rx: Float, val ry: Float, val neonColor: Color)

    private val neonPuddles = arrayOf(
        NeonPuddle(760f, 610f, 52f, 26f, Color(0xFFFF7F96)),
        NeonPuddle(760f, 1020f, 44f, 28f, Color(0xFF6CE0CE)),
        NeonPuddle(760f, 1400f, 64f, 34f, Color(0xFFFF7F96)),
        NeonPuddle(760f, 1690f, 48f, 24f, Color(0xFFFFE09E)),
        NeonPuddle(760f, 2130f, 58f, 28f, Color(0xFFC09BFF)),
        NeonPuddle(1060f, 1395f, 56f, 26f, Color(0xFF6CE0CE)),
        NeonPuddle(1310f, 1395f, 50f, 24f, Color(0xFFC09BFF)),
        NeonPuddle(1560f, 1000f, 48f, 30f, Color(0xFFFFE09E)),
        NeonPuddle(1560f, 1395f, 66f, 34f, Color(0xFF6CE0CE)),
        NeonPuddle(1560f, 1820f, 52f, 28f, Color(0xFFFF7F96)),
        NeonPuddle(1560f, 2130f, 60f, 30f, Color(0xFFFFE09E)),
        NeonPuddle(1880f, 1395f, 52f, 25f, Color(0xFFFF7F96)),
        NeonPuddle(2140f, 2130f, 50f, 26f, Color(0xFF6CE0CE)),
        NeonPuddle(2360f, 1395f, 62f, 32f, Color(0xFFC09BFF)),
        NeonPuddle(2360f, 1880f, 48f, 28f, Color(0xFF6CE0CE)),
        NeonPuddle(2360f, 2130f, 58f, 30f, Color(0xFFFF7F96)),
        NeonPuddle(1180f, 2130f, 54f, 24f, Color(0xFFFFE09E)),
        NeonPuddle(1960f, 2470f, 60f, 28f, Color(0xFF6CE0CE)),
    )

    private fun DrawScope.drawRainPuddles(
        engine: GameEngine,
        gfx: GraphicsQuality,
        t: Float,
        zoom: Float,
        yScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val intensity = engine.rainIntensity
        // Subtle glossy wet asphalt sheen across main avenues
        for (r in WorldMap.roads) {
            drawRect(
                color = Color(0xFF3E4B78).copy(alpha = 0.22f * intensity),
                topLeft = toScreen(r.x, r.y, 0f),
                size = Size(r.w * zoom, r.h * zoom * yScale),
            )
        }
        val step = if (gfx == GraphicsQuality.LOW) 2 else 1
        var i = 0
        while (i < neonPuddles.size) {
            val pd = neonPuddles[i]
            val c = toScreen(pd.x, pd.y, 0f)
            if (c.x > -140f && c.x < size.width + 140f && c.y > -120f && c.y < size.height + 120f) {
                val rw = pd.rx * 2f * zoom
                val rh = pd.ry * 2f * zoom * yScale
                // Dark mirror puddle body
                drawOval(
                    color = Color(0xFF191F38).copy(alpha = 0.62f * intensity),
                    topLeft = Offset(c.x - rw * 0.5f, c.y - rh * 0.5f),
                    size = Size(rw, rh),
                )
                // Shimmering 1986 neon reflection pool inside puddle
                val pulse = 0.68f + 0.32f * sin(t * 3.1f + i * 1.4f)
                drawOval(
                    color = pd.neonColor.copy(alpha = 0.28f * intensity * pulse),
                    topLeft = Offset(c.x - rw * 0.40f, c.y - rh * 0.38f),
                    size = Size(rw * 0.80f, rh * 0.76f),
                )
                // Bright mirrored neon strip highlight
                val barShift = sin(t * 4.2f + i) * 4f * zoom
                drawRoundRect(
                    color = pd.neonColor.copy(alpha = 0.42f * intensity * pulse),
                    topLeft = Offset(c.x - rw * 0.26f + barShift, c.y - rh * 0.08f),
                    size = Size(rw * 0.52f, (4.5f * zoom).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(3f * zoom, 3f * zoom),
                )
                // Animated expanding raindrop ripple ring
                if (gfx != GraphicsQuality.LOW) {
                    val phase = (t * 1.35f + i * 0.37f) % 1f
                    val ringR = (6f + phase * pd.rx * 0.65f) * zoom
                    drawOval(
                        color = Color(0xFFDFFAF7).copy(alpha = (1f - phase) * 0.45f * intensity),
                        topLeft = Offset(c.x - ringR, c.y - ringR * yScale * 0.6f),
                        size = Size(ringR * 2f, ringR * 1.2f * yScale),
                        style = Stroke(width = 1.8f * zoom),
                    )
                }
            }
            i += step
        }
    }

    private fun DrawScope.drawRainStreaks(
        intensity: Float,
        gfx: GraphicsQuality,
        t: Float,
        w: Float,
        h: Float,
    ) {
        val count = when (gfx) {
            GraphicsQuality.ULTRA_LOW -> 18
            GraphicsQuality.LOW -> 36
            GraphicsQuality.MEDIUM -> 72
            GraphicsQuality.HIGH -> 110
        }
        val activeCount = (count * intensity).toInt().coerceAtLeast(1)
        val coolDrop = Color(0xFFA8F0FF).copy(alpha = 0.34f * intensity)
        val pinkDrop = Color(0xFFFFA6C9).copy(alpha = 0.24f * intensity)
        val mintDrop = Color(0xFF8EF6E4).copy(alpha = 0.22f * intensity)
        val fallSpeed = 760f
        val slantX = -0.24f

        for (i in 0 until activeCount) {
            val seed = (i * 2654435761L) and 0xFFFFFFL
            val fx = ((seed % 1000L) / 1000f)
            val fy = (((seed / 1000L) % 1000L) / 1000f)
            val speedMult = 0.85f + ((i % 5) * 0.12f)
            val py = ((fy * (h + 120f) + t * fallSpeed * speedMult) % (h + 120f)) - 60f
            val px = ((fx * (w + 180f) + t * fallSpeed * slantX * speedMult) % (w + 180f) + (w + 180f)) % (w + 180f) - 90f
            val len = 18f + (i % 4) * 9f
            val col = when (i % 7) {
                0 -> pinkDrop
                3 -> mintDrop
                else -> coolDrop
            }
            drawLine(
                color = col,
                start = Offset(px, py),
                end = Offset(px + len * slantX, py + len),
                strokeWidth = if (i % 5 == 0) 2.2f else 1.4f,
            )
        }
    }

    private fun DrawScope.drawAtmosphereOverlay(
        timeOfDay: TimeOfDay,
        gfx: GraphicsQuality,
        hurtFlash: Float,
        lightningFlash: Float,
        w: Float,
        h: Float,
    ) {
        when (timeOfDay) {
            TimeOfDay.SUNSET -> {
                if (gfx.drawAtmosphereGradient) {
                    drawRect(brush = sunsetGradient, size = Size(w, h))
                } else {
                    drawRect(Color(0x1AFFA090), size = Size(w, h))
                }
            }
            TimeOfDay.DAY -> {
                drawRect(Color(0x0AFFF5EA), size = Size(w, h))
            }
            TimeOfDay.TWILIGHT -> {
                if (gfx.drawAtmosphereGradient) {
                    drawRect(brush = twilightGradient, size = Size(w, h))
                } else {
                    drawRect(Color(0x2C2D1E47), size = Size(w, h))
                }
            }
            TimeOfDay.NIGHT -> {
                drawRect(Color(0x5A16102A), size = Size(w, h))
            }
            TimeOfDay.NIGHT_RAIN -> {
                drawRect(Color(0x6612132D), size = Size(w, h))
            }
        }
        if (lightningFlash > 0f) {
            drawRect(Color(0xFFD8D0FF).copy(alpha = (lightningFlash * 0.28f).coerceIn(0f, 0.28f)), size = Size(w, h))
        }
        if (hurtFlash > 0f) {
            drawRect(Color(0x3CFF5E7E).copy(alpha = (hurtFlash * 1.4f).coerceIn(0f, 0.7f)), size = Size(w, h))
        }
    }

    private fun DrawScope.drawRetroScanlinesAndVignette(gfx: GraphicsQuality, w: Float, h: Float) {
        if (gfx.drawScanlines) {
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color(0x0A1F1633),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f,
                )
                y += 6f
            }
        }
        if (gfx.drawVignette) {
            if (cachedVignetteBrush == null || cachedVignetteW != w || cachedVignetteH != h) {
                cachedVignetteW = w
                cachedVignetteH = h
                cachedVignetteBrush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x401A102B)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.72f,
                )
            }
            cachedVignetteBrush?.let { drawRect(brush = it, size = Size(w, h)) }
        }
    }

    private fun DrawScope.drawObjectiveArrow(
        engine: GameEngine,
        w: Float,
        h: Float,
        zoom: Float,
        yScale: Float,
        camX: Float,
        camY: Float,
        t: Float,
    ) {
        val target = engine.getCurrentObjectiveTarget() ?: return
        val sx = (target.first - camX) * zoom + w * 0.5f
        val sy = (target.second - camY) * zoom * yScale + h * 0.52f
        val margin = 76f
        if (sx in margin..(w - margin) && sy in (margin + 40f)..(h - margin)) return

        val angle = atan2(sy - h * 0.5f, sx - w * 0.5f)
        val radiusX = (w * 0.36f).coerceAtLeast(90f)
        val radiusY = (h * 0.30f).coerceAtLeast(90f)
        val ax = w * 0.5f + cos(angle) * radiusX
        val ay = h * 0.5f + sin(angle) * radiusY
        val pulse = 1f + 0.14f * sin(t * 6f)
        val color = when {
            engine.gpsPinX != null && engine.gpsPinY != null -> Color(0xFF9BF6FF)
            engine.activeContract?.type == SideContractType.DELIVERY_CONTRACT ||
                engine.activeContract?.type == SideContractType.PARAMEDIC_CONTRACT -> LagoonMint
            engine.activeMission?.type == MissionType.INTERCEPT_RIVAL -> SunsetCoral
            else -> SunsetGold
        }

        rotate(degrees = Math.toDegrees(angle.toDouble()).toFloat(), pivot = Offset(ax, ay)) {
            reusableArrowPath.reset()
            reusableArrowPath.moveTo(ax + 18f * pulse, ay)
            reusableArrowPath.lineTo(ax - 12f * pulse, ay - 12f * pulse)
            reusableArrowPath.lineTo(ax - 6f * pulse, ay)
            reusableArrowPath.lineTo(ax - 12f * pulse, ay + 12f * pulse)
            reusableArrowPath.close()
            drawPath(reusableArrowPath, color = color)
            drawPath(reusableArrowPath, color = TwilightNight, style = arrowStroke)
        }
    }

    private fun DrawScope.drawSkidMarks(
        engine: GameEngine,
        zoom: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        for (s in engine.skidMarks) {
            val alpha = (s.life / s.maxLife).coerceIn(0f, 1f) * 0.55f
            drawLine(
                color = s.color.copy(alpha = alpha),
                start = toScreen(s.x1, s.y1, 0f),
                end = toScreen(s.x2, s.y2, 0f),
                strokeWidth = 6f * zoom,
            )
        }
    }

    private fun DrawScope.drawAmmoCrate(
        crate: AmmoCratePickup,
        t: Float,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val bob = sin(t * 3.8f + crate.id) * 5f
        val base = toScreen(crate.x, crate.y, 0f)
        val center = toScreen(crate.x, crate.y, 12f * extrudeScale + 7f + bob)
        drawCircle(Color(0xFFC09BFF).copy(alpha = 0.25f), radius = 22f * zoom, center = center)
        drawOval(
            color = Color(0x441B122E),
            topLeft = Offset(base.x - 12f * zoom, base.y - 6f * zoom),
            size = Size(24f * zoom, 12f * zoom),
        )
        drawRoundRect(
            color = Color(0xFF4B3570),
            topLeft = Offset(center.x - 12f * zoom, center.y - 10f * zoom),
            size = Size(24f * zoom, 20f * zoom),
            cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
        )
        drawRect(
            color = LagoonMint,
            topLeft = Offset(center.x - 9f * zoom, center.y - 3f * zoom),
            size = Size(18f * zoom, 6f * zoom),
        )
        drawRect(
            color = LagoonMint,
            topLeft = Offset(center.x - 3f * zoom, center.y - 8f * zoom),
            size = Size(6f * zoom, 16f * zoom),
        )
    }

    private fun DrawScope.drawDrone(
        drone: SecurityDrone,
        t: Float,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val hover = 28f * extrudeScale + 12f + sin(t * 5.2f + drone.orbitPhase) * 6f
        val base = toScreen(drone.x, drone.y, 0f)
        val center = toScreen(drone.x, drone.y, hover)
        drawOval(
            color = Color(0x401B122E),
            topLeft = Offset(base.x - 14f * zoom, base.y - 7f * zoom),
            size = Size(28f * zoom, 14f * zoom),
        )
        val eyeColor = if (drone.hitFlash > 0f) Color(0xFFFFF5EA) else SunsetCoral
        drawCircle(eyeColor.copy(alpha = 0.25f), radius = 26f * zoom, center = center)
        drawLine(
            Color(0xFF91DDF2),
            Offset(center.x - 20f * zoom, center.y - 4f * zoom),
            Offset(center.x + 20f * zoom, center.y - 4f * zoom),
            strokeWidth = 3f * zoom,
        )
        drawRoundRect(
            color = if (drone.hitFlash > 0f) Color(0xFFFFF5EA) else Color(0xFF392759),
            topLeft = Offset(center.x - 15f * zoom, center.y - 11f * zoom),
            size = Size(30f * zoom, 22f * zoom),
            cornerRadius = CornerRadius(7f * zoom, 7f * zoom),
        )
        drawCircle(eyeColor, radius = 6f * zoom, center = center)
        val ratio = (drone.health / drone.maxHealth).coerceIn(0f, 1f)
        drawRect(Color(0xAA1F1633), Offset(center.x - 16f * zoom, center.y - 22f * zoom), Size(32f * zoom, 4f * zoom))
        drawRect(SunsetGold, Offset(center.x - 16f * zoom, center.y - 22f * zoom), Size(32f * zoom * ratio, 4f * zoom))
    }

    private fun DrawScope.drawProjectiles(
        engine: GameEngine,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        for (p in engine.projectiles) {
            val pos = toScreen(p.x, p.y, 16f * extrudeScale)
            val tail = toScreen(p.x - p.vx * 0.026f, p.y - p.vy * 0.026f, 16f * extrudeScale)
            drawLine(
                color = p.color.copy(alpha = 0.72f),
                start = tail,
                end = pos,
                strokeWidth = (if (p.isSonic) 9f else 5f) * zoom,
            )
            drawCircle(p.color.copy(alpha = 0.35f), radius = p.radius * 2.1f * zoom, center = pos)
            drawCircle(Color(0xFFFFF5EA), radius = p.radius * 0.85f * zoom, center = pos)
        }
    }

    private fun DrawScope.drawEjectedDriver(
        ed: EjectedDriver,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(ed.x, ed.y, 0f)
        val bodyColor = if (ed.hitFlash > 0f) Color(0xFFFFF5EA) else ed.shirtColor
        if (ed.tumbleTimer > 0f) {
            drawOval(Color(0x401B122E), Offset(base.x - 14f * zoom, base.y - 6f * zoom), Size(28f * zoom, 12f * zoom))
            val deg = Math.toDegrees(ed.spinAngle.toDouble()).toFloat()
            rotate(degrees = deg, pivot = base) {
                drawRoundRect(
                    color = Color(0xFF392759),
                    topLeft = Offset(base.x - 12f * zoom, base.y - 5f * zoom),
                    size = Size(24f * zoom, 10f * zoom),
                    cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
                )
                drawRoundRect(
                    color = bodyColor,
                    topLeft = Offset(base.x - 2f * zoom, base.y - 6f * zoom),
                    size = Size(13f * zoom, 12f * zoom),
                    cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
                )
                drawCircle(Color(0xFFFAD3B9), radius = 5f * zoom, center = Offset(base.x + 12f * zoom, base.y))
            }
            return
        }
        val body = toScreen(ed.x, ed.y, 12f * extrudeScale)
        val head = toScreen(ed.x, ed.y, 21f * extrudeScale)
        drawOval(Color(0x3A1B122E), Offset(base.x - 8f * zoom, base.y - 4f * zoom), Size(16f * zoom, 8f * zoom))
        drawRoundRect(bodyColor, Offset(body.x - 7f * zoom, body.y - 8f * zoom), Size(14f * zoom, 13f * zoom), CornerRadius(4f * zoom, 4f * zoom))
        drawCircle(Color(0xFFFAD3B9), radius = 5.5f * zoom, center = head)
        drawCircle(ed.hairColor, radius = 5.2f * zoom, center = Offset(head.x, head.y - 2f * zoom))
        if (ed.retaliating) {
            val ratio = (ed.health / ed.maxHealth).coerceIn(0f, 1f)
            drawRect(Color(0xAA1F1633), Offset(head.x - 12f * zoom, head.y - 14f * zoom), Size(24f * zoom, 3.5f * zoom))
            drawRect(SunsetCoral, Offset(head.x - 12f * zoom, head.y - 14f * zoom), Size(24f * zoom * ratio, 3.5f * zoom))
        }
    }

    private fun DrawScope.drawHostile(
        h: HostileEnemy,
        t: Float,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val base = toScreen(h.x, h.y, 0f)
        val body = toScreen(h.x, h.y, 14f * extrudeScale)
        val head = toScreen(h.x, h.y, 24f * extrudeScale)
        val scale = if (h.isBoss) 1.25f else 1f
        val bob = sin(h.walkAnim) * 2.5f * zoom
        if (h.isBoss) {
            val pulse = 0.85f + 0.15f * sin(t * 6f)
            drawCircle(SunsetGold.copy(alpha = 0.55f), radius = 19f * pulse * zoom, center = base, style = Stroke(width = 2.8f * zoom))
        }
        drawOval(Color(0x451B122E), Offset(base.x - 10f * scale * zoom, base.y - 5f * zoom), Size(20f * scale * zoom, 10f * zoom))
        val col = if (h.hitFlash > 0f) Color(0xFFFFF5EA) else h.shirtColor
        drawRoundRect(
            color = col,
            topLeft = Offset(body.x - 8f * scale * zoom, body.y - 9f * scale * zoom + bob * 0.4f),
            size = Size(16f * scale * zoom, 15f * scale * zoom),
            cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
        )
        drawCircle(Color(0xFFFAD3B9), radius = 6f * scale * zoom, center = Offset(head.x, head.y + bob * 0.4f))
        drawCircle(Color(0xFF2D1E47), radius = 5.6f * scale * zoom, center = Offset(head.x, head.y - 2f * zoom + bob * 0.4f))
        val ratio = (h.health / h.maxHealth).coerceIn(0f, 1f)
        drawRect(Color(0xBB1F1633), Offset(head.x - 15f * zoom, head.y - 16f * scale * zoom), Size(30f * zoom, 4f * zoom))
        drawRect(if (h.isBoss) SunsetGold else SunsetCoral, Offset(head.x - 15f * zoom, head.y - 16f * scale * zoom), Size(30f * zoom * ratio, 4f * zoom))
    }

    private fun DrawScope.drawTargetLockReticle(
        lock: TargetLockInfo,
        t: Float,
        zoom: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        val c = toScreen(lock.x, lock.y, 14f * extrudeScale)
        val r = (24f + sin(t * 9f) * 3f) * zoom
        val col = SunsetGold
        val arm = 8f * zoom
        // 4 retro corner brackets
        drawLine(col, Offset(c.x - r, c.y - r), Offset(c.x - r + arm, c.y - r), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x - r, c.y - r), Offset(c.x - r, c.y - r + arm), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x + r, c.y - r), Offset(c.x + r - arm, c.y - r), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x + r, c.y - r), Offset(c.x + r, c.y - r + arm), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x - r, c.y + r), Offset(c.x - r + arm, c.y + r), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x - r, c.y + r), Offset(c.x - r, c.y + r - arm), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x + r, c.y + r), Offset(c.x + r - arm, c.y + r), strokeWidth = 3f * zoom)
        drawLine(col, Offset(c.x + r, c.y + r), Offset(c.x + r, c.y + r - arm), strokeWidth = 3f * zoom)
        // Mini label & health bar
        signPaint.textSize = (10f * zoom).coerceAtLeast(9f)
        signPaint.color = 0xFFFFE09E.toInt()
        drawContext.canvas.nativeCanvas.drawText(lock.label, c.x, c.y - r - 6f * zoom, signPaint)
    }

    private fun DrawScope.drawChopper(
        chopper: ChopperEntity,
        zoom: Float,
        yScale: Float,
        extrudeScale: Float,
        toScreen: (Float, Float, Float) -> Offset,
    ) {
        // Sweeping searchlight beam on ground
        val spot = toScreen(chopper.spotlightX, chopper.spotlightY, 0f)
        drawOval(
            color = SunsetGold.copy(alpha = 0.20f),
            topLeft = Offset(spot.x - 86f * zoom, spot.y - 68f * zoom * yScale),
            size = Size(172f * zoom, 136f * zoom * yScale),
        )
        drawOval(
            color = Color(0xFFFFF5EA).copy(alpha = 0.35f),
            topLeft = Offset(spot.x - 42f * zoom, spot.y - 34f * zoom * yScale),
            size = Size(84f * zoom, 68f * zoom * yScale),
        )
        // Helicopter shadow
        val shadow = toScreen(chopper.x + 28f, chopper.y + 42f, 0f)
        drawOval(Color(0x381B122E), Offset(shadow.x - 36f * zoom, shadow.y - 18f * zoom), Size(72f * zoom, 36f * zoom))

        // Helicopter body high above ground
        val body = toScreen(chopper.x, chopper.y, 125f * extrudeScale + 26f)
        val facingDeg = Math.toDegrees((chopper.orbitAngle + 1.57f).toDouble()).toFloat()
        rotate(degrees = facingDeg, pivot = body) {
            // Tail boom
            drawRect(Color(0xFF2B2444), Offset(body.x - 62f * zoom, body.y - 5f * zoom), Size(48f * zoom, 10f * zoom))
            // Main fuselage
            drawRoundRect(
                color = Color(0xFF392759),
                topLeft = Offset(body.x - 24f * zoom, body.y - 16f * zoom),
                size = Size(54f * zoom, 32f * zoom),
                cornerRadius = CornerRadius(12f * zoom, 12f * zoom),
            )
            // Cockpit glass
            drawRoundRect(
                color = Color(0xFF91DDF2).copy(alpha = 0.85f),
                topLeft = Offset(body.x + 12f * zoom, body.y - 11f * zoom),
                size = Size(16f * zoom, 22f * zoom),
                cornerRadius = CornerRadius(6f * zoom, 6f * zoom),
            )
            // Police strobe lights
            val redOn = sin(chopper.rotorPhase * 0.45f) > 0f
            drawCircle(if (redOn) Color(0xFFFF4D6D) else Color(0xFF4CC9F0), radius = 5f * zoom, center = Offset(body.x - 60f * zoom, body.y))
        }
        // Spinning rotor blades
        val rotorDeg = Math.toDegrees(chopper.rotorPhase.toDouble()).toFloat()
        rotate(degrees = rotorDeg, pivot = body) {
            drawRect(Color(0xCCFFF5EA), Offset(body.x - 56f * zoom, body.y - 3f * zoom), Size(112f * zoom, 6f * zoom))
            drawRect(Color(0xCCFFF5EA), Offset(body.x - 3f * zoom, body.y - 56f * zoom), Size(6f * zoom, 112f * zoom))
        }
        drawCircle(SunsetCoral, radius = 4.5f * zoom, center = body)
    }
}
