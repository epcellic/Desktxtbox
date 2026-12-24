package com.textwidget.maker.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

val TextColorPresets = listOf(
    0xFF1F1F1F.toInt(), // Charcoal
    0xFFFFFFFF.toInt(), // Pure White
    0xFF1A73E8.toInt(), // Google Blue
    0xFFD93025.toInt(), // Google Red
    0xFF188038.toInt(), // Google Green
    0xFFE37400.toInt(), // Warm Orange
    0xFF8430CE.toInt(), // Deep Purple
    0xFF007B83.toInt(), // Teal
    0xFF5F6368.toInt(), // Slate Gray
    0xFFFDD663.toInt()  // Soft Yellow
)

val HighlightColorPresets = listOf(
    0xFFFEEFC3.toInt(), // Soft Marker Yellow
    0xFFFDD663.toInt(), // Bright Marker Yellow
    0xFFCEEAD6.toInt(), // Mint Green
    0xFFD2E3FC.toInt(), // Sky Blue
    0xFFFAD2CF.toInt(), // Rose Pink
    0xFFE9D2FD.toInt(), // Lavender
    0xFFFEE0C2.toInt(), // Peach
    0xFF202124.toInt()  // Dark Highlight
)

val BackgroundColorPresets = listOf(
    0xFFFFFFFF.toInt(), // White
    0xFFF1F3F4.toInt(), // Surface Gray
    0xFFE8F0FE.toInt(), // Soft Google Blue
    0xFFE6F4EA.toInt(), // Soft Mint
    0xFFFEF7E0.toInt(), // Soft Cream
    0xFFFCE8E6.toInt(), // Soft Blush
    0xFFF3E8FD.toInt(), // Soft Lavender
    0xFF1A73E8.toInt(), // Google Blue
    0xFF202124.toInt(), // Dark Surface
    0xFF000000.toInt()  // Pure Black
)

@Composable
fun ColorSwatchRow(
    selectedColor: Int,
    presets: List<Int>,
    allowNone: Boolean,
    noneLabel: String = "无",
    onColorSelected: (Int) -> Unit
) {
    var showCustomDialog by remember { mutableStateOf(false) }
    val isCustomActive = selectedColor != 0 && presets.none { (it and 0x00FFFFFF) == (selectedColor and 0x00FFFFFF) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (allowNone) {
            val isNone = selectedColor == 0
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(
                        width = if (isNone) 2.5.dp else 1.dp,
                        color = if (isNone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(0) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = noneLabel,
                    tint = if (isNone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        presets.forEach { preset ->
            val selected = selectedColor != 0 && (preset and 0x00FFFFFF) == (selectedColor and 0x00FFFFFF)
            val composeColor = Color(preset)
            val checkTint = if (composeColor.luminance() > 0.55f) Color(0xFF1F1F1F) else Color.White
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(composeColor)
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(preset or 0xFF000000.toInt()) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = checkTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Custom RGB / Hex Color Picker Trigger
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (isCustomActive) Color(selectedColor) else MaterialTheme.colorScheme.secondaryContainer
                )
                .border(
                    width = if (isCustomActive) 2.5.dp else 1.dp,
                    color = if (isCustomActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape
                )
                .clickable { showCustomDialog = true },
            contentAlignment = Alignment.Center
        ) {
            val iconTint = if (isCustomActive) {
                if (Color(selectedColor).luminance() > 0.55f) Color(0xFF1F1F1F) else Color.White
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = "自定义颜色",
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showCustomDialog) {
        val initial = if (selectedColor != 0) selectedColor else 0xFF1A73E8.toInt()
        CustomColorDialog(
            initialColor = initial,
            onDismiss = { showCustomDialog = false },
            onConfirm = { picked ->
                onColorSelected(picked)
                showCustomDialog = false
            }
        )
    }
}

@Composable
private fun CustomColorDialog(
    initialColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var r by remember { mutableFloatStateOf(AndroidColor.red(initialColor).toFloat()) }
    var g by remember { mutableFloatStateOf(AndroidColor.green(initialColor).toFloat()) }
    var b by remember { mutableFloatStateOf(AndroidColor.blue(initialColor).toFloat()) }
    var hexText by remember {
        mutableStateOf(
            String.format(
                "#%02X%02X%02X",
                AndroidColor.red(initialColor),
                AndroidColor.green(initialColor),
                AndroidColor.blue(initialColor)
            )
        )
    }

    val currentColorInt = AndroidColor.rgb(r.roundToInt(), g.roundToInt(), b.roundToInt())

    fun syncHex() {
        hexText = String.format("#%02X%02X%02X", r.roundToInt(), g.roundToInt(), b.roundToInt())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("自定义颜色") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(currentColorInt))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                )

                OutlinedTextField(
                    value = hexText,
                    onValueChange = { input ->
                        hexText = input.uppercase().take(7)
                        val cleaned = hexText.removePrefix("#")
                        if (cleaned.length == 6) {
                            runCatching {
                                val parsed = AndroidColor.parseColor("#$cleaned")
                                r = AndroidColor.red(parsed).toFloat()
                                g = AndroidColor.green(parsed).toFloat()
                                b = AndroidColor.blue(parsed).toFloat()
                            }
                        }
                    },
                    label = { Text("十六进制颜色 (Hex)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ColorChannelSlider("红 (R)", r, Color(0xFFD93025)) {
                    r = it
                    syncHex()
                }
                ColorChannelSlider("绿 (G)", g, Color(0xFF188038)) {
                    g = it
                    syncHex()
                }
                ColorChannelSlider("蓝 (B)", b, Color(0xFF1A73E8)) {
                    b = it
                    syncHex()
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(currentColorInt) }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ColorChannelSlider(
    label: String,
    value: Float,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
            Text("${value.roundToInt()}", style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(2.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f
        )
    }
}
