package com.navin.electrohub.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.navin.electrohub.data.local.entity.RecentlyViewedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyViewedDao {

    @Query("SELECT * FROM recently_viewed ORDER BY viewedAt DESC LIMIT :limit")
    fun getRecentlyViewed(limit: Int = 10): Flow<List<RecentlyViewedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: RecentlyViewedEntity)

    @Query(
        """
        DELETE FROM recently_viewed
        WHERE productId NOT IN (
            SELECT productId FROM recently_viewed
            ORDER BY viewedAt DESC
            LIMIT 20
        )
        """,
    )
    suspend fun pruneOld()

    @Query("DELETE FROM recently_viewed")
    suspend fun clearAll()
}
