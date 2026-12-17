package com.omniremote.app.data

import org.json.JSONArray
import org.json.JSONObject

/** One button press inside a scene, with the pause that follows it. */
data class MacroStep(
    val packId: String,
    val label: String,
    val delayMs: Long,
)

/** A named sequence of button presses across the TV and the cable box. */
data class Macro(
    val id: String,
    val name: String,
    val steps: List<MacroStep>,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put(
            "steps",
            JSONArray().apply {
                steps.forEach { s ->
                    put(
                        JSONObject().apply {
                            put("packId", s.packId)
                            put("label", s.label)
                            put("delayMs", s.delayMs)
                        },
                    )
                }
            },
        )
    }

    companion object {
        fun fromJson(o: JSONObject): Macro = Macro(
            id = o.optString("id"),
            name = o.optString("name", "Scene"),
            steps = o.optJSONArray("steps")?.let { arr ->
                (0 until arr.length()).map { i ->
                    val s = arr.getJSONObject(i)
                    MacroStep(
                        packId = s.optString("packId"),
                        label = s.optString("label"),
                        delayMs = s.optLong("delayMs", 600L),
                    )
                }
            }.orEmpty(),
        )
    }
}

fun encodeMacros(list: List<Macro>): String =
    JSONArray().apply { list.forEach { put(it.toJson()) } }.toString()

fun decodeMacros(raw: String?): List<Macro> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { Macro.fromJson(arr.getJSONObject(it)) }
    }.getOrDefault(emptyList())
}
