package com.example.model

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.NumberFormat
import java.util.Locale

data class StoreCurrency(
  val code: String,
  val country: String,
  val symbol: String,
  val multiplierFromPhp: Double,
  val decimals: Int = 2,
) {
  val displayLabel: String get() = "$code - $country ($symbol)"
  val activeLabel: String get() = "$country · $code ($symbol)"

  fun formatAmount(phpAmount: Double, compactMillions: Boolean = false): String {
    val converted = phpAmount * multiplierFromPhp
    if (compactMillions && converted >= 10_000.0) {
      val k = converted / 1_000.0
      return if (k == k.toLong().toDouble()) "$symbol${k.toLong()}K"
      else "$symbol${String.format(Locale.US, "%.1f", k)}K"
    }
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
      minimumFractionDigits = decimals
      maximumFractionDigits = decimals
    }
    return "$symbol${nf.format(converted)}"
  }
}

val supportedCurrencies = listOf(
  StoreCurrency("PHP", "Philippines", "₱", 1.0, 2),
  StoreCurrency("USD", "United States", "$", 1.0 / 56.0, 2),
  StoreCurrency("EUR", "Eurozone", "€", 1.0 / 61.0, 2),
  StoreCurrency("GBP", "United Kingdom", "£", 1.0 / 71.0, 2),
  StoreCurrency("JPY", "Japan", "¥", 2.65, 0),
  StoreCurrency("KRW", "South Korea", "₩", 24.5, 0),
  StoreCurrency("SGD", "Singapore", "S$", 1.0 / 42.0, 2),
  StoreCurrency("MYR", "Malaysia", "RM", 1.0 / 12.6, 2),
  StoreCurrency("IDR", "Indonesia", "Rp", 280.0, 0),
  StoreCurrency("THB", "Thailand", "฿", 0.61, 2),
  StoreCurrency("VND", "Vietnam", "₫", 450.0, 0),
  StoreCurrency("AUD", "Australia", "A$", 1.0 / 36.5, 2),
  StoreCurrency("CNY", "China", "¥", 0.128, 2),
  StoreCurrency("HKD", "Hong Kong", "HK$", 0.138, 2),
  StoreCurrency("TWD", "Taiwan", "NT$", 0.57, 0),
  StoreCurrency("AED", "United Arab Emirates", "د.إ", 0.065, 2),
  StoreCurrency("SAR", "Saudi Arabia", "﷼", 0.067, 2),
  StoreCurrency("CHF", "Switzerland", "CHF", 0.0156, 2),
  StoreCurrency("SEK", "Sweden", "kr", 0.188, 2),
  StoreCurrency("NOK", "Norway", "kr", 0.192, 2),
  StoreCurrency("DKK", "Denmark", "kr", 0.122, 2),
  StoreCurrency("PLN", "Poland", "zł", 0.071, 2),
  StoreCurrency("TRY", "Turkey", "₺", 0.61, 2),
  StoreCurrency("NZD", "New Zealand", "NZ$", 0.030, 2),
  StoreCurrency("ZAR", "South Africa", "R", 0.32, 2),
  StoreCurrency("ARS", "Argentina", "$", 17.5, 2),
  StoreCurrency("CLP", "Chile", "$", 16.8, 0),
  StoreCurrency("COP", "Colombia", "$", 74.0, 0),
  StoreCurrency("EGP", "Egypt", "E£", 0.88, 2),
  StoreCurrency("NGN", "Nigeria", "₦", 28.0, 2),
  StoreCurrency("PKR", "Pakistan", "Rs", 4.95, 0),
  StoreCurrency("BDT", "Bangladesh", "৳", 2.12, 2),
)

