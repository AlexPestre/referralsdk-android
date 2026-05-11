package com.referralsdk.models

import org.json.JSONObject

data class ReferralResponse(
    val objectId: String,
    val referrerId: String,
    val refereeId: String,
    val status: String,
    val platform: String?,
    val duplicate: Boolean?,
    val createdAt: String?,
) {
    companion object {
        fun fromJson(json: JSONObject) = ReferralResponse(
            objectId   = json.getString("objectId"),
            referrerId = json.getString("referrerId"),
            refereeId  = json.getString("refereeId"),
            status     = json.getString("status"),
            platform   = json.optString("platform").takeIf { it.isNotEmpty() },
            duplicate  = if (json.has("duplicate")) json.getBoolean("duplicate") else null,
            createdAt  = json.optString("createdAt").takeIf { it.isNotEmpty() },
        )
    }
}
