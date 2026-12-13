package com.zanqy.kasku.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zanqy.kasku.util.asRupiah

object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

@Composable
fun BrandMark(size: Dp = 40.dp, onLeaf: Boolean = true) {
    val p = Kasku.palette
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f))
            .background(if (onLeaf) p.leaf else p.surface)
            .border(1.dp, if (onLeaf) Color.Transparent else p.line, RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "K",
            fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.54f).sp,
            color = if (onLeaf) p.onLeaf else p.ink,
        )
        Box(
            Modifier.align(Alignment.TopEnd).padding(size * 0.12f).size(size * 0.13f)
                .clip(CircleShape).background(p.tomato)
        )
    }
}

@Composable
fun Wordmark(size: Int = 22) {
    val p = Kasku.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Kasku", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = size.sp, color = p.ink)
        Text(".", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = size.sp, color = p.tomato)
    }
}

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    color: Color = Kasku.palette.surface,
    border: Boolean = true,
    radius: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = Kasku.palette
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        color = color,
        border = if (border) BorderStroke(1.dp, p.line) else null,
        shadowElevation = if (p.isDark) 0.dp else 2.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionTitle(number: String? = null, title: String, subtitle: String? = null, action: (@Composable () -> Unit)? = null) {
    val p = Kasku.palette
    Row(Modifier.fillMaxWidth().padding(bottom = Space.m), verticalAlignment = Alignment.Bottom) {
        if (number != null) {
            Text(
                number, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 26.sp, color = p.tomato, modifier = Modifier.padding(end = Space.s),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, color = p.ink)
            if (subtitle != null) Text(subtitle, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = p.muted)
        }
        action?.invoke()
    }
}

@Composable
fun KaskuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: ButtonTone = ButtonTone.Leaf,
    icon: ImageVector? = null,
    trailingArrow: Boolean = false,
) {
    val p = Kasku.palette
    val bg = when (tone) {
        ButtonTone.Leaf -> p.leaf
        ButtonTone.Tomato -> p.tomato
        ButtonTone.Ink -> p.ink
        ButtonTone.Ghost -> Color.Transparent
        ButtonTone.Soft -> p.surfaceAlt
    }
    val fg = when (tone) {
        ButtonTone.Leaf -> p.onLeaf
        ButtonTone.Tomato -> Color(0xFFFFF6F1)
        ButtonTone.Ink -> if (p.isDark) p.bg else p.surface
        ButtonTone.Ghost -> p.ink
        ButtonTone.Soft -> p.ink
    }
    val border = when (tone) {
        ButtonTone.Ghost -> BorderStroke(1.dp, p.line)
        else -> null
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) bg else bg.copy(alpha = .35f),
        contentColor = fg,
        border = border,
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, null, Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (trailingArrow) {
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Outlined.ArrowForward, null, Modifier.size(16.dp))
            }
        }
    }
}

enum class ButtonTone { Leaf, Tomato, Ink, Ghost, Soft }

@Composable
fun KaskuField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val p = Kasku.palette
    Column(modifier) {
        Text(
            label.uppercase(),
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = p.muted,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (enabled) p.surface else p.surfaceAlt)
                .border(1.dp, p.line, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = singleLine,
                textStyle = TextStyle(
                    fontFamily = FontFamily.SansSerif, fontSize = 15.sp,
                    color = p.ink, lineHeight = 20.sp,
                ),
                cursorBrush = SolidColor(p.leaf),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = visualTransformation,
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text(placeholder, color = p.muted.copy(alpha = .7f), fontSize = 15.sp)
                        inner()
                    }
                },
            )
            trailing?.invoke()
        }
    }
}

@Composable
fun KaskuSearch(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val p = Kasku.palette
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surface)
            .border(1.dp, p.line, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, Modifier.size(18.dp), tint = p.muted)
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.weight(1f), singleLine = true,
            textStyle = TextStyle(fontSize = 14.sp, color = p.ink, fontFamily = FontFamily.SansSerif),
            cursorBrush = SolidColor(p.leaf),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Text(placeholder, color = p.muted.copy(alpha = .7f), fontSize = 14.sp)
                    inner()
                }
            },
        )
        if (value.isNotEmpty()) {
            Text(
                "hapus", style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = p.tomato, modifier = Modifier.clickable { onValueChange("") }.padding(start = 8.dp),
            )
        }
    }
}

