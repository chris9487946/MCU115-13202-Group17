package com.example.usedcardealersvehicledatabase.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsedCarDao {
    /**
     * 查詢所有車輛
     */
    @Query("SELECT * FROM used_cars ORDER BY brand ASC")
    fun getAllCars(): Flow<List<UsedCar>>

    /**
     * 依「廠牌」或「車型」關鍵字進行搜尋/篩選
     */
    @Query("SELECT * FROM used_cars WHERE brand LIKE '%' || :query || '%' OR model LIKE '%' || :query || '%' ORDER BY brand ASC")
    fun searchCars(query: String): Flow<List<UsedCar>>

    /**
     * 依廠牌查詢單筆車輛（用於檢查 Primary Key 是否衝突）
     */
    @Query("SELECT * FROM used_cars WHERE brand = :brand LIMIT 1")
    suspend fun getCarByBrand(brand: String): UsedCar?

    /**
     * 取得目前車輛總筆數
     */
    @Query("SELECT COUNT(*) FROM used_cars")
    suspend fun getCarCount(): Int

    /**
     * 新增車輛資料
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCar(car: UsedCar)

    /**
     * 修改車輛資料
     */
    @Update
    suspend fun updateCar(car: UsedCar): Int

    /**
     * 刪除車輛資料
     */
    @Delete
    suspend fun deleteCar(car: UsedCar): Int
}
