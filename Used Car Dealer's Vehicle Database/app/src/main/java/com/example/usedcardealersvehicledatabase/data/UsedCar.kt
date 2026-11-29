package com.example.usedcardealersvehicledatabase.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 舊車商車輛 Entity (資料表: used_cars)
 *
 * @param brand 車子廠牌 (Primary Key, 主鍵不可重複)
 * @param model 車型 (不可為空)
 * @param year 年份 (不可為空)
 * @param price 價格 (單位：新台幣 元，不可為空)
 */
@Entity(tableName = "used_cars")
data class UsedCar(
    @PrimaryKey
    @ColumnInfo(name = "brand")
    val brand: String,

    @ColumnInfo(name = "model")
    val model: String,

    @ColumnInfo(name = "year")
    val year: Int,

    @ColumnInfo(name = "price")
    val price: Long
)
