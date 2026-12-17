package com.omniremote.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.omniremote.app.ir.IrProtocol
import com.omniremote.app.model.IrKey

/** Persists buttons discovered with the fuzzer. */
class RemoteStore(context: Context) {

    private val prefs = context.getSharedPreferences("omniremote", Context.MODE_PRIVATE)

    fun loadDiscovered(): List<IrKey> {
        val raw = prefs.getString(KEY_DISCOVERED, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i -> fromJson(arr.getJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun saveDiscovered(keys: List<IrKey>) {
        val arr = JSONArray()
        keys.forEach { arr.put(toJson(it)) }
        prefs.edit().putString(KEY_DISCOVERED, arr.toString()).apply()
    }

    /** Pack id chosen with the "Find my remote" wizard for a target ("tv" / "stb"). */
    fun loadActivePack(targetKey: String): String? {
        prefs.getString(KEY_ACTIVE_PREFIX + targetKey, null)?.let { return it }
        // Migrate the single active pack saved by earlier versions to the TV slot.
        return if (targetKey == "tv") prefs.getString(KEY_ACTIVE_PACK, null) else null
    }

    fun saveActivePack(targetKey: String, packId: String?) {
        prefs.edit().putString(KEY_ACTIVE_PREFIX + targetKey, packId).apply()
    }

    /** Pack id chosen with the "Find my remote" wizard, if any. */
    var activePackId: String?
        get() = prefs.getString(KEY_ACTIVE_PACK, null)
        set(value) {
            prefs.edit().putString(KEY_ACTIVE_PACK, value).apply()
        }

    /** Command byte the fuzzer stopped at, so a sweep can be resumed later. */
    var fuzzerCommand: Int
        get() = prefs.getInt(KEY_FUZZER_CMD, 0)
        set(value) {
            prefs.edit().putInt(KEY_FUZZER_CMD, value).apply()
        }

    /** Preset index the "Auto-test every preset" sweep stopped at. */
    var fuzzerPreset: Int
        get() = prefs.getInt(KEY_FUZZER_PRESET, 0)
        set(value) {
            prefs.edit().putInt(KEY_FUZZER_PRESET, value).apply()
        }

    /** Keys the user marked as dead while verifying a device. */
    fun loadDeadKeys(deviceId: String): Set<String> {
        val raw = prefs.getString(KEY_DEAD_PREFIX + deviceId, null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun saveDeadKeys(deviceId: String, dead: Set<String>) {
        val arr = JSONArray()
        dead.forEach { arr.put(it) }
        prefs.edit().putString(KEY_DEAD_PREFIX + deviceId, arr.toString()).apply()
    }

    /** MAC address of the TV, used for Wake-on-LAN. */
    var tvMac: String
        get() = prefs.getString(KEY_TV_MAC, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_TV_MAC, value).apply()
        }

    /** IP address of the TV for the Wi-Fi remote. */
    var tvHost: String
        get() = prefs.getString(KEY_TV_HOST, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_TV_HOST, value).apply()
        }

    /** Recorded scenes (macros). */
    fun loadMacros(): List<Macro> = decodeMacros(prefs.getString(KEY_MACROS, null))

    fun saveMacros(macros: List<Macro>) {
        prefs.edit().putString(KEY_MACROS, encodeMacros(macros)).apply()
    }

    private fun toJson(k: IrKey): JSONObject = JSONObject().apply {
        put("label", k.label)
        put("protocol", k.protocol.name)
        put("address", k.address)
        put("command", k.command)
        put("subdevice", k.subdevice)
        put("rawFrequency", k.rawFrequency)
        put("rawPattern", JSONArray(k.rawPattern))
    }

    private fun fromJson(o: JSONObject): IrKey {
        val pat = o.optJSONArray("rawPattern")
        val list = if (pat != null) (0 until pat.length()).map { pat.getInt(it) } else emptyList()
        val protocol = runCatching { IrProtocol.valueOf(o.getString("protocol")) }
            .getOrDefault(IrProtocol.NEC)
        return IrKey(
            label = o.optString("label", "Button"),
            protocol = protocol,
            address = o.optInt("address", 0),
            command = o.optInt("command", 0),
            subdevice = o.optInt("subdevice", 0),
            rawFrequency = o.optInt("rawFrequency", 38000),
            rawPattern = list,
        )
    }

    companion object {
        private const val KEY_DISCOVERED = "discovered_keys"
        private const val KEY_ACTIVE_PACK = "active_pack"
        private const val KEY_ACTIVE_PREFIX = "active_pack_"
        private const val KEY_FUZZER_CMD = "fuzzer_command"
        private const val KEY_FUZZER_PRESET = "fuzzer_preset"
        private const val KEY_DEAD_PREFIX = "dead_keys_"
        private const val KEY_MACROS = "macros"
        private const val KEY_TV_MAC = "tv_mac"
        private const val KEY_TV_HOST = "tv_host"

        /** Stable identity for a key inside a pack, used by the verified/dead map. */
        fun keyId(k: IrKey): String =
            "${k.protocol.name}:${k.address}:${k.command}:${k.subdevice}:${k.label}"
    }
}