@Composable
fun KaskuChip(text: String, selected: Boolean, modifier: Modifier = Modifier, count: Int? = null, onClick: () -> Unit) {
    val p = Kasku.palette
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) p.ink else p.surface,
        contentColor = if (selected) (if (p.isDark) p.bg else p.surface) else p.inkSoft,
        border = if (selected) null else BorderStroke(1.dp, p.line),
    ) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = androidx.compose.material3.MaterialTheme.typography.labelLarge, maxLines = 1)
            if (count != null) {
                Spacer(Modifier.width(6.dp))
                Text(
                    count.toString(), style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = if (selected) p.tomato else p.muted,
                )
            }
        }
    }
}

@Composable
fun DottedRule(modifier: Modifier = Modifier, color: Color = Kasku.palette.line) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = color, start = Offset(0f, size.height / 2), end = Offset(size.width, size.height / 2),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f), strokeWidth = size.height,
        )
    }
}

@Composable
fun TopBar(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, actions: (@Composable () -> Unit)? = null) {
    val p = Kasku.palette
    Row(Modifier.fillMaxWidth().padding(vertical = Space.s), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Surface(
                onClick = onBack, shape = CircleShape, color = p.surface, border = BorderStroke(1.dp, p.line),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.ArrowBack, "Kembali", Modifier.size(18.dp), tint = p.ink) }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = p.muted)
        }
        actions?.invoke()
    }
}

@Composable
fun StatusPill(text: String, tone: StatusTone = StatusTone.Neutral) {
    val p = Kasku.palette
    val (bg, fg) = when (tone) {
        StatusTone.Good -> p.leaf.copy(alpha = .12f) to p.leaf
        StatusTone.Warn -> p.marigold.copy(alpha = .22f) to if (p.isDark) p.marigold else Color(0xFF7A5200)
        StatusTone.Bad -> p.danger.copy(alpha = .12f) to p.danger
        StatusTone.Neutral -> p.surfaceAlt to p.muted
    }
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text.uppercase(), style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = fg, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
        )
    }
}

enum class StatusTone { Good, Warn, Bad, Neutral }

@Composable
fun EmptyState(title: String, line: String, icon: ImageVector? = null) {
    val p = Kasku.palette
    Column(
        Modifier.fillMaxWidth().padding(vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Surface(shape = CircleShape, color = p.surfaceAlt, modifier = Modifier.size(64.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(26.dp), tint = p.muted) }
            }
            Spacer(Modifier.height(14.dp))
        }
        Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = p.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(line, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = p.muted, textAlign = TextAlign.Center)
    }
}

@Composable
fun QtyStepper(
    qty: Double,
    unit: String,
    compact: Boolean = false,
    onChange: (Double) -> Unit,
) {
    val p = Kasku.palette
    val size = if (compact) 26.dp else 30.dp
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton("−", size, p.surfaceAlt, p.ink) { onChange(qty - 1) }
        Text(
            if (qty % 1.0 == 0.0) qty.toLong().toString() else String.format(java.util.Locale.US, "%.2f", qty),
            style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
            color = p.ink, modifier = Modifier.width(if (compact) 30.dp else 38.dp), textAlign = TextAlign.Center,
        )
        StepButton("+", size, p.leaf, p.onLeaf) { onChange(qty + 1) }
    }
}

@Composable
private fun StepButton(label: String, size: Dp, bg: Color, fg: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = bg, modifier = Modifier.size(size)) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = fg, fontSize = (size.value * .46f).sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ChevronRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().clickable(
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick
        ).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(p.surfaceAlt), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(17.dp), tint = p.inkSoft)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = p.ink)
            if (subtitle != null) Text(subtitle, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = p.muted)
        }
        if (trailing != null) trailing()
        else Icon(Icons.Outlined.KeyboardArrowRight, null, Modifier.size(18.dp), tint = p.muted)
    }
}

@Composable
fun TinyCheck(checked: Boolean) {
    val p = Kasku.palette
    Box(
        Modifier.size(20.dp).clip(RoundedCornerShape(6.dp))
            .background(if (checked) p.leaf else p.surface)
            .border(1.dp, if (checked) p.leaf else p.line, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) Icon(Icons.Outlined.Check, null, Modifier.size(13.dp), tint = p.onLeaf)
    }
}

@Composable
fun AnimatedMoney(value: Long, style: TextStyle) {
    val p = Kasku.palette
    val animated by animateFloatAsState(
        targetValue = value.toFloat(), animationSpec = spring(dampingRatio = .85f, stiffness = 380f), label = "money"
    )
    Text(
        animated.toLong().asRupiah(),
        style = style, color = p.ink,
    )
}
