package com.kn.jpgtopdf.domain.model

/** Flash setting of the in-app camera. The flash button cycles through the values in this order. */
enum class FlashMode {
    AUTO,
    ON,
    OFF;

    fun next(): FlashMode = entries[(ordinal + 1) % entries.size]
}
