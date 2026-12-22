package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

object WorldMap {
    const val WORLD_WIDTH = 3000f
    const val WORLD_HEIGHT = 3000f
    const val OCEAN_EDGE_X = 320f
    const val BEACH_EDGE_X = 560f

    val garage = GarageInfo(x = 1980f, y = 2460f, radius = 92f)
    val armory = ArmoryInfo(x = 1320f, y = 1400f, radius = 76f)
    const val HOSPITAL_X = 1560f
    const val HOSPITAL_Y = 1780f
    const val SURVIVAL_ARENA_X = 2660f
    const val SURVIVAL_ARENA_Y = 2640f

    val properties: List<PropertyDef> = listOf(
        PropertyDef("pearl_club", "Hộp Đêm Ngọc Trai", 900, 120, 1120f, 1080f, Color(0xFFFF7F96)),
        PropertyDef("silver_dock", "Bến Cảng Bạc", 1400, 180, 2600f, 1980f, Color(0xFF6CE0CE)),
        PropertyDef("beach_hotel", "Khách Sạn Bãi Biển", 2100, 260, 1020f, 1520f, Color(0xFFFFE09E)),
    )

    val turfZones: List<TurfZoneDef> = listOf(
        TurfZoneDef("turf_beach", "Bãi Biển Ngọc", 320f, 520f, 540f, 1600f, 560f, 1320f, 85),
        TurfZoneDef("turf_palm", "Đại Lộ Cọ", 860f, 680f, 640f, 1340f, 1180f, 1350f, 85),
        TurfZoneDef("turf_old", "Khu Phố Cũ", 1540f, 1480f, 740f, 660f, 1910f, 1810f, 85),
        TurfZoneDef("turf_harbor", "Bến Cảng Bạc", 2320f, 1480f, 660f, 1220f, 2620f, 2100f, 85),
    )

    // Wide, flowing 80s coastal road grid
    val roads: List<RoadRect> = listOf(
        // North-South Avenues (width 160)
        RoadRect(680f, 380f, 160f, 2480f, horizontal = false),   // Đại Lộ Cọ (Palm Blvd)
        RoadRect(1480f, 380f, 160f, 2480f, horizontal = false),  // Phố Trung Tâm (Central Ave)
        RoadRect(2280f, 380f, 160f, 2480f, horizontal = false),  // Đường Đồi Đông (Hills Ave)

        // East-West Streets (height 150)
        RoadRect(680f, 520f, 1760f, 150f, horizontal = true),    // Đường Bắc
        RoadRect(680f, 1320f, 1760f, 150f, horizontal = true),   // Đại Lộ Hoàng Hôn
        RoadRect(680f, 2060f, 1760f, 150f, horizontal = true),   // Đường Chợ Cũ
        RoadRect(680f, 2700f, 1760f, 150f, horizontal = true),   // Đường Cảng Bạc

        // Scenic coastal boardwalk connector to Pier
        RoadRect(520f, 1760f, 180f, 120f, horizontal = true),
        // Garage driveway apron
        RoadRect(1840f, 2420f, 260f, 120f, horizontal = true),
    )

    val zones: List<ZoneRect> = listOf(
        ZoneRect(0f, 0f, BEACH_EDGE_X, WORLD_HEIGHT, District.CORAL_BEACH),
        ZoneRect(BEACH_EDGE_X, 0f, 920f, 2060f, District.PALM_BOULEVARD),
        ZoneRect(1480f, 0f, 1520f, 1480f, District.SUNSET_HILLS),
        ZoneRect(BEACH_EDGE_X, 2060f, 1080f, 940f, District.OLD_TOWN),
        ZoneRect(1640f, 2210f, 640f, 490f, District.NEON_GARAGE),
        ZoneRect(1640f, 2700f, 1360f, 300f, District.SILVER_HARBOR),
        ZoneRect(2280f, 1480f, 720f, 1220f, District.SILVER_HARBOR),
        ZoneRect(1480f, 1480f, 800f, 580f, District.OLD_TOWN),
    )

