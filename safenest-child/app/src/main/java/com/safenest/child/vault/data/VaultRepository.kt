package com.safenest.child.vault.data

import com.safenest.child.core.data.local.SafeNestDatabase
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultRepository @Inject constructor(
    private val database: SafeNestDatabase
) {
    private val vaultDao = database.vaultDao()

    suspend fun getPin(): String? {
        return vaultDao.getPinHash()
    }

    suspend fun verifyPin(input: String): Boolean {
        val storedHash = getPin() ?: return false
        val inputHash = hashPin(input)
        return storedHash == inputHash
    }

    suspend fun syncPinFromSupabase() {
        // Implementation for syncing from Supabase
        // This is a placeholder since we don't have the Supabase implementation details here
    }

    private fun hashPin(pin: String): String {
        val bytes = pin.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}
