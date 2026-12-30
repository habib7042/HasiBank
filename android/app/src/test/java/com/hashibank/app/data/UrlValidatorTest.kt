package com.hashibank.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlValidatorTest {
  @Test
  fun normalizeServerUrl_stripsTrailingSlashAndWhitespace() {
    assertEquals(
      "https://hashibank.vercel.app",
      UrlValidator.normalizeServerUrl("  https://hashibank.vercel.app///  "),
    )
  }

  @Test
  fun normalizeServerUrl_allowsHttpForLocalHostsOnly() {
    assertEquals("http://localhost:3000", UrlValidator.normalizeServerUrl("http://localhost:3000/"))
    assertEquals("http://10.0.2.2:3000", UrlValidator.normalizeServerUrl("http://10.0.2.2:3000"))
    assertEquals("http://127.0.0.1:8080", UrlValidator.normalizeServerUrl("http://127.0.0.1:8080"))
    assertNull(UrlValidator.normalizeServerUrl("http://example.com"))
  }

  @Test
  fun normalizeServerUrl_rejectsMissingSchemeOrBlank() {
    assertNull(UrlValidator.normalizeServerUrl(""))
    assertNull(UrlValidator.normalizeServerUrl("hashibank.vercel.app"))
    assertNull(UrlValidator.normalizeServerUrl("ftp://example.com"))
  }
}