    val pierRect = RoadRect(160f, 1750f, 420f, 140f, horizontal = true)

    val buildings: List<Building> = listOf(
        // === PALM BOULEVARD (West block between Beach & Palm Blvd: x 560..680 is sidewalk/beach strip) ===
        Building(
            id = "hotel_sunset",
            x = 910f, y = 740f, w = 220f, h = 190f, height = 74f,
            roofColor = Color(0xFFF6D9CB), wallColor = Color(0xFFFFB7C5), trimColor = Color(0xFF6CE0CE),
            awningColor = Color(0xFF3FB8B0), style = BuildingStyle.ART_DECO_HOTEL,
            signText = "HOÀNG HÔN", signColor = Color(0xFFFFE09E), hasPool = true,
        ),
        Building(
            id = "pastel_suites",
            x = 1180f, y = 740f, w = 230f, h = 180f, height = 64f,
            roofColor = Color(0xFFD5EFE9), wallColor = Color(0xFF9EE4DC), trimColor = Color(0xFFFFC890),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.ART_DECO_HOTEL,
            signText = "CORAL", signColor = Color(0xFFFFA0B2),
        ),
        Building(
            id = "pink_diner",
            x = 910f, y = 1020f, w = 200f, h = 160f, height = 46f,
            roofColor = Color(0xFFFFE6DC), wallColor = Color(0xFFFFC1CC), trimColor = Color(0xFF91DDF2),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.RETRO_DINER,
            signText = "HỒNG ĐÀO", signColor = Color(0xFF6CE0CE),
        ),
        Building(
            id = "arcade_hall",
            x = 1180f, y = 1010f, w = 230f, h = 210f, height = 56f,
            roofColor = Color(0xFFD9C7ED), wallColor = Color(0xFFB39DDB), trimColor = Color(0xFFFFE09E),
            awningColor = Color(0xFF6CE0CE), style = BuildingStyle.ART_DECO_HOTEL,
            signText = "CASSETTE", signColor = Color(0xFFFFC890),
        ),
        // Safehouse block (lower Palm Blvd)
        Building(
            id = "safehouse_hotel",
            x = 910f, y = 1550f, w = 240f, h = 210f, height = 70f,
            roofColor = Color(0xFFFFF0DD), wallColor = Color(0xFFFFA6B8), trimColor = Color(0xFF6CE0CE),
            awningColor = Color(0xFF3FB8B0), style = BuildingStyle.ART_DECO_HOTEL,
            signText = "VỊNH 86", signColor = Color(0xFFFFE09E), hasPool = true,
        ),
        Building(
            id = "studio_records",
            x = 1210f, y = 1560f, w = 200f, h = 190f, height = 58f,
            roofColor = Color(0xFFCCE8EE), wallColor = Color(0xFF8CD3E2), trimColor = Color(0xFFFFA0B2),
            awningColor = Color(0xFFFFC890), style = BuildingStyle.ART_DECO_HOTEL,
            signText = "STUDIO", signColor = Color(0xFFFFA0B2),
        ),
        Building(
            id = "breeze_shop",
            x = 920f, y = 1830f, w = 190f, h = 150f, height = 42f,
            roofColor = Color(0xFFF3DBC9), wallColor = Color(0xFFFFD8A8), trimColor = Color(0xFF6CE0CE),
            awningColor = Color(0xFF4BBFA8), style = BuildingStyle.TOWN_HOUSE,
        ),
        Building(
            id = "palm_plaza_cafe",
            x = 1190f, y = 1830f, w = 220f, h = 150f, height = 48f,
            roofColor = Color(0xFFE7D1E8), wallColor = Color(0xFFCBB1E6), trimColor = Color(0xFFFFC890),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.RETRO_DINER,
        ),

        // === SUNSET HILLS (North-East: x 1700..2220, y 720..1240) ===
        Building(
            id = "villa_ocean",
            x = 1720f, y = 740f, w = 240f, h = 210f, height = 66f,
            roofColor = Color(0xFFEBA899), wallColor = Color(0xFFFFF1E2), trimColor = Color(0xFF7DC098),
            awningColor = Color(0xFF6CE0CE), style = BuildingStyle.VILLA,
            signText = "VILLA", signColor = Color(0xFFFFE09E), hasPool = true,
        ),
        Building(
            id = "hills_terrace",
            x = 2020f, y = 750f, w = 190f, h = 180f, height = 52f,
            roofColor = Color(0xFFE59D8D), wallColor = Color(0xFFF7E5D5), trimColor = Color(0xFF6CE0CE),
            style = BuildingStyle.VILLA,
        ),
        Building(
            id = "radio_tower_hq",
            x = 2520f, y = 660f, w = 280f, h = 240f, height = 108f,
            roofColor = Color(0xFFC8BCD9), wallColor = Color(0xFF9F8CC7), trimColor = Color(0xFFFF7F96),
            awningColor = Color(0xFF6CE0CE), style = BuildingStyle.RADIO_TOWER,
            signText = "FM TOWER", signColor = Color(0xFFFF7F96),
        ),
        Building(
            id = "hills_pavilion",
            x = 2530f, y = 1000f, w = 240f, h = 190f, height = 48f,
            roofColor = Color(0xFFD5EFE9), wallColor = Color(0xFFFFEFE0), trimColor = Color(0xFFFFC890),
            style = BuildingStyle.VILLA, hasPool = true,
        ),
        Building(
            id = "hills_club",
            x = 1720f, y = 1020f, w = 220f, h = 180f, height = 58f,
            roofColor = Color(0xFFFFD8C4), wallColor = Color(0xFFFFB2A8), trimColor = Color(0xFF91DDF2),
            awningColor = Color(0xFF3FB8B0), style = BuildingStyle.ART_DECO_HOTEL,
            signText = "LOUNGE", signColor = Color(0xFF6CE0CE),
        ),

        // === OLD TOWN QUARTER (Center-East: x 1700..2220, y 1540..1980 & South-West: x 910..1410, y 2270..2630) ===
        Building(
            id = "old_market_a",
            x = 1710f, y = 1550f, w = 210f, h = 160f, height = 44f,
            roofColor = Color(0xFFD88C75), wallColor = Color(0xFFFBE5CB), trimColor = Color(0xFF81C7B2),
            awningColor = Color(0xFFFF9B85), style = BuildingStyle.TOWN_HOUSE,
        ),
        Building(
            id = "old_market_b",
            x = 1980f, y = 1560f, w = 220f, h = 170f, height = 50f,
            roofColor = Color(0xFFCF826C), wallColor = Color(0xFFF2D6BC), trimColor = Color(0xFF6CE0CE),
            awningColor = Color(0xFFFFC890), style = BuildingStyle.TOWN_HOUSE,
            signText = "CHỢ CŨ", signColor = Color(0xFFFFE09E),
        ),
        Building(
            id = "old_bakery",
            x = 1720f, y = 1780f, w = 180f, h = 160f, height = 40f,
            roofColor = Color(0xFFDC947A), wallColor = Color(0xFFFFEAD2), trimColor = Color(0xFFFFA0B2),
            style = BuildingStyle.TOWN_HOUSE,
        ),
        Building(
            id = "old_vinyl",
            x = 1980f, y = 1800f, w = 210f, h = 170f, height = 48f,
            roofColor = Color(0xFFBE96C9), wallColor = Color(0xFFF5DDF7), trimColor = Color(0xFF6CE0CE),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.RETRO_DINER,
            signText = "ĐĨA THAN", signColor = Color(0xFF91DDF2),
        ),
        Building(
            id = "south_town_a",
            x = 920f, y = 2290f, w = 200f, h = 160f, height = 46f,
            roofColor = Color(0xFFD68D77), wallColor = Color(0xFFFFE7CE), trimColor = Color(0xFF6CE0CE),
            style = BuildingStyle.TOWN_HOUSE,
        ),
        Building(
            id = "south_town_b",
            x = 1180f, y = 2280f, w = 210f, h = 170f, height = 52f,
            roofColor = Color(0xFF90C8C0), wallColor = Color(0xFFE0F5F2), trimColor = Color(0xFFFFA0B2),
            awningColor = Color(0xFFFFC890), style = BuildingStyle.ART_DECO_HOTEL,
        ),
        Building(
            id = "south_town_c",
            x = 920f, y = 2500f, w = 470f, h = 130f, height = 42f,
            roofColor = Color(0xFFDCA186), wallColor = Color(0xFFFCE2CE), trimColor = Color(0xFF91DDF2),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.WAREHOUSE,
            signText = "KHO PHÍA NAM", signColor = Color(0xFFFFE09E),
        ),

        // === NEON GARAGE (East-South block: x 1700..2220, y 2270..2630, driveway kept open!) ===
        Building(
            id = "neon_garage_shop",
            x = 1900f, y = 2270f, w = 250f, h = 130f, height = 52f,
            roofColor = Color(0xFF66538A), wallColor = Color(0xFF8C73B8), trimColor = Color(0xFF6CE0CE),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.GARAGE,
            signText = "GARAGE", signColor = Color(0xFF6CE0CE),
        ),
        Building(
            id = "garage_office",
            x = 1700f, y = 2300f, w = 130f, h = 120f, height = 38f,
            roofColor = Color(0xFF9AD9D3), wallColor = Color(0xFFE2F5F2), trimColor = Color(0xFFFFC890),
            style = BuildingStyle.KIOSK,
        ),

        // === SILVER HARBOR (East docklands: x 2520..2860, y 1540..2640) ===
        Building(
            id = "harbor_warehouse_1",
            x = 2520f, y = 1560f, w = 310f, h = 210f, height = 54f,
            roofColor = Color(0xFF7D93A8), wallColor = Color(0xFFB5C7D9), trimColor = Color(0xFFFFC890),
            style = BuildingStyle.WAREHOUSE, signText = "CẢNG A", signColor = Color(0xFFFFE09E),
        ),
        Building(
            id = "harbor_warehouse_2",
            x = 2520f, y = 1860f, w = 290f, h = 180f, height = 50f,
            roofColor = Color(0xFF9E7B8C), wallColor = Color(0xFFCFA8BA), trimColor = Color(0xFF6CE0CE),
            style = BuildingStyle.WAREHOUSE, signText = "KHO BẠC", signColor = Color(0xFF6CE0CE),
        ),
        Building(
            id = "harbor_containers",
            x = 2520f, y = 2290f, w = 140f, h = 280f, height = 38f,
            roofColor = Color(0xFFE68378), wallColor = Color(0xFFC4645A), trimColor = Color(0xFFFFE09E),
            style = BuildingStyle.WAREHOUSE,
        ),
        Building(
            id = "harbor_containers_2",
            x = 2700f, y = 2290f, w = 140f, h = 240f, height = 38f,
            roofColor = Color(0xFF5FA8B5), wallColor = Color(0xFF478B96), trimColor = Color(0xFFFFE09E),
            style = BuildingStyle.WAREHOUSE,
        ),

        // Beach Lifeguard Kiosk
        Building(
            id = "lifeguard_tower",
            x = 420f, y = 1120f, w = 70f, h = 70f, height = 36f,
            roofColor = Color(0xFFFF8A9A), wallColor = Color(0xFFFFF5EA), trimColor = Color(0xFF6CE0CE),
            style = BuildingStyle.KIOSK,
        ),
        Building(
            id = "beach_bar",
            x = 500f, y = 1480f, w = 96f, h = 120f, height = 32f,
            roofColor = Color(0xFFFFD89B), wallColor = Color(0xFFFFEBD0), trimColor = Color(0xFF3FB8B0),
            awningColor = Color(0xFFFF7F96), style = BuildingStyle.KIOSK,
            signText = "COCO", signColor = Color(0xFF6CE0CE),
        ),
    )

