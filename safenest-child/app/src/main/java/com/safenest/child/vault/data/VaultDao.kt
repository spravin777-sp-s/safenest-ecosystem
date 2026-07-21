package com.safenest.child.vault.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface VaultDao {
    @Query("SELECT pinHash FROM vault_config WHERE id = 1 LIMIT 1")
    suspend fun getPinHash(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVaultConfig(config: VaultConfigEntity)
}
