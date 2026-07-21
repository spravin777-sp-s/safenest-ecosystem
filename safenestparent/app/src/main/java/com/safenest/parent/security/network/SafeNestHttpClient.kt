package com.safenest.parent.security.network

import okhttp3.OkHttpClient

object SafeNestHttpClient {
    val instance: OkHttpClient by lazy {
        CertificatePinning.buildSecureOkHttpClient()
    }
}
