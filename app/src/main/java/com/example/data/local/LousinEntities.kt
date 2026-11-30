package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val perfumeId: String,
    val sizeMl: Int,
    val quantity: Int,
    val giftWrap: Boolean,
    val engravingText: String,
    val unitPriceMad: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val perfumeId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val customerName: String,
    val phone: String,
    val city: String,
    val address: String,
    val paymentMethod: String,
    val itemsSummary: String,
    val totalMad: Int,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)
