package com.textwidget.maker.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.textwidget.maker.data.WidgetConfig
import com.textwidget.maker.ui.i18n.LocalAppStrings
import com.textwidget.maker.widget.WidgetRenderer

@Composable
fun WidgetPreviewSurface(
    config: WidgetConfig,
    isDarkTransparent: Boolean = isSystemInDarkTheme(),
    onToggleTheme: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    height: Dp = 140.dp
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        TransparentCheckerboard(
            isDark = isDarkTransparent,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            val wDp = maxWidth.value.coerceAtLeast(80f)
            val hDp = maxHeight.value.coerceAtLeast(48f)
            NativeWidgetPreview(
                config = config,
                widthDp = wDp,
                heightDp = hDp,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (onToggleTheme != null) {
            FilledTonalIconButton(
                onClick = onToggleTheme,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (isDarkTransparent) {
                        Color(0xB3282A2C)
                    } else {
                        Color(0xCCFFFFFF)
                    },
                    contentColor = if (isDarkTransparent) {
                        Color(0xFFFDD663)
                    } else {
                        Color(0xFF444746)
                    }
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(34.dp)
            ) {
                Icon(
                    imageVector = if (isDarkTransparent) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (isDarkTransparent) {
                        strings.switchToLightTransparent
                    } else {
                        strings.switchToDarkTransparent
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NativeWidgetPreview(
    config: WidgetConfig,
    widthDp: Float,
    heightDp: Float,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            FrameLayout(context).apply {
                val bg = ImageView(context).apply {
                    id = android.R.id.background
                    scaleType = ImageView.ScaleType.FIT_XY
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
                val tv = TextView(context).apply {
                    id = android.R.id.text1
                    includeFontPadding = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
                val custom = ImageView(context).apply {
                    id = android.R.id.icon
                    scaleType = ImageView.ScaleType.FIT_XY
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
                addView(bg)
                addView(tv)
                addView(custom)
            }
        },
        update = { container ->
            val bg = container.findViewById<ImageView>(android.R.id.background)
            val tv = container.findViewById<TextView>(android.R.id.text1)
            val custom = container.findViewById<ImageView>(android.R.id.icon)
            WidgetRenderer.applyToPreviewViews(
                context = container.context,
                bgView = bg,
                textView = tv,
                customCanvasView = custom,
                config = config,
                widthDp = widthDp,
                heightDp = heightDp
            )
        }
    )
}

@Composable
private fun TransparentCheckerboard(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val tile = 11.dp.toPx()
        val tileA = if (isDark) Color(0xFF1E1F22) else Color(0xFFF7F8FA)
        val tileB = if (isDark) Color(0xFF2B2D31) else Color(0xFFE5E8ED)
        val cols = (size.width / tile).toInt() + 1
        val rows = (size.height / tile).toInt() + 1
        for (r in 0..rows) {
            for (c in 0..cols) {
                drawRect(
                    color = if ((r + c) % 2 == 0) tileA else tileB,
                    topLeft = Offset(c * tile, r * tile),
                    size = Size(tile, tile)
                )
            }
        }
    }
}
