package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class RoomShoppingItem(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val isChecked: Boolean,
    val addedBy: String,
    val lastUpdated: Long,
    val isDeleted: Boolean = false
)
