package com.referralsdk.internal

import org.json.JSONObject

internal object JsonBuilder {

    private fun escape(s: String): String = s
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")

    fun generateCode(referrerId: String, programId: String, customCode: String?): String {
        var s = """{"referrerId":"${escape(referrerId)}","programId":"${escape(programId)}""""
        if (customCode != null) s += ""","customCode":"${escape(customCode)}""""
        return "$s}"
    }

    fun redeemCode(code: String, refereeId: String, deviceId: String?): String {
        var s = """{"code":"${escape(code)}","refereeId":"${escape(refereeId)}""""
        if (deviceId != null) s += ""","deviceId":"${escape(deviceId)}""""
        return "$s}"
    }

    fun createReferral(
        referrerId: String,
        refereeId: String,
        programId: String,
        metadata: Map<String, Any>?,
        idempotencyKey: String?,
    ): String {
        var s = """{"referrerId":"${escape(referrerId)}","refereeId":"${escape(refereeId)}","programId":"${escape(programId)}""""
        if (metadata != null) s += ""","metadata":${JSONObject(metadata)}"""
        if (idempotencyKey != null) s += ""","idempotencyKey":"${escape(idempotencyKey)}""""
        return "$s}"
    }
}
