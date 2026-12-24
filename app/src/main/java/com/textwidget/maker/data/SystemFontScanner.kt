package com.textwidget.maker.data

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.fonts.SystemFonts
import android.os.Build
import java.io.File
import java.util.concurrent.ConcurrentHashMap

data class ScannedFont(
    val path: String,
    val displayName: String,
    val supportsChinese: Boolean
)

object SystemFontScanner {

    @Volatile
    private var cachedFonts: List<ScannedFont>? = null

    private val typefaceCache = ConcurrentHashMap<String, Typeface>()

    private val EXCLUDED_NAME_KEYWORDS = listOf(
        "emoji", "symbol", "clock", "flag", "fallback", "solid-digits",
        "arabic", "bengali", "devanagari", "gujarati", "gurmukhi", "kannada",
        "khmer", "lao", "malayalam", "myanmar", "oriya", "sinhala", "tamil",
        "telugu", "thai", "tibetan", "ethiopic", "georgian", "armenian",
        "hebrew", "cherokee", "mongolian", "adlam", "ahom", "anatolian",
        "avestan", "balinese", "bamum", "bassa", "batak", "bhaiksuki",
        "brahmi", "buginese", "buhid", "canadian", "carian", "chakma",
        "cham", "coptic", "cuneiform", "cypriot", "deseret", "egyptian",
        "elbasan", "glagolitic", "gothic", "grantha", "gunjala", "hanifi",
        "hanunoo", "hatran", "imperial", "inscriptional", "javanese", "kaithi",
        "kayah", "kharoshthi", "khojki", "lepcha", "limbu", "linear",
        "lisu", "lycian", "lydian", "mandaic", "manichaean", "marchen",
        "masaram", "medefaidrin", "meetei", "meroitic", "miao", "modi",
        "mro", "multani", "nko", "nabataean", "newtai", "newa", "ogham",
        "olchiki", "olditalic", "oldnorth", "oldperm", "oldpersian",
        "oldsogdian", "oldsouth", "oldturkic", "osage", "osmanya", "pahawh",
        "palmyrene", "paucin", "phags", "phoenician", "psalter", "rejang",
        "runic", "samaritan", "saurashtra", "sharada", "shavian", "siddham",
        "signwriting", "sogdian", "sora", "soyombo", "sundanese", "syloti",
        "syriac", "tagalog", "tagbanwa", "taile", "taitham", "taiviet",
        "takri", "tangsa", "thaana", "tifinagh", "tirhuta", "ugaritic",
        "vai", "wancho", "warang", "yi", "zanabazar", "dogra", "hentaigana",
        "nyiakeng", "yezidi", "italic", "bold", "static-regualr"
    )

    private val FONT_DIRECTORIES = listOf(
        "/system/fonts",
        "/system_ext/fonts",
        "/product/fonts",
        "/my_stock/fonts",
        "/my_product/fonts",
        "/vendor/fonts"
    )

    fun loadTypeface(path: String?): Typeface? {
        if (path.isNullOrBlank()) return null
        typefaceCache[path]?.let { return it }
        val file = File(path)
        if (!file.exists() || !file.canRead()) return null
        return try {
            val tf = Typeface.createFromFile(file)
            typefaceCache[path] = tf
            tf
        } catch (_: Exception) {
            null
        }
    }

