package com.referralsdk

import android.content.Context
import com.referralsdk.internal.ApiClient
import com.referralsdk.internal.DeviceIdStore
import com.referralsdk.internal.HmacHelper
import com.referralsdk.internal.JsonBuilder
import com.referralsdk.models.RedeemResponse
import com.referralsdk.models.ReferralCodeResponse
import com.referralsdk.models.ReferralResponse
import org.json.JSONObject

// ── Exceptions ────────────────────────────────────────────────────────────────

sealed class ReferralSDKException(message: String) : Exception(message) {
    object NotConfigured : ReferralSDKException(
        "ReferralSDK not configured. Call ReferralSDK.configure() first."
    )
    object InvalidURL : ReferralSDKException("Invalid server URL.")
    class NetworkError(msg: String) : ReferralSDKException("Network error: $msg")
    class ServerError(msg: String)  : ReferralSDKException("Server error: $msg")
    class HttpError(code: Int)      : ReferralSDKException("HTTP error $code")
}

// ── Main SDK class ────────────────────────────────────────────────────────────

/**
 * Main ReferralSDK client.
 *
 * Configure once at app startup:
 * ```kotlin
 * ReferralSDK.configure(
 *     context,
 *     ReferralSDK.Configuration(
 *         apiKeyPublic = "YOUR_PUBLIC_KEY",
 *         hmacSecret   = "YOUR_HMAC_SECRET"
 *     )
 * )
 * ```
 */
class ReferralSDK private constructor(
    private val config: Configuration,
    context: Context,
) {

    // ── Configuration ─────────────────────────────────────────────────────────

    data class Configuration(
        val apiKeyPublic: String,
        val hmacSecret: String,
        /** API proxy URL. Do not change unless testing locally. */
        val serverURL: String = "https://api.referralsdk.com",
    )

    // ── Internal ──────────────────────────────────────────────────────────────

    private val appContext = context.applicationContext
    private val apiClient  = ApiClient(config.serverURL)

    private fun buildPayload(bodyJson: String): Map<String, Any> {
        val (signature, timestamp) = HmacHelper.sign(bodyJson, config.hmacSecret)
        val payload = mutableMapOf<String, Any>(
            "apiKeyPublic" to config.apiKeyPublic,
            "signature"    to signature,
            "timestamp"    to timestamp,
        )
        val body = JSONObject(bodyJson)
        for (key in body.keys()) {
            payload[key] = body.get(key)
        }
        return payload
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Generates (or retrieves) the referral code for a user.
     *
     * @param referrerId  Opaque referrer identifier (your user ID)
     * @param programId   ObjectId of the referral programme
     * @param customCode  Optional custom code (e.g. "ALEX25")
     */
    suspend fun generateReferralCode(
        referrerId: String,
        programId: String,
        customCode: String? = null,
    ): ReferralCodeResponse {
        val bodyJson = JsonBuilder.generateCode(referrerId, programId, customCode)
        return apiClient.call("generateReferralCode", buildPayload(bodyJson)) {
            ReferralCodeResponse.fromJson(it)
        }
    }

    /**
     * Validates a referral code entered by a new user.
     *
     * @param code      Code typed or extracted from a deep link
     * @param refereeId Opaque identifier of the new user
     * @param deviceId  Stable device identifier (auto-generated if null)
     */
    suspend fun redeemReferralCode(
        code: String,
        refereeId: String,
        deviceId: String? = null,
    ): RedeemResponse {
        val resolvedDeviceId = deviceId ?: DeviceIdStore.getDeviceId(appContext)
        val bodyJson = JsonBuilder.redeemCode(code, refereeId, resolvedDeviceId)
        return apiClient.call("redeemReferralCode", buildPayload(bodyJson)) {
            RedeemResponse.fromJson(it)
        }
    }

    /**
     * Creates a direct referral (without a code).
     *
     * @param referrerId      Opaque referrer identifier
     * @param refereeId       Opaque referee identifier
     * @param programId       ObjectId of the referral programme
     * @param metadata        Optional data (plan, amount…)
     * @param idempotencyKey  Key to prevent duplicate submissions
     */
    suspend fun createReferral(
        referrerId: String,
        refereeId: String,
        programId: String,
        metadata: Map<String, Any>? = null,
        idempotencyKey: String? = null,
    ): ReferralResponse {
        val bodyJson = JsonBuilder.createReferral(
            referrerId, refereeId, programId, metadata, idempotencyKey
        )
        return apiClient.call("createReferral", buildPayload(bodyJson)) {
            ReferralResponse.fromJson(it)
        }
    }

    // ── Companion (singleton) ─────────────────────────────────────────────────

    companion object {
        @Volatile private var instance: ReferralSDK? = null

        /** Returns the configured SDK instance. Throws if not yet configured. */
        val shared: ReferralSDK
            get() = instance ?: throw ReferralSDKException.NotConfigured

        /**
         * Configures the SDK. Call once in Application.onCreate() or MainActivity.onCreate().
         */
        @JvmStatic
        fun configure(context: Context, configuration: Configuration): ReferralSDK =
            instance ?: synchronized(this) {
                instance ?: ReferralSDK(configuration, context).also { instance = it }
            }
    }
}