    val palms: List<PalmTree> = buildList {
        // Along Coral Beach & Palm Blvd west edge
        val beachY = listOf(460f, 640f, 820f, 990f, 1220f, 1400f, 1660f, 1980f, 2180f, 2380f, 2580f, 2760f)
        beachY.forEachIndexed { i, y ->
            add(PalmTree(620f, y, 66f + (i % 3) * 8f, i * 0.7f, 1.0f + (i % 2) * 0.1f))
            if (i % 2 == 0) add(PalmTree(440f, y + 60f, 58f, i * 1.1f, 0.92f))
        }
        // Boulevard median accents & corners
        val boulevards = listOf(
            875f to 700f, 875f to 960f, 875f to 1260f, 875f to 1530f, 875f to 1980f, 875f to 2260f, 875f to 2640f,
            1445f to 700f, 1445f to 960f, 1445f to 1260f, 1445f to 1540f, 1445f to 1980f, 1445f to 2260f,
            1675f to 700f, 1675f to 1250f, 1675f to 1540f, 1675f to 2000f, 1675f to 2250f,
            2245f to 700f, 2245f to 1250f, 2245f to 1540f, 2245f to 1980f,
            2480f to 620f, 2480f to 940f, 2480f to 1240f, 2480f to 1520f,
            // Sunset Hills lush park
            1100f to 440f, 1340f to 440f, 1850f to 430f, 2100f to 430f, 2580f to 450f, 2780f to 520f,
            // Pier entrance palms
            560f to 1720f, 560f to 1920f,
        )
        boulevards.forEachIndexed { idx, (x, y) ->
            add(PalmTree(x, y, 64f + (idx % 4) * 6f, idx * 0.45f))
        }
    }

