package com.example.myapplication // ПРОВЕРЬ пакет!

import androidx.room.Entity

@Entity(tableName = "favorite_cars", primaryKeys = ["userId", "carId"])
data class FavoriteCar(
    val userId: Int,
    val carId: Int
)

