package com.omniremote.app.ir

/** IR modulation protocols supported by the encoder. */
enum class IrProtocol(val label: String) {
    NEC("NEC"),
    NECEXT("NECext"),
    NEC42("NEC42"),
    SAMSUNG32("Samsung32"),
    SAMSUNG36("Samsung36"),
    SONY12("Sony 12"),
    SONY15("Sony 15"),
    SONY20("Sony 20"),
    RC5("RC5"),
    RC6("RC6"),
    RC6A("RC6A"),
    KONKA("Konka"),
    PANASONIC("Panasonic"),
    JVC("JVC"),
    THOMSON("Thomson"),
    SHARP("Sharp"),
    PIONEER("Pioneer"),
    DENON("Denon"),
    SANYO("Sanyo"),
    MITSUBISHI("Mitsubishi"),
    RCA("RCA"),
    RAW("Raw"),
}