    val streetLamps: List<StreetLamp> = buildList {
        val xs = listOf(665f, 855f, 1465f, 1655f, 2265f, 2455f)
        for (y in 460..2800 step 260) {
            xs.forEach { x ->
                if (!isInsideAnyRoad(x, y.toFloat())) {
                    add(StreetLamp(x, y.toFloat()))
                }
            }
        }
        // Pier string lamps
        for (x in 220..520 step 90) {
            add(StreetLamp(x.toFloat(), 1756f))
            add(StreetLamp(x.toFloat(), 1884f))
        }
    }

    val beachProps: List<BeachProp> = listOf(
        BeachProp(395f, 680f, true, Color(0xFFFF7F96)),
        BeachProp(415f, 760f, true, Color(0xFF6CE0CE)),
        BeachProp(388f, 920f, true, Color(0xFFFFC890)),
        BeachProp(425f, 1020f, true, Color(0xFF91DDF2)),
        BeachProp(396f, 1320f, true, Color(0xFFFF7F96)),
        BeachProp(430f, 1580f, true, Color(0xFFFFE09E)),
        BeachProp(395f, 2040f, true, Color(0xFF6CE0CE)),
        BeachProp(430f, 2210f, true, Color(0xFFFFA0B2)),
        BeachProp(402f, 2460f, true, Color(0xFFFFC890)),
    )

