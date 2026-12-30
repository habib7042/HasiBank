package com.hashibank.app.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
  private val symbols = DecimalFormatSymbols(Locale.US).apply {
    groupingSeparator = ','
    decimalSeparator = '.'
  }
  private val amountFormat = DecimalFormat("#,##0.00", symbols)
  private val dateDisplayFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)

  val months: List<String> = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
  )

  fun currentMonthName(date: LocalDate = LocalDate.now()): String {
    return months[date.monthValue - 1]
  }

  fun currentYearString(date: LocalDate = LocalDate.now()): String {
    return date.year.toString()
  }

  fun normalizeZero(value: Double): Double {
    return if (abs(value) < 0.0001) 0.0 else value
  }

  fun formatBalance(amount: Double, includeDebtSuffix: Boolean = false): String {
    val normalized = normalizeZero(amount)
    val formatted = "৳${amountFormat.format(abs(normalized))}"
    return when {
      normalized < 0.0 && includeDebtSuffix -> "$formatted (Debt)"
      normalized < 0.0 -> "-$formatted"
      else -> formatted
    }
  }

  fun formatSignedTransaction(amount: Double): String {
    val normalized = normalizeZero(amount)
    val formatted = "৳${amountFormat.format(abs(normalized))}"
    return if (normalized >= 0.0) "+$formatted" else "-$formatted"
  }

  fun formatIsoDate(isoString: String): String {
    if (isoString.isBlank()) return "—"
    return runCatching {
      val instant = Instant.parse(isoString)
      instant.atZone(ZoneId.systemDefault()).toLocalDate().format(dateDisplayFormat)
    }.getOrElse {
      isoString.take(10)
    }
  }

  fun parsePositiveAmount(raw: String): Double? {
    val trimmed = raw.trim().replace(",", "")
    val parsed = trimmed.toDoubleOrNull() ?: return null
    return if (parsed > 0.0 && parsed.isFinite()) parsed else null
  }
}