data class AppSettingsData(
  val showRobloxPlusBadge: Boolean = false,
  val showVerifiedBadge: Boolean = false,
  val showDeveloperBadge: Boolean = false,
  val robuxBalanceInput: String = "0",
  val currencyCode: String = "PHP",
  val isDarkMode: Boolean = true,
) {
  val enabledBadgeCount: Int
    get() = listOf(showRobloxPlusBadge, showVerifiedBadge, showDeveloperBadge).count { it }

  val currency: StoreCurrency
    get() = supportedCurrencies.firstOrNull { it.code == currencyCode } ?: supportedCurrencies.first()

  val exactRobuxLong: Long?
    get() {
      val trimmed = robuxBalanceInput.trim().removeSuffix("+").trim()
      if (trimmed.isEmpty()) return 0L
      val normalized = trimmed.uppercase(Locale.US).replace(",", "")
      val numericPart = normalized.dropLast(1).toDoubleOrNull()
      val expanded = when {
        numericPart != null && normalized.endsWith("K") -> numericPart * 1_000.0
        numericPart != null && normalized.endsWith("M") -> numericPart * 1_000_000.0
        numericPart != null && normalized.endsWith("B") -> numericPart * 1_000_000_000.0
        numericPart != null && normalized.endsWith("T") -> numericPart * 1_000_000_000_000.0
        else -> normalized.toDoubleOrNull()
      }
      return if (expanded != null && expanded >= 0.0 && expanded <= 9_000_000_000_000_000.0) {
        expanded.toLong()
      } else {
        null
      }
    }

  val navbarRobuxDisplay: String
    get() {
      val trimmed = robuxBalanceInput.trim()
      if (trimmed.isEmpty()) return "0"
      val upper = trimmed.uppercase(Locale.US)
      if (upper.endsWith("+")) return trimmed
      if (upper.endsWith("K") || upper.endsWith("M") || upper.endsWith("B") || upper.endsWith("T")) {
        return "$trimmed+"
      }
      val exact = exactRobuxLong
      if (exact != null && exact >= 1_000L) {
        return when {
          exact >= 1_000_000_000_000L -> "${exact / 1_000_000_000_000L}T+"
          exact >= 1_000_000_000L -> "${exact / 1_000_000_000L}B+"
          exact >= 1_000_000L -> "${exact / 1_000_000L}M+"
          else -> "${exact / 1_000L}K+"
        }
      }
      return trimmed
    }

  val exactRobuxDisplay: String
    get() {
      val trimmed = robuxBalanceInput.trim()
      if (trimmed.isEmpty()) return "0"
      val exact = exactRobuxLong
      return if (exact != null) {
        NumberFormat.getIntegerInstance(Locale.US).format(exact)
      } else {
        trimmed
      }
    }

  fun deductRobux(amount: Int): AppSettingsData {
    val current = exactRobuxLong ?: return this
    val updated = (current - amount.toLong()).coerceAtLeast(0L)
    return copy(robuxBalanceInput = updated.toString())
  }

  fun addRobux(amount: Long): AppSettingsData {
    val current = exactRobuxLong ?: 0L
    val updated = (current + amount).coerceAtLeast(0L)
    return copy(robuxBalanceInput = updated.toString())
  }
}

class AppSettingsRepository(context: Context) {
  private val prefs = context.getSharedPreferences("roblox_ui_settings", Context.MODE_PRIVATE)

  var settings by mutableStateOf(load())
    private set

  private fun load(): AppSettingsData {
    return AppSettingsData(
      showRobloxPlusBadge = prefs.getBoolean("badge_plus", false),
      showVerifiedBadge = prefs.getBoolean("badge_verified", false),
      showDeveloperBadge = prefs.getBoolean("badge_dev", false),
      robuxBalanceInput = prefs.getString("robux_balance", "0") ?: "0",
      currencyCode = prefs.getString("currency_code", "PHP") ?: "PHP",
      isDarkMode = prefs.getBoolean("is_dark_mode", true),
    )
  }

  fun update(newSettings: AppSettingsData) {
    settings = newSettings
    prefs.edit()
      .putBoolean("badge_plus", newSettings.showRobloxPlusBadge)
      .putBoolean("badge_verified", newSettings.showVerifiedBadge)
      .putBoolean("badge_dev", newSettings.showDeveloperBadge)
      .putString("robux_balance", newSettings.robuxBalanceInput.ifBlank { "0" })
      .putString("currency_code", newSettings.currencyCode)
      .putBoolean("is_dark_mode", newSettings.isDarkMode)
      .apply()
  }
}