    val initialCassettes: List<CassettePickup> = listOf(
        CassettePickup(1, "Bình Minh Biển Ngọc", 445f, 850f, 150),
        CassettePickup(2, "Nhịp Điệu Cầu Tàu", 235f, 1820f, 200),
        CassettePickup(3, "Hương Đào Phố Cũ", 1890f, 1730f, 150),
        CassettePickup(4, "Đèn Neon Khách Sạn", 1145f, 960f, 150),
        CassettePickup(5, "Gió Đồi Đài Phát Thanh", 2680f, 945f, 250),
        CassettePickup(6, "Mùi Nhựa Đường 86", 1980f, 2590f, 180),
        CassettePickup(7, "Bến Cảng Mờ Sương", 2660f, 2110f, 220),
        CassettePickup(8, "Phố Đêm Rực Rỡ", 1200f, 2230f, 160),
        CassettePickup(9, "Biệt Thự Hoàng Hôn", 1985f, 975f, 200),
        CassettePickup(10, "Bản Mix Cuối Cùng", 2820f, 2760f, 300),
    )

    val sideRaceRings: List<SideRaceRing> = listOf(
        SideRaceRing(1, 760f, 960f, 100),
        SideRaceRing(2, 1560f, 595f, 120),
        SideRaceRing(3, 2360f, 1120f, 120),
        SideRaceRing(4, 1560f, 2135f, 100),
        SideRaceRing(5, 760f, 2500f, 100),
        SideRaceRing(6, 2000f, 2775f, 140),
    )

