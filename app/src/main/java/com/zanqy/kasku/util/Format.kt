package com.zanqy.kasku.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val idLocale = Locale("id", "ID")

fun Long.asRupiah(): String {
    val neg = this < 0
    val v = kotlin.math.abs(this)
    val s = v.toString()
    val sb = StringBuilder()
    var c = 0
    for (i in s.indices.reversed()) {
        sb.append(s[i])
        c++
        if (c % 3 == 0 && i != 0) sb.append('.')
    }
    return (if (neg) "-Rp" else "Rp") + sb.reverse().toString()
}

fun Long.asPlainNumber(): String = asRupiah().removePrefix("Rp")

fun Double.asQty(): String {
    return if (this % 1.0 == 0.0) this.toLong().toString()
    else String.format(idLocale, "%.2f", this).trimEnd('0').trimEnd('.')
}

fun Long.asDate(pattern: String = "d MMM yyyy"): String =
    SimpleDateFormat(pattern, idLocale).format(Date(this))

fun Long.asTime(pattern: String = "HH:mm"): String =
    SimpleDateFormat(pattern, idLocale).format(Date(this))

fun Long.asDateTime(): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", idLocale).format(Date(this))

fun Long.asDayKey(): String =
    SimpleDateFormat("yyyy-MM-dd", idLocale).format(Date(this))

fun Long.asDayLabel(): String =
    SimpleDateFormat("EEE, d MMM", idLocale).format(Date(this))

fun startOfDay(millis: Long = System.currentTimeMillis()): Long {
    val c = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return c.timeInMillis
}

fun endOfDay(millis: Long = System.currentTimeMillis()): Long {
    val c = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    return c.timeInMillis
}

fun daysAgoStart(days: Int): Long {
    val c = Calendar.getInstance().apply {
        timeInMillis = startOfDay()
        add(Calendar.DAY_OF_YEAR, -days)
    }
    return c.timeInMillis
}

fun greeting(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h < 11 -> "Selamat pagi"
        h < 15 -> "Selamat siang"
        h < 19 -> "Selamat sore"
        else -> "Selamat malam"
    }
}

fun methodLabel(method: String): String = when (method) {
    "CASH" -> "Tunai"
    "QRIS" -> "QRIS"
    "TRANSFER" -> "Transfer"
    "BON" -> "Bon"
    else -> method
}

fun orderTypeLabel(type: String): String = when (type) {
    "DINE_IN" -> "Makan di tempat"
    "TAKEAWAY" -> "Dibungkus"
    "DELIVERY" -> "Diantar"
    else -> type
}

fun normalizePhone(raw: String): String = raw.filter { it.isDigit() || it == '+' }
