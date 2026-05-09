package com.example.myapplication // ПРОВЕРЬ: имя пакета должно быть твоим!

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class CarAdapter(
    private val cars: List<Car>,
    private val isFavoriteScreen: Boolean = false
) : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgLogo: ImageView = view.findViewById(R.id.img_car)
        val txtName: TextView = view.findViewById(R.id.txt_car_name)
        val txtPrice: TextView = view.findViewById(R.id.txt_car_price)
        val btnMore: TextView = view.findViewById(R.id.btn_more_info)
        val btnOrder: Button = view.findViewById(R.id.btn_order_item)
        val imgHeart: ImageView = view.findViewById(R.id.img_favorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val car = cars[position]
        val mainActivity = holder.itemView.context as MainActivity
        val db = AppDatabase.getDatabase(mainActivity)
        val userId = mainActivity.getCurrentUserId() // Получаем ID текущего юзера

        // 1. Базовая информация
        holder.txtName.text = "${car.brand} ${car.model}"
        holder.txtPrice.text = car.price

        // 2. Логотип
        val imageId = mainActivity.resources.getIdentifier(car.imageName, "drawable", mainActivity.packageName)
        if (imageId != 0) holder.imgLogo.setImageResource(imageId)

        // 3. ЛОГИКА ЛИЧНОГО ИЗБРАННОГО
        mainActivity.lifecycleScope.launch {
            // Проверяем в таблице-связке, лайкнул ли этот юзер эту машину
            val isFav = db.appDao().isFavorite(userId, car.id)

            // Ставим иконку
            holder.imgHeart.setImageResource(if (isFav) R.drawable.ic_heart else R.drawable.ic_heart_outline)

            // Обработка клика по сердечку
            holder.imgHeart.setOnClickListener {
                mainActivity.lifecycleScope.launch {
                    val currentlyFav = db.appDao().isFavorite(userId, car.id)
                    if (currentlyFav) {
                        // Если уже в избранном — удаляем связь
                        db.appDao().removeFavorite(userId, car.id)
                        holder.imgHeart.setImageResource(R.drawable.ic_heart_outline)
                    } else {
                        // Если нет — добавляем в личный список
                        db.appDao().addFavorite(FavoriteCar(userId, car.id))
                        holder.imgHeart.setImageResource(R.drawable.ic_heart)
                    }

                    // Если мы на экране "Избранное" — обновляем список мгновенно
                    if (isFavoriteScreen) {
                        mainActivity.showFavoritesScreen()
                    }
                }
            }
        }

        // 4. Кнопки Подробнее и Заказать
        holder.btnMore.setOnClickListener {
            mainActivity.showDetailsScreen(car)
        }

        holder.btnOrder.setOnClickListener {
            // Передаем флаг, чтобы знать, куда возвращаться из заявки
            mainActivity.showRequestScreen(car, isFavoriteScreen)
        }
    }

    override fun getItemCount() = cars.size
}