    val initialAmmoCrates: List<AmmoCratePickup> = listOf(
        AmmoCratePickup(1, 1320f, 1400f),
        AmmoCratePickup(2, 1560f, 1740f),
        AmmoCratePickup(3, 2360f, 1750f),
        AmmoCratePickup(4, 1050f, 600f),
        AmmoCratePickup(5, 2360f, 920f),
        AmmoCratePickup(6, 1780f, 2460f),
    )

    val initialDrones: List<SecurityDrone> = listOf(
        SecurityDrone(1, 1120f, 1270f, 1120f, 1270f, orbitPhase = 0f, rewardCash = 90),
        SecurityDrone(2, 1890f, 1700f, 1890f, 1700f, orbitPhase = 1.4f, rewardCash = 100),
        SecurityDrone(3, 2390f, 1780f, 2390f, 1780f, orbitPhase = 2.6f, rewardCash = 110),
        SecurityDrone(4, 1620f, 820f, 1620f, 820f, orbitPhase = 3.8f, rewardCash = 120),
        SecurityDrone(5, 2560f, 1140f, 2560f, 1140f, orbitPhase = 4.9f, rewardCash = 130),
        SecurityDrone(6, 2240f, 2590f, 2240f, 2590f, orbitPhase = 5.5f, rewardCash = 100),
    )

    val carPaintSwatches: List<Pair<Color, Color>> = listOf(
        Color(0xFFFF7F96) to Color(0xFFFFE09E), // Coral Flamingo
        Color(0xFF6CE0CE) to Color(0xFFFFF5EA), // Lagoon Mint
        Color(0xFFC09BFF) to Color(0xFFFFA0B2), // Twilight Lavender
        Color(0xFFFFC890) to Color(0xFF3FB8B0), // Sunset Peach
        Color(0xFF91DDF2) to Color(0xFFFF7F96), // Miami Sky
        Color(0xFFFFF0DD) to Color(0xFFFF7F96), // Classic Cream
    )

    fun isInsideAnyRoad(x: Float, y: Float): Boolean {
        for (r in roads) {
            if (x >= r.x && x <= r.x + r.w && y >= r.y && y <= r.y + r.h) return true
        }
        return false
    }

    fun isOnPier(x: Float, y: Float): Boolean {
        return x >= pierRect.x && x <= pierRect.x + pierRect.w && y >= pierRect.y && y <= pierRect.y + pierRect.h
    }

    fun isInOcean(x: Float, y: Float): Boolean {
        if (isOnPier(x, y)) return false
        return x < OCEAN_EDGE_X
    }

    fun districtAt(x: Float, y: Float): District {
        if (x < BEACH_EDGE_X) return District.CORAL_BEACH
        for (z in zones) {
            if (x >= z.x && x <= z.x + z.w && y >= z.y && y <= z.y + z.h) {
                return z.district
            }
        }
        return District.PALM_BOULEVARD
    }

