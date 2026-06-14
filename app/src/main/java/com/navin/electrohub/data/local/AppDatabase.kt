package com.navin.electrohub.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.navin.electrohub.data.local.dao.BannerDao
import com.navin.electrohub.data.local.dao.CategoryDao
import com.navin.electrohub.data.local.dao.ProductDao
import com.navin.electrohub.data.local.dao.RecentlyViewedDao
import com.navin.electrohub.data.local.dao.WishlistDao
import com.navin.electrohub.data.local.entity.BannerEntity
import com.navin.electrohub.data.local.entity.CategoryEntity
import com.navin.electrohub.data.local.entity.ProductEntity
import com.navin.electrohub.data.local.entity.RecentlyViewedEntity
import com.navin.electrohub.data.local.entity.WishlistEntity

@Database(
    entities = [
        ProductEntity::class,
        CategoryEntity::class,
        WishlistEntity::class,
        RecentlyViewedEntity::class,
        BannerEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun recentlyViewedDao(): RecentlyViewedDao
    abstract fun bannerDao(): BannerDao

    companion object {
        const val DATABASE_NAME = "electrohub.db"
    }
}
