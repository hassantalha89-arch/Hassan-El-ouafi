package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CartItemEntity::class, WishlistEntity::class, OrderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LousinDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: LousinDatabase? = null

        fun getInstance(context: Context): LousinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LousinDatabase::class.java,
                    "lousin_boutique.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
