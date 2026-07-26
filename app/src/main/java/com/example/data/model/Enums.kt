package com.example.data.model

enum class MessageType {
    TEXT,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    VOICE_NOTE
}

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

enum class AccentColorOption(val nameTitle: String, val hexColor: Long) {
    CYAN("Neon Cyan", 0xFF00F2FE),
    PURPLE("Cosmic Purple", 0xFF8A2BE2),
    EMERALD("Emerald Glow", 0xFF00E676),
    ROSE("Electric Rose", 0xFFFF007F),
    AMBER("Amber Flare", 0xFFFFAB00)
}

enum class FontSizeOption(val title: String, val scale: Float) {
    SMALL("Small", 0.88f),
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.15f)
}

enum class ChatWallpaper(val displayName: String, val gradientRes: Int = 0) {
    DEFAULT("Dark Aurora"),
    NEON_GRID("Neon Grid"),
    SOFT_GRADIENT("Soft Sunset"),
    MESH_AURA("Deep Emerald"),
    ABSTRACT_GLASS("Cosmic Frost")
}
