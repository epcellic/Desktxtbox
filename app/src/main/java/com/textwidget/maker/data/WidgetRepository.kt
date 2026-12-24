package com.textwidget.maker.data

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class WidgetRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAllConfigs(): List<WidgetConfig> {
        val raw = prefs.getString(KEY_CONFIGS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(WidgetConfig.fromJson(arr.getJSONObject(i)))
                }
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getConfig(id: String): WidgetConfig? = getAllConfigs().firstOrNull { it.id == id }

    fun saveConfig(config: WidgetConfig) {
        val updated = config.copy(updatedAt = System.currentTimeMillis())
        val list = getAllConfigs().filterNot { it.id == updated.id }.toMutableList()
        list.add(0, updated)
        writeConfigs(list)
    }

    fun deleteConfig(id: String) {
        val list = getAllConfigs().filterNot { it.id == id }
        writeConfigs(list)
        val bindings = readBindings().toMutableMap()
        val iterator = bindings.entries.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().value == id) {
                iterator.remove()
            }
        }
        writeBindings(bindings)
    }

    fun bindAppWidget(appWidgetId: Int, configId: String) {
        val bindings = readBindings().toMutableMap()
        bindings[appWidgetId] = configId
        writeBindings(bindings)
    }

    fun unbindAppWidget(appWidgetId: Int) {
        val bindings = readBindings().toMutableMap()
        if (bindings.remove(appWidgetId) != null) {
            writeBindings(bindings)
        }
    }

    fun migrateBindings(oldIds: IntArray, newIds: IntArray) {
        val bindings = readBindings().toMutableMap()
        val count = minOf(oldIds.size, newIds.size)
        for (i in 0 until count) {
            val configId = bindings.remove(oldIds[i])
            if (configId != null) {
                bindings[newIds[i]] = configId
            }
        }
        writeBindings(bindings)
    }

    fun getConfigIdForAppWidget(appWidgetId: Int): String? = readBindings()[appWidgetId]

    fun getAppWidgetIdsForConfig(configId: String): List<Int> =
        readBindings().filterValues { it == configId }.keys.toList()

    fun getBindingCountMap(activeIds: IntArray): Map<String, Int> {
        val activeSet = activeIds.toSet()
        val bindings = readBindings().toMutableMap()
        val removed = bindings.keys.filter { it !in activeSet }
        if (removed.isNotEmpty()) {
            removed.forEach { bindings.remove(it) }
            writeBindings(bindings)
        }
        return bindings.values.groupingBy { it }.eachCount()
    }

    fun setPendingPin(configId: String) {
        prefs.edit()
            .putString(KEY_PENDING_PIN_ID, configId)
            .putLong(KEY_PENDING_PIN_TS, System.currentTimeMillis())
            .apply()
    }

    fun consumePendingPin(): String? {
        val id = prefs.getString(KEY_PENDING_PIN_ID, null) ?: return null
        val ts = prefs.getLong(KEY_PENDING_PIN_TS, 0L)
        clearPendingPin()
        return if (System.currentTimeMillis() - ts <= 90_000L) id else null
    }

    fun clearPendingPin() {
        prefs.edit()
            .remove(KEY_PENDING_PIN_ID)
            .remove(KEY_PENDING_PIN_TS)
            .apply()
    }

    fun importCustomFont(uri: Uri): Pair<String, String>? {
        return try {
            val fontsDir = File(appContext.filesDir, "fonts").apply { mkdirs() }
            val displayName = resolveDisplayName(uri) ?: "custom_font.ttf"
            val ext = displayName.substringAfterLast('.', "ttf").lowercase()
            val safeExt = if (ext == "otf" || ext == "ttf") ext else "ttf"
            val outFile = File(fontsDir, "font_${UUID.randomUUID()}.$safeExt")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            // Validate font file can actually be parsed by Android
            Typeface.createFromFile(outFile)
            outFile.absolutePath to displayName.substringBeforeLast('.')
        } catch (_: Exception) {
            null
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx)
                }
            }
        return uri.lastPathSegment
    }

    private fun writeConfigs(list: List<WidgetConfig>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_CONFIGS, arr.toString()).apply()
    }

    private fun readBindings(): Map<Int, String> {
        val raw = prefs.getString(KEY_BINDINGS, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toIntOrNull()
                    if (id != null) {
                        put(id, obj.getString(k))
                    }
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun writeBindings(map: Map<Int, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.toString(), v) }
        prefs.edit().putString(KEY_BINDINGS, obj.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "text_widget_store_v1"
        private const val KEY_CONFIGS = "configs_json"
        private const val KEY_BINDINGS = "widget_bindings_json"
        private const val KEY_PENDING_PIN_ID = "pending_pin_config_id"
        private const val KEY_PENDING_PIN_TS = "pending_pin_timestamp"
    }
}
