package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserCardDao {

    @Query("SELECT * FROM user_cards ORDER BY scannedAtTimestamp DESC")
    fun getAllCards(): Flow<List<UserCardEntity>>

    @Query("SELECT * FROM user_cards WHERE status = :status ORDER BY scannedAtTimestamp DESC")
    fun getCardsByStatus(status: String): Flow<List<UserCardEntity>>

    @Query("SELECT * FROM user_cards WHERE instanceId = :instanceId LIMIT 1")
    suspend fun getCardById(instanceId: String): UserCardEntity?

    @Query("SELECT * FROM user_cards WHERE modelId = :modelId AND serialNumber = :serialNumber LIMIT 1")
    suspend fun findCardByModelAndSerial(modelId: String, serialNumber: String): UserCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: UserCardEntity)

    @Update
    suspend fun updateCard(card: UserCardEntity)

    @Delete
    suspend fun deleteCard(card: UserCardEntity)

    @Query("DELETE FROM user_cards WHERE instanceId = :instanceId")
    suspend fun deleteById(instanceId: String)

    @Query("DELETE FROM user_cards")
    suspend fun clearAllCards()
}
