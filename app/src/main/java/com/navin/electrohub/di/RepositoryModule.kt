package com.navin.electrohub.di

import com.navin.electrohub.data.repository.CategoryRepositoryImpl
import com.navin.electrohub.data.repository.ProductRepositoryImpl
import com.navin.electrohub.data.repository.RecentlyViewedRepositoryImpl
import com.navin.electrohub.data.repository.StoreRepositoryImpl
import com.navin.electrohub.data.repository.WishlistRepositoryImpl
import com.navin.electrohub.domain.repository.CategoryRepository
import com.navin.electrohub.domain.repository.ProductRepository
import com.navin.electrohub.domain.repository.RecentlyViewedRepository
import com.navin.electrohub.domain.repository.StoreRepository
import com.navin.electrohub.domain.repository.WishlistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindWishlistRepository(impl: WishlistRepositoryImpl): WishlistRepository

    @Binds
    @Singleton
    abstract fun bindStoreRepository(impl: StoreRepositoryImpl): StoreRepository

    @Binds
    @Singleton
    abstract fun bindRecentlyViewedRepository(
        impl: RecentlyViewedRepositoryImpl,
    ): RecentlyViewedRepository
}
