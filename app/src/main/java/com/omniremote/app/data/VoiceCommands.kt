package com.omniremote.app.data

/** A spoken remote command: one or more canonical keys to send, plus a short label to show. */
data class VoiceAction(val keys: List<String>, val label: String)

private val SINGLE_DIGITS = mapOf(
    "zero" to 0, "oh" to 0, "o" to 0,
    "one" to 1, "two" to 2, "three" to 3, "four" to 4, "five" to 5,
    "six" to 6, "seven" to 7, "eight" to 8, "nine" to 9,
)

private val TEENS = mapOf(
    "ten" to 10, "eleven" to 11, "twelve" to 12, "thirteen" to 13, "fourteen" to 14,
    "fifteen" to 15, "sixteen" to 16, "seventeen" to 17, "eighteen" to 18, "nineteen" to 19,
)

private val TENS = mapOf(
    "twenty" to 20, "thirty" to 30, "forty" to 40, "fifty" to 50,
    "sixty" to 60, "seventy" to 70, "eighty" to 80, "ninety" to 90,
)

private val NUMBER_WORDS = SINGLE_DIGITS.keys + TEENS.keys + TENS.keys + setOf("hundred")

private fun isNumericToken(token: String): Boolean =
    token.all { it.isDigit() } || token in NUMBER_WORDS

/** Parses one run of numeric tokens, e.g. "five" -> "5", "one two three" -> "123", "twenty three" -> "23". */
private fun parseNumberRun(tokens: List<String>): String? {
    if (tokens.isEmpty()) return null
    val allDigitsOrSingle = tokens.all { t -> t.all { it.isDigit() } || t in SINGLE_DIGITS }
    if (allDigitsOrSingle) {
        return tokens.joinToString("") { t ->
            if (t in SINGLE_DIGITS) SINGLE_DIGITS.getValue(t).toString() else t
        }
    }
    var total = 0
    var current = 0
    var any = false
    for (t in tokens) {
        when {
            t.all { it.isDigit() } -> {
                current += t.toIntOrNull() ?: return null
                any = true
            }
            t in SINGLE_DIGITS -> {
                current += SINGLE_DIGITS.getValue(t)
                any = true
            }
            t in TEENS -> {
                current += TEENS.getValue(t)
                any = true
            }
            t in TENS -> {
                current += TENS.getValue(t)
                any = true
            }
            t == "hundred" -> {
                current = (if (current == 0) 1 else current) * 100
                any = true
            }
            else -> return null
        }
    }
    if (!any) return null
    return (total + current).toString()
}

/**
 * Turns a recognized phrase into remote keys. Digits are parsed from the whole phrase so
 * "channel five", "go to channel 23" and plain "5" all jump to a channel.
 */
fun parseVoiceCommand(raw: String): VoiceAction? {
    val words = raw.lowercase()
        .replace(Regex("[^a-z0-9\\s]"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
    if (words.isEmpty()) return null
    val phrase = words.joinToString(" ")

    fun hasAny(vararg options: String) = options.any { phrase == it || phrase.contains(it) }

    // Phrase commands first so "channel up" never falls into digit parsing.
    when {
        hasAny("volume up", "turn volume up", "increase volume", "louder", "volume plus", "volume higher") ->
            return VoiceAction(listOf("VOL+"), "Volume up")
        hasAny("volume down", "turn volume down", "decrease volume", "quieter", "volume minus", "volume lower") ->
            return VoiceAction(listOf("VOL-"), "Volume down")
        hasAny("mute", "unmute", "silence") -> return VoiceAction(listOf("MUTE"), "Mute")
        hasAny("channel up", "next channel", "channel plus", "channel higher", "next channel up", "increase channel") ->
            return VoiceAction(listOf("CH+"), "Channel up")
        hasAny("channel down", "channel minus", "channel lower", "decrease channel", "next channel down") ->
            return VoiceAction(listOf("CH-"), "Channel down")
        hasAny("last channel", "previous channel", "recall", "channel recall", "go back to last channel") ->
            return VoiceAction(listOf("LAST"), "Last channel")
        hasAny("power", "turn on", "turn off", "switch on", "switch off") ->
            return VoiceAction(listOf("POWER"), "Power")
        hasAny("go back", "back") || phrase == "return" -> return VoiceAction(listOf("BACK"), "Back")
        hasAny("home screen", "home") -> return VoiceAction(listOf("HOME"), "Home")
        hasAny("menu", "open menu") -> return VoiceAction(listOf("MENU"), "Menu")
        hasAny("select", "confirm", "enter") || phrase == "ok" || phrase == "okay" ->
            return VoiceAction(listOf("OK"), "OK")
        hasAny("arrow up", "move up", "go up", "navigate up") || phrase == "up" ->
            return VoiceAction(listOf("UP"), "Up")
        hasAny("arrow down", "move down", "go down", "navigate down") || phrase == "down" ->
            return VoiceAction(listOf("DOWN"), "Down")
        hasAny("arrow left", "move left", "go left", "navigate left") || phrase == "left" ->
            return VoiceAction(listOf("LEFT"), "Left")
        hasAny("arrow right", "move right", "go right", "navigate right") || phrase == "right" ->
            return VoiceAction(listOf("RIGHT"), "Right")
        hasAny("change input", "switch input", "input", "source") ->
            return VoiceAction(listOf("INPUT"), "Input")
        hasAny("information", "info") -> return VoiceAction(listOf("INFO"), "Info")
        hasAny("settings", "setup") -> return VoiceAction(listOf("SETTINGS"), "Settings")
        hasAny("tv guide", "guide", "epg") -> return VoiceAction(listOf("GUIDE"), "Guide")
        hasAny("search") -> return VoiceAction(listOf("SEARCH"), "Search")
        phrase == "exit" || phrase == "close" -> return VoiceAction(listOf("EXIT"), "Exit")
        hasAny("play pause", "pause", "resume") || phrase == "play" ->
            return VoiceAction(listOf("PLAYPAUSE"), "Play / pause")
        phrase == "stop" -> return VoiceAction(listOf("STOP"), "Stop")
    }

    // Channel/number entry: collect every run of numeric tokens and join them as digits.
    val runs = mutableListOf<List<String>>()
    var current = mutableListOf<String>()
    for (word in words) {
        if (isNumericToken(word)) {
            current.add(word)
        } else if (current.isNotEmpty()) {
            runs.add(current)
            current = mutableListOf()
        }
    }
    if (current.isNotEmpty()) runs.add(current)
    val digits = runs.mapNotNull { parseNumberRun(it) }.joinToString("")
    if (digits.isNotEmpty()) {
        val label = if (phrase.contains("channel")) "Channel $digits" else "Number $digits"
        return VoiceAction(digits.map { it.toString() }, label)
    }
    return null
}
