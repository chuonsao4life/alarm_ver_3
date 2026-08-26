package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AlarmDao
import com.example.data.local.dao.CityDao
import com.example.data.local.entity.AlarmEntity
import com.example.data.local.entity.CityEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [AlarmEntity::class, CityEntity::class],
    version = 3,
    exportSchema = false
)
abstract class ClockDatabase : RoomDatabase() {

    abstract fun alarmDao(): AlarmDao
    abstract fun cityDao(): CityDao

    companion object {
        @Volatile
        private var INSTANCE: ClockDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): ClockDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClockDatabase::class.java,
                    "clock_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(ClockDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class ClockDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.alarmDao(), database.cityDao())
                }
            }
        }

        private suspend fun populateInitialData(alarmDao: AlarmDao, cityDao: CityDao) {
            // Initial Cities matching design.md
            val defaultCities = listOf(
                CityEntity(cityName = "Hanoi", timeZoneId = "Asia/Ho_Chi_Minh", orderIndex = 0),
                CityEntity(cityName = "New York", timeZoneId = "America/New_York", orderIndex = 1),
                CityEntity(cityName = "London", timeZoneId = "Europe/London", orderIndex = 2),
                CityEntity(cityName = "Tokyo", timeZoneId = "Asia/Tokyo", orderIndex = 3)
            )
            cityDao.insertAll(defaultCities)

            // Initial Alarms matching design.md
            val defaultAlarms = listOf(
                AlarmEntity(hour = 7, minute = 0, repeatDays = "ALL", label = "Morning", isEnabled = true),
                AlarmEntity(hour = 8, minute = 30, repeatDays = "WEEKDAY", label = "Work", isEnabled = true),
                AlarmEntity(hour = 9, minute = 0, repeatDays = "WEEKEND", label = "Relax", isEnabled = false),
                AlarmEntity(hour = 18, minute = 45, repeatDays = "ALL", label = "Evening", isEnabled = true)
            )
            alarmDao.insertAll(defaultAlarms)
        }
    }
}
