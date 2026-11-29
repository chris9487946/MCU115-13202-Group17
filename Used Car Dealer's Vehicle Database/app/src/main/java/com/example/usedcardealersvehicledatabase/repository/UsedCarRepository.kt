package com.example.usedcardealersvehicledatabase.repository

import com.example.usedcardealersvehicledatabase.data.UsedCar
import com.example.usedcardealersvehicledatabase.data.UsedCarDao
import kotlinx.coroutines.flow.Flow

class UsedCarRepository(private val dao: UsedCarDao) {

    fun getAllCars(): Flow<List<UsedCar>> = dao.getAllCars()

    fun searchCars(query: String): Flow<List<UsedCar>> {
        return if (query.isBlank()) {
            dao.getAllCars()
        } else {
            dao.searchCars(query.trim())
        }
    }

    /**
     * 新增車輛，若 Primary Key (brand) 已存在則明確回傳錯誤訊息，防止 crash
     */
    suspend fun insertCar(car: UsedCar): Result<Unit> {
        return try {
            val existing = dao.getCarByBrand(car.brand)
            if (existing != null) {
                Result.failure(IllegalArgumentException("廠牌「${car.brand}」已存在資料庫中！不可重複新增。"))
            } else {
                dao.insertCar(car)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCar(car: UsedCar): Result<Unit> {
        return try {
            dao.updateCar(car)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCar(car: UsedCar): Result<Unit> {
        return try {
            dao.deleteCar(car)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
