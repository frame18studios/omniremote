package com.omniremote.app.wifi

/** Android key codes for the buttons of an Android TV remote. */
object AtvKeys {

    fun codeFor(canonical: String): Int? = when (canonical) {
        "POWER" -> 26
        "UP" -> 19
        "DOWN" -> 20
        "LEFT" -> 21
        "RIGHT" -> 22
        "OK" -> 23
        "BACK" -> 4
        "HOME" -> 3
        "MENU" -> 82
        "SEARCH" -> 84
        "VOL+" -> 24
        "VOL-" -> 25
        "MUTE" -> 164
        "CH+" -> 166
        "CH-" -> 167
        "INPUT" -> 178
        "INFO" -> 165
        "GUIDE" -> 172
        "SETTINGS" -> 176
        "LAST" -> 229
        "PLAYPAUSE" -> 85
        "STOP" -> 86
        "NEXT" -> 87
        "PREV" -> 88
        "REWIND" -> 89
        "FORWARD" -> 90
        else -> if (canonical.length == 1 && canonical[0] in '0'..'9') {
            7 + (canonical[0] - '0')
        } else {
            null
        }
    }
}
