package com.webview.browser

import java.net.IDN
import java.net.URI
import java.net.URISyntaxException

private val explicitScheme = Regex("^[A-Za-z][A-Za-z0-9+.-]*://")

internal fun normalizeWebUrl(input: String): String? {
    val value = input.trim()
    if (value.isEmpty() || value.any { it.isWhitespace() || it.isISOControl() }) return null

    val prefix = explicitScheme.find(value)?.value
    val scheme = prefix?.removeSuffix("://")?.lowercase() ?: "https"
    if (scheme != "http" && scheme != "https") return null

    val url = "$scheme://${value.drop(prefix?.length ?: 0)}"
    return try {
        val uri = URI(url)
        val authority = uri.rawAuthority ?: return null
        val hostAndPort = authority.substringAfterLast('@')
        if (hostAndPort.endsWith(':')) return null

        val host = hostAndPort.substringBefore(':')
        val asciiUri = if (host.any { it.code > 127 }) {
            val asciiHost = IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES)
            val hostStart = scheme.length + 3 + authority.length - hostAndPort.length
            URI(url.replaceRange(hostStart, hostStart + host.length, asciiHost))
        } else {
            uri
        }.parseServerAuthority()

        if (asciiUri.host == null || (asciiUri.port != -1 && asciiUri.port !in 1..65535)) return null
        asciiUri.toASCIIString()
    } catch (_: URISyntaxException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
