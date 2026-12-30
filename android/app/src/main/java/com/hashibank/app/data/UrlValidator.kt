package com.hashibank.app.data

object UrlValidator {
  const val DEFAULT_SERVER_URL = "https://hashibank.vercel.app"

  private val localHosts = setOf("localhost", "127.0.0.1", "10.0.2.2")

  /**
   * Trims whitespace and trailing slashes, returning null if invalid.
   * Permits cleartext http:// only for local development hosts.
   */
  fun normalizeServerUrl(raw: String): String? {
    val trimmed = raw.trim().trimEnd('/')
    if (trimmed.isEmpty()) return null

    val lower = trimmed.lowercase()
    val scheme = when {
      lower.startsWith("https://") -> "https://"
      lower.startsWith("http://") -> "http://"
      else -> return null
    }

    val remainder = trimmed.substring(scheme.length)
    val hostPort = remainder.substringBefore('/')
    val host = hostPort.substringBefore(':').lowercase()
    if (host.isBlank() || host.contains(' ')) return null

    if (scheme == "http://" && host !in localHosts) {
      return null
    }

    return trimmed
  }
}
