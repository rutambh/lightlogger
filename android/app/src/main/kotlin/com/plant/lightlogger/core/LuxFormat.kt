package com.plant.lightlogger.core

import kotlin.math.roundToInt

/**
 * Lux values are rendered as plain integers: no thousands separators, no decimal
 * points and no ellipsis. A reading reads as `1202`, never `1,202` or `1.2k…`.
 */
fun formatLux(value: Double): String = value.roundToInt().toString()

fun formatLux(value: Float): String = value.roundToInt().toString()
