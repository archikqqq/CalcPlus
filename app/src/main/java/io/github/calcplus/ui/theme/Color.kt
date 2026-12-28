package io.github.calcplus.ui.theme

import androidx.compose.ui.graphics.Color

data class Palette(val name: String, val base: Color, val pale: Color, val tint: Color, val ink: Color)

val palettes = listOf(
    Palette("Сирень", Color(0xff6043ce), Color(0xffe6deff), Color(0xffd5c7ff), Color(0xff30205d)),
    Palette("Океан", Color(0xff1561b8), Color(0xffd9eaff), Color(0xffbdd9ff), Color(0xff082f64)),
    Palette("Мята", Color(0xff006d57), Color(0xffc4f4e3), Color(0xffa1ead5), Color(0xff003b30)),
    Palette("Персик", Color(0xff9b481d), Color(0xffffe3d2), Color(0xffffcaa9), Color(0xff532404)),
    Palette("Роза", Color(0xffa7326d), Color(0xffffdfec), Color(0xffffc5e1), Color(0xff571436))
)
