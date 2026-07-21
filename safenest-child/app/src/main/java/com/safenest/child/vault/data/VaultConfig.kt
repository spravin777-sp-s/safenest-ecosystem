package com.safenest.child.vault.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_config")
data class VaultConfigEntity(
    @PrimaryKey val id: Int = 1,
    val pinHash: String,  // SHA-256 of the PIN set by parent
    val vaultEnabled: Boolean = true
)
