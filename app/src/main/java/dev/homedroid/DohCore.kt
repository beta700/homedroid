package dev.homedroid

import java.util.Base64

/**
 * Shared pieces of the DNS-over-HTTPS endpoint that Tailscale Serve publishes on the tailnet
 * name. DoH requests arrive either as `POST /dns-query` with an `application/dns-message`
 * body, or as `GET /dns-query?dns=<base64url>`.
 */
object DohCore {
    const val PATH = "/dns-query"
    const val CONTENT_TYPE = "application/dns-message"

    /** Decodes the GET form's base64url value (padding optional). Null when it isn't valid. */
    fun decodeQuery(value: String?): ByteArray? {
        val v = value?.takeIf { it.isNotBlank() } ?: return null
        return try {
            Base64.getUrlDecoder().decode(v)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /** DNS messages are at least a 12-byte header; cap the size so a bad body can't be huge. */
    fun isQuery(bytes: ByteArray?): Boolean = bytes != null && bytes.size >= 12 && bytes.size <= 4096
}
