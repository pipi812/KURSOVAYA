package com.example.myapplication // ПРОВЕРЬ: имя пакета должно быть твоим!

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// 1. Добавляем FavoriteCar в список сущностей
// 2. Увеличиваем версию (version), так как мы изменили структуру базы
@Database(entities = [User::class, Car::class, FavoriteCar::class], version = 2)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    // Это удалит старую базу и создаст новую (версии 2),
                    // чтобы не было вылетов из-за изменения структуры
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
