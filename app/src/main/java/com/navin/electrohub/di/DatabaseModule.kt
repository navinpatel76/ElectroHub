package com.navin.electrohub.di

import android.content.Context
import androidx.room.Room
import com.navin.electrohub.data.local.AppDatabase
import com.navin.electrohub.data.local.dao.BannerDao
import com.navin.electrohub.data.local.dao.CategoryDao
import com.navin.electrohub.data.local.dao.ProductDao
import com.navin.electrohub.data.local.dao.RecentlyViewedDao
import com.navin.electrohub.data.local.dao.WishlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME,
    ).fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao = database.productDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideWishlistDao(database: AppDatabase): WishlistDao = database.wishlistDao()

    @Provides
    fun provideRecentlyViewedDao(database: AppDatabase): RecentlyViewedDao =
        database.recentlyViewedDao()

    @Provides
    fun provideBannerDao(database: AppDatabase): BannerDao = database.bannerDao()
}
