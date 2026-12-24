package com.textwidget.maker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.RemoteViews
import android.widget.TextView
import com.textwidget.maker.MainActivity
import com.textwidget.maker.R
import com.textwidget.maker.data.HorizontalAlign
import com.textwidget.maker.data.SystemFontScanner
import com.textwidget.maker.data.VerticalAlign
import com.textwidget.maker.data.WidgetConfig
import com.textwidget.maker.data.WidgetRepository
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

object WidgetRenderer {

    const val ACTION_EDIT_WIDGET = "com.textwidget.maker.ACTION_EDIT_WIDGET"
    const val ACTION_WIDGET_PINNED = "com.textwidget.maker.ACTION_WIDGET_PINNED"
    const val EXTRA_CONFIG_ID = "extra_config_id"

    private const val MAX_BG_PIXELS = 180_000f
    private const val MAX_CANVAS_PIXELS = 460_000f

    fun layoutForAlignment(h: HorizontalAlign, v: VerticalAlign): Int = when (v) {
        VerticalAlign.TOP -> when (h) {
            HorizontalAlign.START -> R.layout.widget_layout_tl
            HorizontalAlign.CENTER -> R.layout.widget_layout_tc
            HorizontalAlign.END -> R.layout.widget_layout_tr
        }
        VerticalAlign.CENTER -> when (h) {
            HorizontalAlign.START -> R.layout.widget_layout_cl
            HorizontalAlign.CENTER -> R.layout.widget_layout_cc
            HorizontalAlign.END -> R.layout.widget_layout_cr
        }
        VerticalAlign.BOTTOM -> when (h) {
            HorizontalAlign.START -> R.layout.widget_layout_bl
            HorizontalAlign.CENTER -> R.layout.widget_layout_bc
            HorizontalAlign.END -> R.layout.widget_layout_br
        }
    }

    fun gravityForAlignment(h: HorizontalAlign, v: VerticalAlign): Int {
        val hFlag = when (h) {
            HorizontalAlign.START -> Gravity.START
            HorizontalAlign.CENTER -> Gravity.CENTER_HORIZONTAL
            HorizontalAlign.END -> Gravity.END
        }
        val vFlag = when (v) {
            VerticalAlign.TOP -> Gravity.TOP
            VerticalAlign.CENTER -> Gravity.CENTER_VERTICAL
            VerticalAlign.BOTTOM -> Gravity.BOTTOM
        }
        return hFlag or vFlag
    }

