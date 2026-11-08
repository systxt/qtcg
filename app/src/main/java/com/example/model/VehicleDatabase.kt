package com.example.model

object VehicleDatabase {

    val allModels: List<CarModel> = listOf(
        CarModel(
            modelId = "porsche-911-gt3rs",
            make = "Porsche",
            model = "911 GT3 RS (992)",
            year = 2024,
            category = CarCategory.SUPERCAR,
            tier = CardTier.A,
            baseHp = 518,
            topSpeedMph = 184,
            zeroToSixtySec = 3.0f,
            handlingG = 1.45f,
            weightLbs = 3268,
            drivetrain = "RWD",
            engineType = "4.0L Naturally Aspirated Flat-6",
            rarity = CardRarity.LEGENDARY,
            accentHex = "#DC2626",
            description = "Track-conquering aero monster with DRS wing producing 1,895 lbs of downforce at 177 mph.",
            qrCodeKey = "AUTOTCG-POR-911GT3RS",
            serialPrefix = "911RS",
            editionTotal = 500,
            baseMarketValueUsd = 295.0
        ),
        CarModel(
            modelId = "bugatti-chiron-pur-sport",
            make = "Bugatti",
            model = "Chiron Pur Sport",
            year = 2023,
            category = CarCategory.HYPERCAR,
            tier = CardTier.S,
            baseHp = 1479,
            topSpeedMph = 217,
            zeroToSixtySec = 2.3f,
            handlingG = 1.35f,
            weightLbs = 4360,
            drivetrain = "AWD",
            engineType = "8.0L Quad-Turbo W16",
            rarity = CardRarity.MYTHIC,
            accentHex = "#EF4444",
            description = "Apex apex-hunter with 6,900 RPM rev limit, 1.9m fixed carbon wing, and short-ratio transmission.",
            qrCodeKey = "AUTOTCG-BUG-PURSPORT",
            serialPrefix = "BUG16",
            editionTotal = 60,
            baseMarketValueUsd = 850.0
        ),
        CarModel(
            modelId = "koenigsegg-jesko-absolut",
            make = "Koenigsegg",
            model = "Jesko Absolut",
            year = 2024,
            category = CarCategory.HYPERCAR,
            tier = CardTier.S,
            baseHp = 1600,
            topSpeedMph = 310,
            zeroToSixtySec = 2.5f,
            handlingG = 1.40f,
            weightLbs = 3064,
            drivetrain = "RWD",
            engineType = "5.0L Twin-Turbo Flat-Plane V8",
            rarity = CardRarity.MYTHIC,
            accentHex = "#FF2E4C",
            description = "The absolute pinnacle of top-speed engineering with 0.278 Cd drag and 9-speed Light Speed Transmission.",
            qrCodeKey = "AUTOTCG-KNG-JESKO",
            serialPrefix = "JESKO",
            editionTotal = 125,
            baseMarketValueUsd = 1200.0
        ),
        CarModel(
            modelId = "dodge-challenger-demon170",
            make = "Dodge",
            model = "Challenger SRT Demon 170",
            year = 2023,
            category = CarCategory.MUSCLE,
            tier = CardTier.S,
            baseHp = 1025,
            topSpeedMph = 215,
            zeroToSixtySec = 1.66f,
            handlingG = 1.02f,
            weightLbs = 4275,
            drivetrain = "RWD",
            engineType = "6.2L Supercharged HEMI V8 (E85)",
            rarity = CardRarity.LEGENDARY,
            accentHex = "#DC2626",
            description = "Quarter-mile drag king wheelie machine generating 2.004 G of acceleration on Mickey Thompson ET Street Rs.",
            qrCodeKey = "AUTOTCG-DOD-DEMON170",
            serialPrefix = "D170",
            editionTotal = 750,
            baseMarketValueUsd = 420.0
        ),
        CarModel(
            modelId = "ferrari-sf90-stradale",
            make = "Ferrari",
            model = "SF90 Stradale Assetto Fiorano",
            year = 2024,
            category = CarCategory.SUPERCAR,
            tier = CardTier.S,
            baseHp = 986,
            topSpeedMph = 211,
            zeroToSixtySec = 2.1f,
            handlingG = 1.48f,
            weightLbs = 3461,
            drivetrain = "AWD (e4WD)",
            engineType = "4.0L Twin-Turbo V8 + 3 Electric Motors",
            rarity = CardRarity.MYTHIC,
            accentHex = "#EF4444",
            description = "Maranello plug-in hybrid hypercar with Multimatic shock absorbers and titanium exhaust.",
            qrCodeKey = "AUTOTCG-FER-SF90AF",
            serialPrefix = "SF90",
            editionTotal = 400,
            baseMarketValueUsd = 650.0
        ),
        CarModel(
            modelId = "ford-gt-heritage",
            make = "Ford",
            model = "GT Heritage Edition",
            year = 2022,
            category = CarCategory.TRACK_SPEC,
            tier = CardTier.A,
            baseHp = 660,
            topSpeedMph = 216,
            zeroToSixtySec = 2.9f,
            handlingG = 1.42f,
            weightLbs = 3054,
            drivetrain = "RWD",
            engineType = "3.5L Twin-Turbo EcoBoost V6",
            rarity = CardRarity.LEGENDARY,
            accentHex = "#E11D48",
            description = "Carbon-fiber monocoque Le Mans tribute with hydraulic ride-height lowering and active flying buttresses.",
            qrCodeKey = "AUTOTCG-FRD-GTHERITAGE",
            serialPrefix = "FGT66",
            editionTotal = 300,
            baseMarketValueUsd = 490.0
        ),
        CarModel(
            modelId = "chevrolet-corvette-z06",
            make = "Chevrolet",
            model = "Corvette Z06 (C8)",
            year = 2024,
            category = CarCategory.SUPERCAR,
            tier = CardTier.A,
            baseHp = 670,
            topSpeedMph = 195,
            zeroToSixtySec = 2.6f,
            handlingG = 1.22f,
            weightLbs = 3434,
            drivetrain = "RWD",
            engineType = "5.5L Flat-Plane Crank LT6 V8",
            rarity = CardRarity.RARE,
            accentHex = "#DC2626",
            description = "The most powerful naturally aspirated production V8 ever made, screaming all the way to 8,600 RPM.",
            qrCodeKey = "AUTOTCG-CHV-CORVETTEZ06",
            serialPrefix = "C8Z06",
            editionTotal = 1500,
            baseMarketValueUsd = 160.0
        ),
        CarModel(
            modelId = "nissan-skyline-gtr-r34",
            make = "Nissan",
            model = "Skyline GT-R V-Spec II R34",
            year = 2002,
            category = CarCategory.JDM_TUNER,
            tier = CardTier.B,
            baseHp = 327,
            topSpeedMph = 165,
            zeroToSixtySec = 4.6f,
            handlingG = 1.05f,
            weightLbs = 3439,
            drivetrain = "AWD (ATTESA E-TS Pro)",
            engineType = "2.6L Twin-Turbo RB26DETT",
            rarity = CardRarity.EPIC,
            accentHex = "#EF4444",
            description = "Godzilla legend featuring multi-function display telemetry, carbon bonnet, and legendary tuning headroom.",
            qrCodeKey = "AUTOTCG-NIS-R34GTR",
            serialPrefix = "R34VS",
            editionTotal = 1000,
            baseMarketValueUsd = 340.0
        ),
        CarModel(
            modelId = "toyota-supra-mk4",
            make = "Toyota",
            model = "Supra Turbo (A80)",
            year = 1998,
            category = CarCategory.JDM_TUNER,
            tier = CardTier.B,
            baseHp = 320,
            topSpeedMph = 155,
            zeroToSixtySec = 4.8f,
            handlingG = 0.98f,
            weightLbs = 3415,
            drivetrain = "RWD",
            engineType = "3.0L Sequential Twin-Turbo 2JZ-GTE",
            rarity = CardRarity.EPIC,
            accentHex = "#DC2626",
            description = "Cast-iron block icon built for four-digit horsepower builds and high-speed highway pulls.",
            qrCodeKey = "AUTOTCG-TOY-SUPRAMK4",
            serialPrefix = "2JZ80",
            editionTotal = 1200,
            baseMarketValueUsd = 260.0
        ),
        CarModel(
            modelId = "hyundai-n-vision-74",
            make = "Hyundai",
            model = "N Vision 74 Rolling Lab",
            year = 2024,
            category = CarCategory.ELECTRIC_PROTO,
            tier = CardTier.B,
            baseHp = 670,
            topSpeedMph = 155,
            zeroToSixtySec = 3.9f,
            handlingG = 1.10f,
            weightLbs = 4188,
            drivetrain = "RWD (Independent Twin Motors)",
            engineType = "Hydrogen Fuel Cell Hybrid",
            rarity = CardRarity.RARE,
            accentHex = "#E11D48",
            description = "Pony Coupe homage combining 85 kW fuel cell stack and 62.4 kWh battery for sustainable high-speed drifting.",
            qrCodeKey = "AUTOTCG-HYU-NVISION74",
            serialPrefix = "NV74",
            editionTotal = 800,
            baseMarketValueUsd = 180.0
        ),
        CarModel(
            modelId = "mazda-rx7-fd",
            make = "Mazda",
            model = "RX-7 Spirit R Type-A (FD)",
            year = 2002,
            category = CarCategory.JDM_TUNER,
            tier = CardTier.C,
            baseHp = 276,
            topSpeedMph = 158,
            zeroToSixtySec = 5.0f,
            handlingG = 1.08f,
            weightLbs = 2800,
            drivetrain = "RWD",
            engineType = "1.3L Twin-Turbo 13B-REW Rotary",
            rarity = CardRarity.RARE,
            accentHex = "#EF4444",
            description = "Lightweight rotary marvel with 50:50 weight distribution, Recaro carbon-kevlar seats, and twin-turbo punch.",
            qrCodeKey = "AUTOTCG-MAZ-RX7SPIRITR",
            serialPrefix = "FD3S",
            editionTotal = 1500,
            baseMarketValueUsd = 190.0
        ),
        CarModel(
            modelId = "ford-bronco-raptor",
            make = "Ford",
            model = "Bronco Raptor Desert Runner",
            year = 2024,
            category = CarCategory.OFFROAD,
            tier = CardTier.D,
            baseHp = 418,
            topSpeedMph = 114,
            zeroToSixtySec = 5.6f,
            handlingG = 0.78f,
            weightLbs = 5731,
            drivetrain = "4WD (Advanced Dual-Range)",
            engineType = "3.0L Twin-Turbo EcoBoost V6",
            rarity = CardRarity.COMMON,
            accentHex = "#991B1B",
            description = "High-speed desert dune conqueror equipped with Fox 3.1 Live Valve internal bypass dampers and 37-inch tires.",
            qrCodeKey = "AUTOTCG-FRD-BRONCORAPTOR",
            serialPrefix = "RAPTOR",
            editionTotal = 2500,
            baseMarketValueUsd = 95.0
        )
    )