    fun scanSystemFonts(): List<ScannedFont> {
        cachedFonts?.let { return it }

        val candidateFiles = LinkedHashMap<String, File>()

        // 1. Android 10+ official SystemFonts API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                for (font in SystemFonts.getAvailableFonts()) {
                    val f = font.file ?: continue
                    val canonical = runCatching { f.canonicalPath }.getOrDefault(f.absolutePath)
                    if (f.exists() && f.canRead()) {
                        candidateFiles.putIfAbsent(canonical, f)
                    }
                }
            }
        }

        // 2. Scan known system & OEM font directories
        for (dirPath in FONT_DIRECTORIES) {
            val dir = File(dirPath)
            if (!dir.exists() || !dir.isDirectory) continue
            val files = dir.listFiles() ?: continue
            for (f in files) {
                if (!f.isFile || !f.canRead()) continue
                val lower = f.name.lowercase()
                if (!lower.endsWith(".ttf") && !lower.endsWith(".otf") && !lower.endsWith(".ttc")) continue
                val canonical = runCatching { f.canonicalPath }.getOrDefault(f.absolutePath)
                candidateFiles.putIfAbsent(canonical, f)
            }
        }

        val discovered = mutableListOf<ScannedFont>()
        val seenDisplayNames = HashSet<String>()
        val paint = Paint()

        for ((canonicalPath, file) in candidateFiles) {
            val lowerName = file.name.lowercase()
            // Allow CarroisGothicSC even though "gothic" is in excluded list
            val isCarrois = lowerName.contains("carroisgothic")
            if (!isCarrois && EXCLUDED_NAME_KEYWORDS.any { lowerName.contains(it) }) {
                continue
            }

            val tf = loadTypeface(canonicalPath) ?: continue
            paint.typeface = tf

            val hasChinese = paint.hasGlyph("永") && paint.hasGlyph("文") && paint.hasGlyph("中")
            val hasLatin = paint.hasGlyph("A") && paint.hasGlyph("g") && paint.hasGlyph("0")

            if (!hasChinese && !hasLatin) continue

            val label = prettifyFontName(file.name)
            if (!seenDisplayNames.add(label.lowercase())) continue

            discovered.add(
                ScannedFont(
                    path = canonicalPath,
                    displayName = label,
                    supportsChinese = hasChinese
                )
            )
        }

        val sorted = discovered.sortedWith(
            compareByDescending<ScannedFont> { it.supportsChinese }
                .thenBy { priorityOrder(it.displayName) }
                .thenBy { it.displayName.lowercase() }
        )

        cachedFonts = sorted
        return sorted
    }

    private fun priorityOrder(name: String): Int = when {
        name.contains("思源宋体") -> 1
        name.contains("思源黑体") -> 2
        name.contains("衬线") -> 3
        name.contains("方正") -> 4
        name.contains("系统简体") -> 5
        name.contains("极细") || name.contains("细体") -> 6
        name.contains("手写") -> 7
        name.contains("等宽") -> 8
        else -> 20
    }

    private fun prettifyFontName(fileName: String): String {
        val base = fileName.substringBeforeLast('.')
        val lower = base.lowercase()
        return when {
            lower.contains("notoserifcjk") -> "思源宋体"
            lower.contains("notosanscjk") -> "思源黑体"
            lower.contains("oplus-serif") -> "Oplus 衬线"
            lower.contains("fzzw") -> "方正字体"
            lower.contains("sysfont-hans") || lower.contains("syssans-hans") -> "系统简体"
            lower.contains("sysfont-hant") || lower.contains("syssans-hant") -> "系统繁体"
            lower.contains("sysfont-regular") || lower == "sysfont-static-regular" -> "系统标准"
            lower.contains("oplusosui-xthin") -> "Oplus 超细"
            lower.contains("oplusosui-thin") -> "Oplus 极细"
            lower.contains("oplusosui-light") -> "Oplus 细体"
            lower.contains("oplusosui-medium") -> "Oplus 中黑"
            lower.contains("oplusosui-hans") -> "Oplus 简体"
            lower.contains("oplusosui-hant") -> "Oplus 繁体"
            lower.contains("oplusosui-regular") -> "Oplus 标准"
            lower.contains("dancingscript") -> "手写体 (Dancing)"
            lower.contains("comingsoon") -> "手绘体 (Coming)"
            lower.contains("cutivemono") -> "打字机等宽"
            lower.contains("droidsansmono") -> "代码等宽"
            lower.contains("carroisgothic") -> "哥特大写"
            lower.contains("notoserif") -> "英文衬线 (Noto)"
            lower.contains("robotoflex") -> "Roboto Flex"
            lower.contains("roboto") -> "Roboto"
            lower.contains("sourcesanspro") -> "Source Sans"
            lower.contains("misans") -> "MiSans"
            lower.contains("harmonyos") -> "鸿蒙字体"
            else -> base
                .removeSuffix("-Regular")
                .removeSuffix("_Regular")
                .removeSuffix("-VF")
                .removeSuffix("_Uni")
                .replace("_", " ")
                .replace("-", " ")
                .trim()
        }
    }
}
