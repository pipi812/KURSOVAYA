package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class Car(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brand: String,
    val model: String,
    val price: String,
    val imageName: String,
    val fullImageName: String, // А это БОЛЬШОЕ фото для деталей
    // Новые подробные поля:
    val year: String,
    val engine: String,    // например, "2.0 л / 245 л.с. / Бензин"
    val transmission: String, // "Автомат" или "Механика"
    val drive: String,     // "Полный", "Задний", "Передний"
    val description: String, // Большой текст описания
    var isFavorite: Boolean = false
)
