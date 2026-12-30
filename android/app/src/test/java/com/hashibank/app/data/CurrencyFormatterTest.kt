package com.hashibank.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyFormatterTest {
  @Test
  fun formatBalance_positiveWithGrouping() {
    assertEquals("৳12,500.50", CurrencyFormatter.formatBalance(12500.5))
  }

  @Test
  fun formatBalance_negativeZeroNormalized() {
    assertEquals("৳0.00", CurrencyFormatter.formatBalance(-0.0))
  }

  @Test
  fun formatBalance_negativeWithAndWithoutDebtSuffix() {
    assertEquals("-৳1,250.00", CurrencyFormatter.formatBalance(-1250.0, includeDebtSuffix = false))
    assertEquals("৳1,250.00 (Debt)", CurrencyFormatter.formatBalance(-1250.0, includeDebtSuffix = true))
  }

  @Test
  fun formatSignedTransaction_depositAndWithdrawal() {
    assertEquals("+৳500.00", CurrencyFormatter.formatSignedTransaction(500.0))
    assertEquals("-৳300.25", CurrencyFormatter.formatSignedTransaction(-300.25))
  }

  @Test
  fun parsePositiveAmount_rejectsInvalidValues() {
    assertNull(CurrencyFormatter.parsePositiveAmount(""))
    assertNull(CurrencyFormatter.parsePositiveAmount("0"))
    assertNull(CurrencyFormatter.parsePositiveAmount("-50"))
    assertNull(CurrencyFormatter.parsePositiveAmount("abc"))
    assertEquals(1500.75, CurrencyFormatter.parsePositiveAmount("1,500.75")!!, 0.0001)
  }

  @Test
  fun formatIsoDate_handlesValidAndBlank() {
    assertEquals("—", CurrencyFormatter.formatIsoDate(""))
    val formatted = CurrencyFormatter.formatIsoDate("2026-12-21T10:15:00Z")
    assertEquals(true, formatted.contains("2026"))
  }
}
