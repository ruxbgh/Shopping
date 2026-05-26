package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_items WHERE isDeleted = 0 ORDER BY isChecked ASC, lastUpdated DESC")
    fun getAllActiveItemsFlow(): Flow<List<RoomShoppingItem>>

    @Query("SELECT * FROM shopping_items WHERE isDeleted = 0 ORDER BY isChecked ASC, lastUpdated DESC")
    suspend fun getAllActiveItems(): List<RoomShoppingItem>

    @Query("SELECT * FROM shopping_items")
    suspend fun getAllItemsWithDeleted(): List<RoomShoppingItem>

    @Query("SELECT * FROM shopping_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: String): RoomShoppingItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: RoomShoppingItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(items: List<RoomShoppingItem>)

    @Query("UPDATE shopping_items SET isChecked = :isChecked, lastUpdated = :lastUpdated WHERE id = :id")
    suspend fun updateCheckStatus(id: String, isChecked: Boolean, lastUpdated: Long)

    @Query("UPDATE shopping_items SET isDeleted = 1, lastUpdated = :lastUpdated WHERE id = :id")
    suspend fun softDeleteItem(id: String, lastUpdated: Long)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun hardDeleteItem(id: String)

    @Query("DELETE FROM shopping_items")
    suspend fun clearAll()
}
