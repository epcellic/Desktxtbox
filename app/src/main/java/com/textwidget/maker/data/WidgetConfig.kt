package com.textwidget.maker.data

import android.graphics.Color
import org.json.JSONObject
import java.util.UUID

enum class HorizontalAlign(val label: String) {
    START("左对齐"),
    CENTER("水平居中"),
    END("右对齐");

    companion object {
        fun fromName(name: String?): HorizontalAlign =
            entries.firstOrNull { it.name == name } ?: CENTER
    }
}

enum class VerticalAlign(val label: String) {
    TOP("顶部"),
    CENTER("垂直居中"),
    BOTTOM("底部");

    companion object {
        fun fromName(name: String?): VerticalAlign =
            entries.firstOrNull { it.name == name } ?: CENTER
    }
}

data class WidgetConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "文字组件",
    val text: String = "保持热爱，奔赴山海",
    val fontPath: String? = null, // null = system default, otherwise absolute path to scanned or imported font file
    val fontLabel: String = "系统默认",
    val fontSizeSp: Float = 22f,
    val horizontalAlign: HorizontalAlign = HorizontalAlign.CENTER,
    val verticalAlign: VerticalAlign = VerticalAlign.CENTER,
    val textColor: Int = Color.parseColor("#FF1F1F1F"),
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isStrikethrough: Boolean = false,
    val highlightColor: Int = 0, // default: transparent / none
    val highlightAlpha: Float = 0.85f,
    val backgroundColor: Int = 0, // default: transparent / none
    val backgroundAlpha: Float = 0.90f,
    val cornerRadiusDp: Float = 20f,
    val overallAlpha: Float = 1.0f,
    val paddingDp: Float = 12f,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("text", text)
        if (fontPath != null) put("fontPath", fontPath)
        put("fontLabel", fontLabel)
        put("fontSizeSp", fontSizeSp.toDouble())
        put("horizontalAlign", horizontalAlign.name)
        put("verticalAlign", verticalAlign.name)
        put("textColor", textColor)
        put("isBold", isBold)
        put("isItalic", isItalic)
        put("isUnderline", isUnderline)
        put("isStrikethrough", isStrikethrough)
        put("highlightColor", highlightColor)
        put("highlightAlpha", highlightAlpha.toDouble())
        put("backgroundColor", backgroundColor)
        put("backgroundAlpha", backgroundAlpha.toDouble())
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("overallAlpha", overallAlpha.toDouble())
        put("paddingDp", paddingDp.toDouble())
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(obj: JSONObject): WidgetConfig {
            val legacyCustomPath = obj.optString("customFontPath").takeIf { it.isNotBlank() }
            val resolvedFontPath = obj.optString("fontPath").takeIf { it.isNotBlank() } ?: legacyCustomPath
            val resolvedFontLabel = obj.optString("fontLabel").takeIf { it.isNotBlank() }
                ?: obj.optString("customFontLabel").takeIf { it.isNotBlank() }
                ?: "系统默认"

            return WidgetConfig(
                id = obj.optString("id", UUID.randomUUID().toString()),
                name = obj.optString("name", "文字组件"),
                text = obj.optString("text", ""),
                fontPath = resolvedFontPath,
                fontLabel = resolvedFontLabel,
                fontSizeSp = obj.optDouble("fontSizeSp", 22.0).toFloat().coerceIn(10f, 72f),
                horizontalAlign = HorizontalAlign.fromName(obj.optString("horizontalAlign")),
                verticalAlign = VerticalAlign.fromName(obj.optString("verticalAlign")),
                textColor = obj.optInt("textColor", Color.parseColor("#FF1F1F1F")),
                isBold = obj.optBoolean("isBold", false),
                isItalic = obj.optBoolean("isItalic", false),
                isUnderline = obj.optBoolean("isUnderline", false),
                isStrikethrough = obj.optBoolean("isStrikethrough", false),
                highlightColor = obj.optInt("highlightColor", 0),
                highlightAlpha = obj.optDouble("highlightAlpha", 0.85).toFloat().coerceIn(0f, 1f),
                backgroundColor = obj.optInt("backgroundColor", 0),
                backgroundAlpha = obj.optDouble("backgroundAlpha", 0.90).toFloat().coerceIn(0f, 1f),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 20.0).toFloat().coerceIn(0f, 48f),
                overallAlpha = obj.optDouble("overallAlpha", 1.0).toFloat().coerceIn(0.1f, 1f),
                paddingDp = obj.optDouble("paddingDp", 12.0).toFloat().coerceIn(0f, 32f),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
}
