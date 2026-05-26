package com.example.data.network

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CloudShoppingItem(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val quantity: Double = 1.0,
    val unit: String = "buc",
    val isChecked: Boolean = false,
    val addedBy: String = "Anonim",
    val lastUpdated: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