    fun createInitialVehicles(): List<VehicleEntity> = listOf(
        // Player starter Flamingo GT right near the hotel & road
        VehicleEntity(
            id = 1,
            type = VehicleType.FLAMINGO_GT,
            x = 760f, y = 1580f,
            angle = -1.57f,
            primaryColor = Color(0xFFFF7F96),
            accentColor = Color(0xFFFFE09E),
        ),
        // Parked classics across districts
        VehicleEntity(
            id = 2,
            type = VehicleType.MIRAGE_TURBO,
            x = 1120f, y = 1400f,
            angle = 0f,
            primaryColor = Color(0xFFC09BFF),
            accentColor = Color(0xFF6CE0CE),
        ),
        VehicleEntity(
            id = 3,
            type = VehicleType.BREEZE_VAN,
            x = 595f, y = 1790f,
            angle = 0f,
            primaryColor = Color(0xFF6CE0CE),
            accentColor = Color(0xFFFFF5EA),
        ),
        VehicleEntity(
            id = 4,
            type = VehicleType.COMET_TAXI,
            x = 1560f, y = 1860f,
            angle = -1.57f,
            primaryColor = Color(0xFFFFD87A),
            accentColor = Color(0xFF392759),
        ),
        VehicleEntity(
            id = 5,
            type = VehicleType.OCEANIC_SEDAN,
            x = 1980f, y = 1395f,
            angle = 3.14f,
            primaryColor = Color(0xFF8CD3E2),
            accentColor = Color(0xFFFFF5EA),
        ),
        VehicleEntity(
            id = 6,
            type = VehicleType.FLAMINGO_GT,
            x = 2360f, y = 780f,
            angle = 1.57f,
            primaryColor = Color(0xFFFFA0B2),
            accentColor = Color(0xFFFFF5EA),
        ),
        // Moving AI ambient traffic
        VehicleEntity(
            id = 10,
            type = VehicleType.OCEANIC_SEDAN,
            x = 800f, y = 900f,
            angle = 1.57f,
            primaryColor = Color(0xFF87D8CA),
            accentColor = Color(0xFFFFF5EA),
            isTraffic = true,
            trafficAxisHorizontal = false,
            trafficDir = 1f,
        ),
        VehicleEntity(
            id = 11,
            type = VehicleType.COMET_TAXI,
            x = 1200f, y = 595f,
            angle = 0f,
            primaryColor = Color(0xFFFFD87A),
            accentColor = Color(0xFF2D1E47),
            isTraffic = true,
            trafficAxisHorizontal = true,
            trafficDir = 1f,
        ),
        VehicleEntity(
            id = 12,
            type = VehicleType.BREEZE_VAN,
            x = 1900f, y = 2135f,
            angle = 3.14f,
            primaryColor = Color(0xFFFFE5B8),
            accentColor = Color(0xFF6CE0CE),
            isTraffic = true,
            trafficAxisHorizontal = true,
            trafficDir = -1f,
        ),
        VehicleEntity(
            id = 13,
            type = VehicleType.OCEANIC_SEDAN,
            x = 1520f, y = 1180f,
            angle = 1.57f,
            primaryColor = Color(0xFFD7B7FF),
            accentColor = Color(0xFFFFA0B2),
            isTraffic = true,
            trafficAxisHorizontal = false,
            trafficDir = 1f,
        ),
        VehicleEntity(
            id = 14,
            type = VehicleType.FLAMINGO_GT,
            x = 2320f, y = 2100f,
            angle = -1.57f,
            primaryColor = Color(0xFF91DDF2),
            accentColor = Color(0xFFFFF5EA),
            isTraffic = true,
            trafficAxisHorizontal = false,
            trafficDir = -1f,
        ),
        VehicleEntity(
            id = 15,
            type = VehicleType.COMET_TAXI,
            x = 1300f, y = 2775f,
            angle = 0f,
            primaryColor = Color(0xFFFFC890),
            accentColor = Color(0xFF392759),
            isTraffic = true,
            trafficAxisHorizontal = true,
            trafficDir = 1f,
        ),
        // Parked Neon Moto near Safehouse & Speedboat along West turquoise coast
        VehicleEntity(
            id = 16,
            type = VehicleType.NEON_MOTO,
            x = 840f, y = 1620f,
            angle = -1.57f,
            primaryColor = Color(0xFF6CE0CE),
            accentColor = Color(0xFFFF7F96),
        ),
        VehicleEntity(
            id = 17,
            type = VehicleType.WAVE_JET,
            x = 185f, y = 1690f,
            angle = -1.57f,
            primaryColor = Color(0xFFFFF5EA),
            accentColor = Color(0xFF6CE0CE),
        ),
    )

