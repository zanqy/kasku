package com.zanqy.kasku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.data.Txn
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.asTime
import com.zanqy.kasku.util.methodLabel

@Composable
fun Avatar(name: String, size: Dp = 38.dp) {
    val p = Kasku.palette
    val initials = name.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifBlank { "K" }
    Box(
        Modifier.size(size).clip(CircleShape).background(p.ink),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = (size.value * .36f).sp, color = if (p.isDark) p.bg else p.surface)
    }
}

@Composable
fun TxnRow(txn: Txn, onClick: () -> Unit) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().clickable(
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick
        ).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(p.surfaceAlt),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(txn.createdAt.asTime(), fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = p.inkSoft)
            Text(txn.method.take(1), fontFamily = FontFamily.Serif, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.leaf)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                txn.code, style = MaterialTheme.typography.titleSmall, color = p.ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${methodLabel(txn.method)} · ${txn.itemSummary()}",
                style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(txn.total.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
            if (txn.status == "REFUND") StatusPill("refund", StatusTone.Bad)
            else if (txn.status == "REFUNDED") StatusPill("dibatalkan", StatusTone.Bad)
        }
    }
}

fun Txn.itemSummary(): String {
    return if (status == "REFUND") "pengembalian" else "lunas"
}

@Composable
fun ProductRow(product: Product, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().clickable(
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick
        ).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(if (product.categoryName != null) p.surfaceAlt else p.line),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                product.name.take(1).uppercase(), fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.leaf,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(product.name, style = MaterialTheme.typography.titleSmall, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                buildString {
                    append(product.categoryName ?: "Tanpa kategori")
                    append(" · stok ")
                    append(product.stock.asQty())
                    append(' ')
                    append(product.unit)
                },
                style = MaterialTheme.typography.bodySmall, color = if (product.minStock > 0 && product.stock <= product.minStock) p.danger else p.muted,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) trailing()
        else Text(product.price.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
    }
}

@Composable
fun MetricTile(label: String, value: String, modifier: Modifier = Modifier, accent: Color? = null) {
    val p = Kasku.palette
    Surface(
        modifier = modifier, shape = RoundedCornerShape(14.dp), color = p.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, p.line),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.muted)
            Spacer(Modifier.size(4.dp))
            Text(
                value, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                color = accent ?: p.ink, maxLines = 1,
            )
        }
    }
}

@Composable
fun IconAction(icon: ImageVector, label: String, tint: Color, bg: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(16.dp), color = bg,
    ) {
        Column(
            Modifier.padding(vertical = 14.dp, horizontal = 12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(tint.copy(alpha = if (tint == Kasku.palette.onLeaf) .16f else .12f)),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, Modifier.size(17.dp), tint = tint) }
            Spacer(Modifier.size(8.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 1)
        }
    }
}
