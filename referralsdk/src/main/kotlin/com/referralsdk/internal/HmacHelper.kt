package com.referralsdk.internal

import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

internal object HmacHelper {

    /** Signs the JSON body and returns (signature, timestamp). */
    fun sign(bodyJson: String, hmacSecret: String): Pair<String, String> {
        val timestamp = (System.currentTimeMillis() / 1000L).toString()

        // SHA-256 hash of the body
        val bodyHash = MessageDigest.getInstance("SHA-256")
            .digest(bodyJson.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        // HMAC-SHA256 of "{timestamp}.POST.{bodyHash}"
        val message = "$timestamp.POST.$bodyHash"
        val mac = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(hmacSecret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        }
        val signature = mac.doFinal(message.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        return Pair(signature, timestamp)
    }
}