    fun createInitialPedestrians(): List<PedestrianEntity> {
        val shirts = listOf(
            Color(0xFFFFA0B2), Color(0xFF6CE0CE), Color(0xFFFFE09E),
            Color(0xFFCBB1E6), Color(0xFF91DDF2), Color(0xFFFFB894),
        )
        val hairs = listOf(Color(0xFF2D1E47), Color(0xFF5C3A30), Color(0xFF1F1633))
        val pants = listOf(Color(0xFFFFF5EA), Color(0xFF5B6380), Color(0xFF3D7D8C))
        val spots = listOf(
            635f to 900f, 635f to 1350f, 635f to 1800f, 480f to 1820f,
            870f to 1080f, 870f to 1620f, 1450f to 1120f, 1450f to 1760f,
            1670f to 860f, 1670f to 1620f, 2245f to 1660f, 2245f to 2400f,
            960f to 2245f, 1320f to 2245f, 1850f to 2245f, 1960f to 1495f,
            440f to 1210f, 470f to 1560f,
        )
        return spots.mapIndexed { idx, (x, y) ->
            PedestrianEntity(
                x = x,
                y = y,
                angle = (idx * 1.1f) % 6.28f,
                speed = 46f + (idx % 3) * 8f,
                shirtColor = shirts[idx % shirts.size],
                hairColor = hairs[idx % hairs.size],
                pantsColor = pants[idx % pants.size],
                turnTimer = 1.5f + (idx % 4) * 0.6f,
            )
        }
    }

    fun resolveBuildingCollision(x: Float, y: Float, radius: Float): Pair<Float, Float> {
        var rx = x.coerceIn(if (isOnPier(x, y)) 180f else OCEAN_EDGE_X + radius, WORLD_WIDTH - radius)
        var ry = y.coerceIn(390f + radius, WORLD_HEIGHT - radius)
        for (b in buildings) {
            val left = b.x - radius
            val right = b.x + b.w + radius
            val top = b.y - radius
            val bottom = b.y + b.h + radius
            if (rx > left && rx < right && ry > top && ry < bottom) {
                val dl = abs(rx - left)
                val dr = abs(right - rx)
                val dt = abs(ry - top)
                val db = abs(bottom - ry)
                when {
                    dl <= dr && dl <= dt && dl <= db -> rx = left
                    dr <= dt && dr <= db -> rx = right
                    dt <= db -> ry = top
                    else -> ry = bottom
                }
            }
        }
        return rx to ry
    }

    /**
     * Oriented Bounding Box (OBB) push-out resolution so on-foot characters slide smoothly around
     * rotated vehicles instead of walking through them.
     */
    fun resolveCircleVsVehicleOBB(
        px: Float,
        py: Float,
        radius: Float,
        v: VehicleEntity,
    ): Pair<Float, Float>? {
        val c = kotlin.math.cos(-v.angle)
        val s = kotlin.math.sin(-v.angle)
        val dx = px - v.x
        val dy = py - v.y
        val localX = dx * c - dy * s
        val localY = dx * s + dy * c

        val halfL = v.type.length * 0.5f + radius
        val halfW = v.type.width * 0.5f + radius
        if (abs(localX) >= halfL || abs(localY) >= halfW) return null

        val penX = halfL - abs(localX)
        val penY = halfW - abs(localY)
        val outLX: Float
        val outLY: Float
        if (penX < penY) {
            outLX = if (localX >= 0f) halfL else -halfL
            outLY = localY
        } else {
            outLX = localX
            outLY = if (localY >= 0f) halfW else -halfW
        }
        val cw = kotlin.math.cos(v.angle)
        val sw = kotlin.math.sin(v.angle)
        val worldX = v.x + outLX * cw - outLY * sw
        val worldY = v.y + outLX * sw + outLY * cw
        return worldX to worldY
    }

    fun isWalkableSpot(x: Float, y: Float, radius: Float = 16f): Boolean {
        if (isInOcean(x, y) || x < 170f || x > WORLD_WIDTH - radius || y < 390f + radius || y > WORLD_HEIGHT - radius) {
            return false
        }
        val resolved = resolveBuildingCollision(x, y, radius)
        return abs(resolved.first - x) < 1f && abs(resolved.second - y) < 1f
    }
}