    fun applyAlpha(color: Int, alphaFraction: Float): Int {
        if (color == 0) return Color.TRANSPARENT
        val a = (alphaFraction.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun buildSpannable(config: WidgetConfig, includeStyleSpan: Boolean = true): SpannableString {
        val display = config.text.ifEmpty { " " }
        val spannable = SpannableString(display)
        val end = display.length

        if (includeStyleSpan) {
            val style = when {
                config.isBold && config.isItalic -> Typeface.BOLD_ITALIC
                config.isBold -> Typeface.BOLD
                config.isItalic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            if (style != Typeface.NORMAL) {
                spannable.setSpan(StyleSpan(style), 0, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        if (config.isUnderline) {
            spannable.setSpan(UnderlineSpan(), 0, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (config.isStrikethrough) {
            spannable.setSpan(StrikethroughSpan(), 0, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (config.highlightColor != 0) {
            val effectiveHighlight = applyAlpha(config.highlightColor, config.highlightAlpha * config.overallAlpha)
            if (Color.alpha(effectiveHighlight) > 0) {
                spannable.setSpan(BackgroundColorSpan(effectiveHighlight), 0, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return spannable
    }

    fun renderBackgroundBitmap(
        config: WidgetConfig,
        widthDp: Float,
        heightDp: Float,
        density: Float
    ): Bitmap? {
        if (config.backgroundColor == 0) return null
        val effectiveBg = applyAlpha(config.backgroundColor, config.backgroundAlpha * config.overallAlpha)
        if (Color.alpha(effectiveBg) == 0) return null

        val safeW = max(widthDp, 48f)
        val safeH = max(heightDp, 48f)
        val rawW = safeW * density
        val rawH = safeH * density
        val pixelScale = min(1f, sqrt(MAX_BG_PIXELS / max(rawW * rawH, 1f)))
        val bmpW = max((rawW * pixelScale).roundToInt(), 16)
        val bmpH = max((rawH * pixelScale).roundToInt(), 16)
        val radiusPx = config.cornerRadiusDp * density * pixelScale

        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = effectiveBg
            style = Paint.Style.FILL
        }
        val rect = RectF(0f, 0f, bmpW.toFloat(), bmpH.toFloat())
        canvas.drawRoundRect(rect, radiusPx, radiusPx, paint)
        return bitmap
    }

    fun renderFontTextBitmap(
        context: Context,
        config: WidgetConfig,
        baseTypeface: Typeface,
        widthDp: Float,
        heightDp: Float
    ): Bitmap {
        val dm = context.resources.displayMetrics
        val density = dm.density
        val scaledDensity = context.resources.configuration.fontScale * density

        val safeW = max(widthDp, 64f)
        val safeH = max(heightDp, 48f)
        val rawW = safeW * density
        val rawH = safeH * density
        val pixelScale = min(1f, sqrt(MAX_CANVAS_PIXELS / max(rawW * rawH, 1f)))
        val bmpW = max((rawW * pixelScale).roundToInt(), 32)
        val bmpH = max((rawH * pixelScale).roundToInt(), 32)

        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val style = when {
            config.isBold && config.isItalic -> Typeface.BOLD_ITALIC
            config.isBold -> Typeface.BOLD
            config.isItalic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        val styledTypeface = Typeface.create(baseTypeface, style)

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = styledTypeface
            textSize = config.fontSizeSp * scaledDensity * pixelScale
            color = applyAlpha(config.textColor, config.overallAlpha)
            isFakeBoldText = config.isBold
            textSkewX = if (config.isItalic && !styledTypeface.isItalic) -0.22f else 0f
            isUnderlineText = config.isUnderline
            isStrikeThruText = config.isStrikethrough
        }

        val padPx = (config.paddingDp * density * pixelScale).roundToInt()
        val contentW = max(bmpW - padPx * 2, 16)
        val layoutAlign = when (config.horizontalAlign) {
            HorizontalAlign.START -> Layout.Alignment.ALIGN_NORMAL
            HorizontalAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
            HorizontalAlign.END -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val spannable = buildSpannable(config, includeStyleSpan = false)
        val staticLayout = StaticLayout.Builder
            .obtain(spannable, 0, spannable.length, paint, contentW)
            .setAlignment(layoutAlign)
            .setIncludePad(false)
            .build()

        val textHeight = staticLayout.height
        val availH = max(bmpH - padPx * 2, 1)
        val dy = when (config.verticalAlign) {
            VerticalAlign.TOP -> padPx.toFloat()
            VerticalAlign.CENTER -> padPx + (availH - textHeight) / 2f
            VerticalAlign.BOTTOM -> (bmpH - padPx - textHeight).toFloat()
        }

        canvas.save()
        canvas.clipRect(padPx, padPx, bmpW - padPx, bmpH - padPx)
        canvas.translate(padPx.toFloat(), dy)
        staticLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        config: WidgetConfig,
        widthDp: Float,
        heightDp: Float
    ): RemoteViews {
        val layoutId = layoutForAlignment(config.horizontalAlign, config.verticalAlign)
        val views = RemoteViews(context.packageName, layoutId)
        val density = context.resources.displayMetrics.density

        // 1. Background fill (completely hidden when transparent/unset)
        val bgBitmap = renderBackgroundBitmap(config, widthDp, heightDp, density)
        if (bgBitmap != null) {
            views.setViewVisibility(R.id.widget_bg, View.VISIBLE)
            views.setImageViewBitmap(R.id.widget_bg, bgBitmap)
        } else {
            views.setViewVisibility(R.id.widget_bg, View.GONE)
        }

        // 2. Text layer: real scanned/imported font file via high-DPI canvas, or native TextView for default
        val loadedTypeface = SystemFontScanner.loadTypeface(config.fontPath)
        if (loadedTypeface != null) {
            val textBitmap = renderFontTextBitmap(context, config, loadedTypeface, widthDp, heightDp)
            views.setViewVisibility(R.id.widget_text, View.GONE)
            views.setViewVisibility(R.id.widget_custom_canvas, View.VISIBLE)
            views.setImageViewBitmap(R.id.widget_custom_canvas, textBitmap)
        } else {
            views.setViewVisibility(R.id.widget_custom_canvas, View.GONE)
            views.setViewVisibility(R.id.widget_text, View.VISIBLE)
            val padPx = (config.paddingDp * density).roundToInt()
            views.setViewPadding(R.id.widget_text, padPx, padPx, padPx, padPx)
            views.setTextViewTextSize(R.id.widget_text, TypedValue.COMPLEX_UNIT_SP, config.fontSizeSp)
            views.setTextColor(R.id.widget_text, applyAlpha(config.textColor, config.overallAlpha))
            views.setTextViewText(R.id.widget_text, buildSpannable(config, includeStyleSpan = true))
        }

        // 3. Click widget on home screen -> open this widget's config editor directly
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val editIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_EDIT_WIDGET
                data = Uri.parse("textwidget://edit/${config.id}/$appWidgetId")
                putExtra(EXTRA_CONFIG_ID, config.id)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                editIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        }

        return views
    }

    fun applyToPreviewViews(
        context: Context,
        bgView: ImageView,
        textView: TextView,
        customCanvasView: ImageView,
        config: WidgetConfig,
        widthDp: Float,
        heightDp: Float
    ) {
        val density = context.resources.displayMetrics.density
        val bgBitmap = renderBackgroundBitmap(config, widthDp, heightDp, density)
        if (bgBitmap != null) {
            bgView.visibility = View.VISIBLE
            bgView.setImageBitmap(bgBitmap)
        } else {
            bgView.visibility = View.GONE
            bgView.setImageDrawable(null)
        }

        val loadedTypeface = SystemFontScanner.loadTypeface(config.fontPath)
        if (loadedTypeface != null) {
            textView.visibility = View.GONE
            customCanvasView.visibility = View.VISIBLE
            customCanvasView.setImageBitmap(
                renderFontTextBitmap(context, config, loadedTypeface, widthDp, heightDp)
            )
        } else {
            customCanvasView.visibility = View.GONE
            customCanvasView.setImageDrawable(null)
            textView.visibility = View.VISIBLE
            val padPx = (config.paddingDp * density).roundToInt()
            textView.setPadding(padPx, padPx, padPx, padPx)
            textView.gravity = gravityForAlignment(config.horizontalAlign, config.verticalAlign)
            textView.typeface = Typeface.DEFAULT
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, config.fontSizeSp)
            textView.setTextColor(applyAlpha(config.textColor, config.overallAlpha))
            textView.text = buildSpannable(config, includeStyleSpan = true)
        }
    }

    fun resolveWidgetDimensionsDp(
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        optionsOverride: Bundle? = null
    ): Pair<Float, Float> {
        val opts = optionsOverride ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
        val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val maxW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
        val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        val maxH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)

        val w = when {
            minW > 0 && maxW > 0 -> ((minW + maxW) / 2f)
            minW > 0 -> minW.toFloat()
            maxW > 0 -> maxW.toFloat()
            else -> 310f
        }
        val h = when {
            minH > 0 && maxH > 0 -> ((minH + maxH) / 2f)
            minH > 0 -> minH.toFloat()
            maxH > 0 -> maxH.toFloat()
            else -> 140f
        }
        return w to h
    }

    fun updateSingleAppWidget(
        context: Context,
        appWidgetId: Int,
        optionsOverride: Bundle? = null
    ) {
        val repo = WidgetRepository(context)
        val appWidgetManager = AppWidgetManager.getInstance(context)
        var configId = repo.getConfigIdForAppWidget(appWidgetId)
        if (configId == null) {
            val pending = repo.consumePendingPin()
            if (pending != null) {
                repo.bindAppWidget(appWidgetId, pending)
                configId = pending
            }
        }
        val config = configId?.let { repo.getConfig(it) }
            ?: repo.getAllConfigs().firstOrNull()
            ?: WidgetConfig(name = "点击配置", text = "点击配置桌面文字")

        val (w, h) = resolveWidgetDimensionsDp(appWidgetManager, appWidgetId, optionsOverride)
        val views = buildRemoteViews(context, appWidgetId, config, w, h)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun updateAllInstancesForConfig(context: Context, configId: String) {
        val repo = WidgetRepository(context)
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val config = repo.getConfig(configId) ?: return
        val ids = repo.getAppWidgetIdsForConfig(configId)
        ids.forEach { appWidgetId ->
            val (w, h) = resolveWidgetDimensionsDp(appWidgetManager, appWidgetId)
            val views = buildRemoteViews(context, appWidgetId, config, w, h)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    fun getAllActiveAppWidgetIds(context: Context): IntArray {
        val manager = AppWidgetManager.getInstance(context)
        return manager.getAppWidgetIds(ComponentName(context, TextWidgetProvider::class.java))
    }

    fun requestPinWidgetToHomeScreen(context: Context, config: WidgetConfig): Boolean {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) {
            return false
        }
        val repo = WidgetRepository(context)
        repo.setPendingPin(config.id)

        val provider = ComponentName(context, TextWidgetProvider::class.java)
        val callbackIntent = Intent(context, PinnedWidgetReceiver::class.java).apply {
            action = ACTION_WIDGET_PINNED
            putExtra(EXTRA_CONFIG_ID, config.id)
        }
        val successCallback = PendingIntent.getBroadcast(
            context,
            config.id.hashCode(),
            callbackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val previewViews = buildRemoteViews(
            context = context,
            appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID,
            config = config,
            widthDp = 310f,
            heightDp = 140f
        )
        val extras = Bundle().apply {
            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
        }
        return appWidgetManager.requestPinAppWidget(provider, extras, successCallback)
    }
}
