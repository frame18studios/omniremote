package com.omniremote.app.ir

/** IR modulation protocols supported by the encoder. */
enum class IrProtocol(val label: String) {
    NEC("NEC"),
    NECEXT("NECext"),
    SAMSUNG32("Samsung32"),
    SONY12("Sony 12"),
    SONY15("Sony 15"),
    SONY20("Sony 20"),
    RC5("RC5"),
    KONKA("Konka"),
    PANASONIC("Panasonic"),
    RAW("Raw"),
}
