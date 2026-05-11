package com.referralsdk.internal

import com.referralsdk.ReferralSDKException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal class ApiClient(private val serverUrl: String) {

    suspend fun <T> call(
        function: String,
        payload: Map<String, Any>,
        deserialize: (JSONObject) -> T,
    ): T = withContext(Dispatchers.IO) {
        val url = URL("$serverUrl/functions/$function")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-RK-Platform", "android")
            connection.doOutput = true
            connection.connectTimeout = 15_000
            connection.readTimeout    = 15_000

            val body = JSONObject(payload).toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val statusCode = connection.responseCode
            val responseText = try {
                connection.inputStream.bufferedReader().readText()
            } catch (_: Exception) {
                connection.errorStream?.bufferedReader()?.readText() ?: ""
            }

            val json = JSONObject(responseText)

            if (json.has("error")) {
                throw ReferralSDKException.ServerError(json.getString("error"))
            }
            if (json.has("result")) {
                val result = json.get("result")
                val resultJson = if (result is JSONObject) result
                                 else JSONObject(result.toString())
                return@withContext deserialize(resultJson)
            }
            if (statusCode != 200) {
                throw ReferralSDKException.HttpError(statusCode)
            }

            deserialize(json)
        } catch (e: ReferralSDKException) {
            throw e
        } catch (e: Exception) {
            throw ReferralSDKException.NetworkError(e.message ?: "Unknown error")
        } finally {
            connection.disconnect()
        }
    }
}
