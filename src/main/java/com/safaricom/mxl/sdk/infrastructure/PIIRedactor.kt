package com.safaricom.mxl.sdk.infrastructure

import android.net.Uri

class PIIRedactor {
    private val emailPattern = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
    private val phonePattern = Regex("\\+?[0-9]{10,15}")

    fun redact(text: String): String {
        var redacted = text
        redacted = emailPattern.replace(redacted, "[EMAIL]")
        redacted = phonePattern.replace(redacted, "[PHONE]")
        return redacted
    }

    fun redactUrl(url: String): String {
        return try {
            val uri = Uri.parse(url)
            if (uri.query != null) {
                url.replace("?${uri.query}", "?redacted=true")
            } else {
                url
            }
        } catch (e: Exception) {
            "[REDACTED_URL]"
        }
    }

    fun redactMap(map: Map<String, Any>): Map<String, Any> {
        return map.mapValues { (_, value) ->
            if (value is String) redact(value) else value
        }
    }
}
