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
        private const val KEY_FUZZER_CMD = "fuzzer_command"
    }
}
