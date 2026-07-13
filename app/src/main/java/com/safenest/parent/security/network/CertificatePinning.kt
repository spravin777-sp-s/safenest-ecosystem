package com.safenest.parent.security.network

import com.safenest.parent.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

// TODO Phase 3: Add real certificate pins
// Generate pins with: openssl s_client -servername <host> -connect <host>:443 < /dev/null 2>/dev/null | openssl x509 -pubkey -noout | openssl pkey -pubin -outform der | openssl dgst -sha256 -binary | openssl enc -base64
object CertificatePinning {

    fun buildSecureOkHttpClient(): OkHttpClient {
        // Phase 1: No certificate pinning — placeholder pins would block all network
        // TODO Phase 3: Add real certificate pins and re-enable CertificatePinner
        // val pinner = CertificatePinner.Builder()
        //     .add("*.firebaseio.com", FIREBASE_PIN)
        //     .add("*.googleapis.com", GOOGLE_PIN)
        //     .add("*.firebaseapp.com", FIREBASE_PIN)
        //     .add("*.cloudinary.com", CLOUDINARY_PIN)
        //     .add("*.agora.io", AGORA_PIN)
        //     .build()

        val versionInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("X-SafeNest-Version", BuildConfig.VERSION_NAME)
                .build()
            chain.proceed(request)
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            // .certificatePinner(pinner) // Phase 1: disabled
            .addInterceptor(versionInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}
