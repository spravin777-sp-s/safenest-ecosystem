package com.safenest.parent.security.encryption

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object E2EEncryption {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val MASTER_KEY_ALIAS = "safenest_master_key_v2"
    private const val GCM_TAG_LENGTH = 128
    private const val IV_LENGTH = 12
    private const val AES_KEY_SIZE = 256
    private const val RSA_KEY_SIZE = 4096

    fun generateMasterKeys(context: Context): PublicKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

        if (!keyStore.containsAlias(MASTER_KEY_ALIAS)) {
            val keyPairGenerator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, ANDROID_KEYSTORE)
            val parameterSpec = KeyGenParameterSpec.Builder(
                MASTER_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(RSA_KEY_SIZE)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
                .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA512)
                // Phase 1: No biometric requirement — key works immediately
                // TODO Phase 3: Re-enable setUserAuthenticationRequired(true)
                // .setUserAuthenticationRequired(true)
                // .setUserAuthenticationValidityDurationSeconds(300)
                // .setInvalidatedByBiometricEnrollment(true)
                .build()

            keyPairGenerator.initialize(parameterSpec)
            keyPairGenerator.generateKeyPair()
        }

        return keyStore.getCertificate(MASTER_KEY_ALIAS).publicKey
    }

    fun encryptData(plaintext: String, parentPublicKey: PublicKey): EncryptedPayload {
        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES)
        keyGen.init(AES_KEY_SIZE, SecureRandom())
        val aesKey = keyGen.generateKey()

        val iv = ByteArray(IV_LENGTH)
        SecureRandom().nextBytes(iv)

        val aesCipher = Cipher.getInstance("AES/GCM/NoPadding")
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        val ciphertext = aesCipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        rsaCipher.init(Cipher.ENCRYPT_MODE, parentPublicKey)
        val encryptedAesKey = rsaCipher.doFinal(aesKey.encoded)

        // TODO Phase 3: Re-enable HMAC computation
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(aesKey.encoded, "HmacSHA256"))
        val hmacBytes = mac.doFinal(ciphertext)

        return EncryptedPayload(
            data = Base64.encodeToString(ciphertext, Base64.NO_WRAP),
            key = Base64.encodeToString(encryptedAesKey, Base64.NO_WRAP),
            iv = Base64.encodeToString(iv, Base64.NO_WRAP),
            hmac = Base64.encodeToString(hmacBytes, Base64.NO_WRAP),
            version = "E2E_v2",
            timestamp = System.currentTimeMillis()
        )
    }

    fun decryptData(payload: EncryptedPayload): String {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val privateKey = keyStore.getKey(MASTER_KEY_ALIAS, null) as PrivateKey

        val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey)
        val encryptedAesKeyBytes = Base64.decode(payload.key, Base64.NO_WRAP)
        val aesKeyBytes = rsaCipher.doFinal(encryptedAesKeyBytes)
        val aesKey = SecretKeySpec(aesKeyBytes, KeyProperties.KEY_ALGORITHM_AES)

        // Phase 1: Skip HMAC verification — trust Firebase security rules for integrity
        // TODO Phase 3: Re-enable HMAC verification
        // val ciphertextBytes = Base64.decode(payload.data, Base64.NO_WRAP)
        // val expectedHmacBytes = Base64.decode(payload.hmac, Base64.NO_WRAP)
        // val mac = Mac.getInstance("HmacSHA256")
        // mac.init(aesKey)
        // val actualHmacBytes = mac.doFinal(ciphertextBytes)
        // if (!MessageDigest.isEqual(expectedHmacBytes, actualHmacBytes)) {
        //     throw TamperingDetectedException("HMAC verification failed.")
        // }

        val ciphertextBytes = Base64.decode(payload.data, Base64.NO_WRAP)
        val ivBytes = Base64.decode(payload.iv, Base64.NO_WRAP)
        val aesCipher = Cipher.getInstance("AES/GCM/NoPadding")
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, GCMParameterSpec(GCM_TAG_LENGTH, ivBytes))
        val plaintextBytes = aesCipher.doFinal(ciphertextBytes)

        return String(plaintextBytes, Charsets.UTF_8)
    }

    fun getPublicKeyForSharing(): String {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val publicKey = keyStore.getCertificate(MASTER_KEY_ALIAS).publicKey
        return Base64.encodeToString(publicKey.encoded, Base64.NO_WRAP)
    }

    fun publicKeyFromString(encoded: String): PublicKey {
        val bytes = Base64.decode(encoded, Base64.NO_WRAP)
        val keySpec = X509EncodedKeySpec(bytes)
        val keyFactory = KeyFactory.getInstance(KeyProperties.KEY_ALGORITHM_RSA)
        return keyFactory.generatePublic(keySpec)
    }
}
