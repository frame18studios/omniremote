package com.omniremote.app.model

import com.omniremote.app.ir.IrProtocol

/** A single remote button mapped to an IR protocol + address + command (or a raw pattern). */
data class IrKey(
    val label: String,
    val protocol: IrProtocol,
    val address: Int = 0,
    val command: Int = 0,
    val subdevice: Int = 0,
    val rawFrequency: Int = 38000,
    val rawPattern: List<Int> = emptyList(),
)

/** A named collection of buttons (a TV, a set-top box, etc.). */
data class IrDevice(
    val id: String,
    val name: String,
    val category: String,
    val keys: List<IrKey>,
)
