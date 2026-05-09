package com.example.myapplication

import androidx.room.*

@Dao
interface AppDao {
    // --- ПОЛЬЗОВАТЕЛИ ---
    @Insert
    suspend fun registerUser(user: User)

    @Query("SELECT * FROM users WHERE login = :login AND password = :password LIMIT 1")
    suspend fun loginUser(login: String, password: String): User?

    // --- МАШИНЫ ---
    @Insert
    suspend fun insertCar(car: Car)

    @Query("SELECT * FROM cars")
    suspend fun getAllCars(): List<Car>

    // ФИЛЬТР ПО МАРКЕ
    @Query("SELECT * FROM cars WHERE brand = :brand")
    suspend fun getCarsByBrand(brand: String): List<Car>

    // ФИЛЬТР ПО МОДЕЛИ (если выбрана марка)
    @Query("SELECT * FROM cars WHERE brand = :brand AND model = :model")
    suspend fun getCarsByBrandAndModel(brand: String, model: String): List<Car>

    // Получить список уникальных марок для меню выбора
    @Query("SELECT DISTINCT brand FROM cars")
    suspend fun getUniqueBrands(): List<String>

    @Query("SELECT DISTINCT model FROM cars WHERE brand = :brand")
    suspend fun getModelsByBrand(brand: String): List<String>

    @Query("SELECT password FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getPasswordByPhone(phone: String): String?

    @Query("UPDATE cars SET isFavorite = :isFav WHERE id = :carId")
    suspend fun updateFavoriteStatus(carId: Int, isFav: Boolean)

    @Query("SELECT * FROM cars WHERE isFavorite = 1")
    suspend fun getFavoriteCars(): List<Car>

    @Query("UPDATE users SET login = :newLogin, phone = :newPhone WHERE id = :userId")
    suspend fun updateUser(userId: Int, newLogin: String, newPhone: String)

    @Query("UPDATE cars SET isFavorite = 0")
    suspend fun resetAllFavorites()

    // Добавить в избранное
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteCar)

    // Удалить из избранного
    @Query("DELETE FROM favorite_cars WHERE userId = :userId AND carId = :carId")
    suspend fun removeFavorite(userId: Int, carId: Int)

    // Проверить, в избранном ли машина у этого юзера
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_cars WHERE userId = :userId AND carId = :carId)")
    suspend fun isFavorite(userId: Int, carId: Int): Boolean

    // Получить список всех избранных машин для конкретного юзера
    @Query("""
    SELECT cars.* FROM cars 
    INNER JOIN favorite_cars ON cars.id = favorite_cars.carId 
    WHERE favorite_cars.userId = :userId
""")
    suspend fun getUserFavorites(userId: Int): List<Car>

}
