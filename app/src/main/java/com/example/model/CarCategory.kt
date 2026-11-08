package com.example.model

enum class CarCategory(val displayName: String, val iconName: String) {
    ALL("All Classes", "directions_car"),
    HYPERCAR("Hypercar", "speed"),
    SUPERCAR("Supercar", "sports_motorsports"),
    JDM_TUNER("JDM Tuner", "tune"),
    MUSCLE("American Muscle", "local_fire_department"),
    TRACK_SPEC("Track Spec", "flag"),
    OFFROAD("Off-Road Beast", "terrain"),
    ELECTRIC_PROTO("Electric Proto", "bolt");

    companion object {
        fun fromString(value: String): CarCategory =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: ALL
    }
}
