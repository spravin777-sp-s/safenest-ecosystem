package com.safenest.parent.security.encryption

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class EncryptedPayload(
    val data: String,
    val key: String,
    val iv: String,
    val hmac: String,
    val version: String,
    val timestamp: Long
) : Parcelable
