package com.example.usedcardealersvehicledatabase.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UsedCar::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usedCarDao(): UsedCarDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "used_car_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * 每次資料庫開啟時檢查，若無任何資料則自動寫入 3 筆內建車輛資料
         */
        private class DatabaseCallback(
            private val context: Context
        ) : Callback() {

            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                seedDatabase()
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                seedDatabase()
            }

            private fun seedDatabase() {
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = getDatabase(context).usedCarDao()
                    if (dao.getCarCount() == 0) {
                        dao.insertCar(
                            UsedCar(
                                brand = "Toyota",
                                model = "Camry 2.5 Hybrid",
                                year = 2021,
                                price = 780000L
                            )
                        )
                        dao.insertCar(
                            UsedCar(
                                brand = "Honda",
                                model = "CR-V 1.5 VTi-S",
                                year = 2022,
                                price = 850000L
                            )
                        )
                        dao.insertCar(
                            UsedCar(
                                brand = "BMW",
                                model = "320i M Sport",
                                year = 2020,
                                price = 1450000L
                            )
                        )
                    }
                }
            }
        }
    }
}
