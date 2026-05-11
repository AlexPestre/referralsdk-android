package com.referralsdk.models

import org.json.JSONObject

data class ReferralCodeResponse(
    val objectId: String,
    val code: String,
    val referrerId: String,
    val status: String,
    val createdAt: String?,
) {
    companion object {
        fun fromJson(json: JSONObject) = ReferralCodeResponse(
            objectId  = json.getString("objectId"),
            code      = json.getString("code"),
            referrerId = json.getString("referrerId"),
            status    = json.getString("status"),
            createdAt = json.optString("createdAt").takeIf { it.isNotEmpty() },
        )
    }
}