    fun findById(modelId: String): CarModel? =
        allModels.find { it.modelId.equals(modelId, ignoreCase = true) }

    fun findByQrCodeKey(qrKey: String): CarModel? =
        allModels.find { it.qrCodeKey.equals(qrKey, ignoreCase = true) }

    fun parsePayload(payload: String): ParsedQrResult? {
        val trimmed = payload.trim()
        
        if (trimmed.startsWith("QUANTUMTCG://CARD", ignoreCase = true) || trimmed.startsWith("AUTOTCG://CARD", ignoreCase = true)) {
            val queryStart = trimmed.indexOf('?')
            if (queryStart != -1) {
                val queryParams = trimmed.substring(queryStart + 1).split("&")
                    .associate {
                        val parts = it.split("=")
                        if (parts.size == 2) parts[0].lowercase() to parts[1] else "" to ""
                    }
                val id = queryParams["id"]
                val serial = queryParams["serial"] ?: "#0001"
                val code = queryParams["code"]

                val car = (id?.let { findById(it) }) ?: (code?.let { findByQrCodeKey(it) })
                if (car != null) {
                    return ParsedQrResult(car, serial, isTransfer = false, transferToken = null)
                }
            }
        }

        if (trimmed.startsWith("QUANTUMTCG://TRANSFER", ignoreCase = true) || trimmed.startsWith("AUTOTCG://TRANSFER", ignoreCase = true)) {
            val queryStart = trimmed.indexOf('?')
            if (queryStart != -1) {
                val queryParams = trimmed.substring(queryStart + 1).split("&")
                    .associate {
                        val parts = it.split("=")
                        if (parts.size == 2) parts[0].lowercase() to parts[1] else "" to ""
                    }
                val token = queryParams["token"]
                val id = queryParams["id"]
                val serial = queryParams["serial"] ?: "#TRADE"
                val car = id?.let { findById(it) }
                if (car != null && token != null) {
                    return ParsedQrResult(car, serial, isTransfer = true, transferToken = token)
                }
            }
        }

        val directCar = findByQrCodeKey(trimmed) ?: findById(trimmed)
        if (directCar != null) {
            val randomSerial = String.format("#%04d/%04d", (1..directCar.editionTotal).random(), directCar.editionTotal)
            return ParsedQrResult(directCar, randomSerial, isTransfer = false, transferToken = null)
        }

        return null
    }

    data class ParsedQrResult(
        val carModel: CarModel,
        val serialNumber: String,
        val isTransfer: Boolean,
        val transferToken: String?
    )
}
