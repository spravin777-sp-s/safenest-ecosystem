package com.safenest.parent.services

import android.util.Base64
import org.json.JSONObject
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object LiveKitTokenGenerator {
    fun generateToken(
        apiKey: String,
        apiSecret: String,
        roomName: String,
        identity: String,
        isPublisher: Boolean
    ): String {
        val header = JSONObject().apply {
            put("alg", "HS256")
            put("typ", "JWT")
        }.toString()

        val payload = JSONObject().apply {
            put("iss", apiKey)
            put("sub", identity)
            put("nbf", System.currentTimeMillis() / 1000 - 60)
            put("exp", System.currentTimeMillis() / 1000 + 3600)
            put("video", JSONObject().apply {
                put("room", roomName)
                put("roomJoin", true)
                if (isPublisher) {
                    put("canPublish", true)
                    put("canPublishData", true)
                    put("canSubscribe", false)
                } else {
                    put("canPublish", false)
                    put("canPublishData", false)
                    put("canSubscribe", true)
                }
            })
        }.toString()

        val base64Header = Base64.encodeToString(header.toByteArray(), Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        val base64Payload = Base64.encodeToString(payload.toByteArray(), Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)

        val dataToSign = "$base64Header.$base64Payload"

        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(apiSecret.toByteArray(), "HmacSHA256"))
        val signatureBytes = mac.doFinal(dataToSign.toByteArray())
        val base64Signature = Base64.encodeToString(signatureBytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)

        return "$dataToSign.$base64Signature"
    }
}
