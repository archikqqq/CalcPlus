package io.github.calcplus.model

enum class CalcMode(val title: String) {
    BASIC("Обычный"),
    SCIENTIFIC("Инженерный"),
    FRACTIONS("Дроби"),
    CONVERTER("Конвертер"),
    AI("ИИ-решатель")
}

enum class ThemeMode(val title: String) {
    SYSTEM("Система"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
    AMOLED("AMOLED")
}

enum class HapticStrength(val title: String) {
    OFF("Выкл"),
    LIGHT("Лёгкий"),
    MEDIUM("Средний"),
    STRONG("Сильный")
}
