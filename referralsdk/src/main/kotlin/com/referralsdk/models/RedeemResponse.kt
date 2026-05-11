package com.referralsdk.models

import org.json.JSONObject

data class RedeemResponse(
    val valid: Boolean,
    val result: String,
    val message: String?,
    val referral: ReferralDetail?,
) {
    data class ReferralDetail(
        val objectId: String,
        val referrerId: String,
        val refereeId: String,
        val status: String,
        val platform: String?,
    )

    companion object {
        fun fromJson(json: JSONObject): RedeemResponse {
            val referralJson = if (json.has("referral")) json.getJSONObject("referral") else null
            return RedeemResponse(
                valid    = json.getBoolean("valid"),
                result   = json.getString("result"),
                message  = json.optString("message").takeIf { it.isNotEmpty() },
                referral = referralJson?.let {
                    ReferralDetail(
                        objectId   = it.getString("objectId"),
                        referrerId = it.getString("referrerId"),
                        refereeId  = it.getString("refereeId"),
                        status     = it.getString("status"),
                        platform   = it.optString("platform").takeIf { p -> p.isNotEmpty() },
                    )
                },
            )
        }
    }
}
