package com.zanqy.kasku.data

import android.content.Context
import android.content.SharedPreferences
import com.zanqy.kasku.util.asDayKey

class Prefs(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("kasku_prefs", Context.MODE_PRIVATE)

    var storeName: String
        get() = sp.getString("store_name", "Kasku") ?: "Kasku"
        set(v) = sp.edit().putString("store_name", v).apply()
    var storeAddress: String
        get() = sp.getString("store_address", "") ?: ""
        set(v) = sp.edit().putString("store_address", v).apply()
    var storePhone: String
        get() = sp.getString("store_phone", "") ?: ""
        set(v) = sp.edit().putString("store_phone", v).apply()
    var taxEnabled: Boolean
        get() = sp.getBoolean("tax_enabled", false)
        set(v) = sp.edit().putBoolean("tax_enabled", v).apply()
    var taxPercent: Int
        get() = sp.getInt("tax_percent", 11)
        set(v) = sp.edit().putInt("tax_percent", v).apply()
    var receiptFooter: String
        get() = sp.getString("receipt_footer", "Terima kasih sudah mampir.") ?: "Terima kasih sudah mampir."
        set(v) = sp.edit().putString("receipt_footer", v).apply()
    var requireShift: Boolean
        get() = sp.getBoolean("require_shift", true)
        set(v) = sp.edit().putBoolean("require_shift", v).apply()
    var roundTo100: Boolean
        get() = sp.getBoolean("round_100", false)
        set(v) = sp.edit().putBoolean("round_100", v).apply()

    var showLogo: Boolean
        get() = sp.getBoolean("rc_show_logo", true)
        set(v) = sp.edit().putBoolean("rc_show_logo", v).apply()
    var showAddress: Boolean
        get() = sp.getBoolean("rc_show_address", true)
        set(v) = sp.edit().putBoolean("rc_show_address", v).apply()
    var showCashier: Boolean
        get() = sp.getBoolean("rc_show_cashier", true)
        set(v) = sp.edit().putBoolean("rc_show_cashier", v).apply()
    var showDiscount: Boolean
        get() = sp.getBoolean("rc_show_discount", true)
        set(v) = sp.edit().putBoolean("rc_show_discount", v).apply()
    var showPayment: Boolean
        get() = sp.getBoolean("rc_show_payment", true)
        set(v) = sp.edit().putBoolean("rc_show_payment", v).apply()
    var showFooter: Boolean
        get() = sp.getBoolean("rc_show_footer", true)
        set(v) = sp.edit().putBoolean("rc_show_footer", v).apply()
    var paper80: Boolean
        get() = sp.getBoolean("rc_paper80", false)
        set(v) = sp.edit().putBoolean("rc_paper80", v).apply()
    var autoCut: Boolean
        get() = sp.getBoolean("rc_auto_cut", true)
        set(v) = sp.edit().putBoolean("rc_auto_cut", v).apply()

    var sessionUserId: Long
        get() = sp.getLong("session_user", -1L)
        set(v) = sp.edit().putLong("session_user", v).apply()
    var sessionName: String
        get() = sp.getString("session_name", "") ?: ""
        set(v) = sp.edit().putString("session_name", v).apply()
    var sessionRole: String
        get() = sp.getString("session_role", "") ?: ""
        set(v) = sp.edit().putString("session_role", v).apply()

    fun saveStore(s: StoreSettings) {
        storeName = s.storeName
        storeAddress = s.address
        storePhone = s.phone
        taxEnabled = s.taxEnabled
        taxPercent = s.taxPercent
        receiptFooter = s.receiptFooter
        requireShift = s.requireShift
        roundTo100 = s.roundTo100
        showLogo = s.showLogo
        showAddress = s.showAddress
        showCashier = s.showCashier
        showDiscount = s.showDiscount
        showPayment = s.showPayment
        showFooter = s.showFooter
        paper80 = s.paper80
        autoCut = s.autoCut
    }

    fun store(): StoreSettings = StoreSettings(
        storeName = storeName,
        address = storeAddress,
        phone = storePhone,
        taxEnabled = taxEnabled,
        taxPercent = taxPercent,
        receiptFooter = receiptFooter,
        requireShift = requireShift,
        roundTo100 = roundTo100,
        cashierName = sessionName,
        showLogo = showLogo,
        showAddress = showAddress,
        showCashier = showCashier,
        showDiscount = showDiscount,
        showPayment = showPayment,
        showFooter = showFooter,
        paper80 = paper80,
        autoCut = autoCut,
    )

    fun hasOwner(): Boolean = sp.getBoolean("has_owner", false)
    fun markOwner() = sp.edit().putBoolean("has_owner", true).apply()
    fun clearOwner() = sp.edit().putBoolean("has_owner", false).apply()

    fun login(id: Long, name: String, role: String) {
        sessionUserId = id
        sessionName = name
        sessionRole = role
    }

    fun logout() {
        sessionUserId = -1L
        sessionName = ""
        sessionRole = ""
    }

    fun backedUpOn(): String = sp.getString("backup_on", "") ?: ""
    fun markBackup() = sp.edit().putString("backup_on", System.currentTimeMillis().asDayKey()).apply()
}
