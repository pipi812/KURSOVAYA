package com.example.myapplication // ПРОВЕРЬ: имя пакета должно быть твоим!

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // Глобальные переменные
    var currentUser: User? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_form)

        db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            val carDao = db.appDao()
            // Наполнение базы 12-ю машинами с ПОЛНЫМИ характеристиками
            if (carDao.getAllCars().isEmpty()) {
                val cars = listOf(
                    Car(brand = "Audi", model = "A6", price = "5 200 000 ₽", imageName = "logo_audi", fullImageName = "img_audi_a6", year = "2022", engine = "2.0 л / 245 л.с.", transmission = "Робот", drive = "Полный", description = "Бизнес-седан с идеальным балансом комфорта."),
                    Car(brand = "Audi", model = "Q7", price = "9 500 000 ₽", imageName = "logo_audi", fullImageName = "img_audi_q7", year = "2023", engine = "3.0 л / 249 л.с.", transmission = "АКПП", drive = "Полный", description = "Полноразмерный кроссовер для больших путешествий."),
                    Car(brand = "Audi", model = "RS6", price = "15 000 000 ₽", imageName = "logo_audi", fullImageName = "img_audi_rs6", year = "2023", engine = "4.0 л / 600 л.с.", transmission = "АКПП", drive = "Полный", description = "Суперкар. Разгон до 100 км/ч за 3.6 сек."),
                    Car(brand = "BMW", model = "M5", price = "9 000 000 ₽", imageName = "logo_bmw", fullImageName = "img_bmw_m5", year = "2021", engine = "4.4 л / 600 л.с.", transmission = "АКПП", drive = "Полный", description = "Бизнес-атлет с гоночным характером."),
                    Car(brand = "BMW", model = "X5", price = "8 500 000 ₽", imageName = "logo_bmw", fullImageName = "img_bmw_x5", year = "2022", engine = "3.0 л / 340 л.с.", transmission = "АКПП", drive = "Полный", description = "Лидер в классе кроссоверов."),
                    Car(brand = "BMW", model = "3 Series", price = "4 500 000 ₽", imageName = "logo_bmw", fullImageName = "img_bmw_3series", year = "2022", engine = "2.0 л / 184 л.с.", transmission = "АКПП", drive = "Задний", description = "Классика драйверского удовольствия."),
                    Car(brand = "Mercedes", model = "S-Class", price = "14 000 000 ₽", imageName = "logo_mercedes", fullImageName = "img_mercedes_sclass", year = "2023", engine = "3.0 л / 367 л.с.", transmission = "АКПП", drive = "Полный", description = "Эталон роскоши."),
                    Car(brand = "Mercedes", model = "E-Class", price = "6 000 000 ₽", imageName = "logo_mercedes", fullImageName = "img_mercedes_eclass", year = "2022", engine = "2.0 л / 197 л.с.", transmission = "АКПП", drive = "Полный", description = "Интеллектуальный седан."),
                    Car(brand = "Mercedes", model = "G-Class", price = "25 000 000 ₽", imageName = "logo_mercedes", fullImageName = "img_mercedes_gclass", year = "2023", engine = "4.0 л / 585 л.с.", transmission = "АКПП", drive = "Полный", description = "Внедорожная легенда."),
                    Car(brand = "Toyota", model = "Crown", price = "7 777 777 ₽", imageName = "logo_toyota", fullImageName = "img_toyota_crown", year = "2023", engine = "2.5 л / 234 л.с.", transmission = "Вариатор", drive = "Полный", description = "Японский эксклюзив."),
                    Car(brand = "Toyota", model = "Camry", price = "4 200 000 ₽", imageName = "logo_toyota", fullImageName = "img_toyota_camry", year = "2022", engine = "2.5 л / 200 л.с.", transmission = "АКПП", drive = "Передний", description = "Легенда надежности."),
                    Car(brand = "Toyota", model = "Land Cruiser", price = "11 000 000 ₽", imageName = "logo_toyota", fullImageName = "img_toyota_landcruiser", year = "2022", engine = "3.3 л / 299 л.с.", transmission = "АКПП", drive = "Полный", description = "Король дорог.")
                )
                cars.forEach { carDao.insertCar(it) }
            }
            delay(1500)
            showLoginScreen()
        }
    }

    // Вспомогательная функция для Адаптера
    fun getCurrentUserId(): Int = currentUser?.id ?: 0

    // --- РЕГИСТРАЦИЯ И ВХОД ---

    private fun showRegistrationScreen() {
        setContentView(R.layout.registration_form)
        val logF = findViewById<EditText>(R.id.reg_login)
        val passF = findViewById<EditText>(R.id.reg_password)
        val confF = findViewById<EditText>(R.id.reg_password_confirm)
        val phoneF = findViewById<EditText>(R.id.reg_phone)
        phoneF?.addTextChangedListener(PhoneMaskWatcher(phoneF))

        findViewById<Button>(R.id.btn_register_submit)?.setOnClickListener {
            val login = logF.text.toString()
            val pass = passF.text.toString()
            val conf = confF.text.toString()
            val phone = phoneF.text.toString()

            if (login.length < 3 || pass.length < 3 || pass != conf || phone.length < 18) {
                Toast.makeText(this, "Проверьте корректность данных!", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    db.appDao().registerUser(User(login = login, password = pass, phone = phone))
                    Toast.makeText(this@MainActivity, "Регистрация успешна!", Toast.LENGTH_SHORT).show()
                    showLoginScreen()
                }
            }
        }
    }

    fun showLoginScreen() {
        setContentView(R.layout.login_form)
        val logF = findViewById<EditText>(R.id.login_user)
        val passF = findViewById<EditText>(R.id.login_password)
        findViewById<Button>(R.id.btn_login_submit)?.setOnClickListener {
            lifecycleScope.launch {
                val user = db.appDao().loginUser(logF.text.toString(), passF.text.toString())
                if (user != null) { currentUser = user; showCatalogScreen() }
                else Toast.makeText(this@MainActivity, "Ошибка входа", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btn_open_registration)?.setOnClickListener { showRegistrationScreen() }
        findViewById<TextView>(R.id.txt_forgot_password)?.setOnClickListener { showForgotPasswordScreen() }
    }

    // --- ГЛАВНАЯ (КАТАЛОГ) ---

    fun showCatalogScreen() {
        setContentView(R.layout.main_catalog_form)
        val rv = findViewById<RecyclerView>(R.id.recycler_cars)
        rv?.layoutManager = LinearLayoutManager(this)

        val brandF = findViewById<TextView>(R.id.spinner_brand)
        val modelF = findViewById<TextView>(R.id.spinner_model)
        val cityText = findViewById<TextView>(R.id.txt_location_city)

        refreshFilteredList(rv, null, null)

        findViewById<ImageView>(R.id.btn_back_catalog)?.setOnClickListener { showProfileScreen() }

        brandF?.setOnClickListener { v ->
            val p = PopupMenu(this, v)
            listOf("Все марки", "Audi", "BMW", "Mercedes", "Toyota").forEach { p.menu.add(it) }
            p.setOnMenuItemClickListener {
                brandF.text = it.title; modelF?.text = "Модель ⌄"
                val b = if (it.title == "Все марки") null else it.title.toString()
                refreshFilteredList(rv, b, null); true
            }
            p.show()
        }

        modelF?.setOnClickListener { v ->
            val curB = brandF?.text.toString()
            if (curB == "Марка ⌄" || curB == "Все марки") Toast.makeText(this, "Выберите марку", Toast.LENGTH_SHORT).show()
            else lifecycleScope.launch {
                val p = PopupMenu(this@MainActivity, v)
                p.menu.add("Все модели")
                db.appDao().getModelsByBrand(curB).forEach { p.menu.add(it) }
                p.setOnMenuItemClickListener {
                    modelF.text = it.title; val m = if (it.title == "Все модели") null else it.title.toString()
                    refreshFilteredList(rv, curB, m); true
                }
                p.show()
            }
        }

        cityText?.setOnClickListener { view ->
            val p = PopupMenu(this, view)
            listOf("Москва", "Санкт-Петербург", "Краснодар").forEach { p.menu.add(it) }
            p.setOnMenuItemClickListener { cityText.text = "${it.title} ✎"; true }
            p.show()
        }

        findViewById<ImageView>(R.id.nav_profile)?.setOnClickListener { showProfileScreen() }
        findViewById<ImageView>(R.id.btn_open_favorites)?.setOnClickListener { showFavoritesScreen() }
    }

    private fun refreshFilteredList(rv: RecyclerView?, b: String?, m: String?) {
        lifecycleScope.launch {
            val list = when {
                b != null && m != null -> db.appDao().getCarsByBrandAndModel(b, m)
                b != null -> db.appDao().getCarsByBrand(b)
                else -> db.appDao().getAllCars()
            }
            rv?.adapter = CarAdapter(list, false)
        }
    }

    // --- ЛИЧНОЕ ИЗБРАННОЕ ---

    fun showFavoritesScreen() {
        setContentView(R.layout.favorites_form)
        val rv = findViewById<RecyclerView>(R.id.recycler_favorites)
        rv?.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            // ТЕПЕРЬ БЕРЕМ ИМЕННО ЛИЧНЫЙ СПИСОК ЮЗЕРА
            val favs = db.appDao().getUserFavorites(currentUser?.id ?: 0)
            rv?.adapter = CarAdapter(favs, true)
        }

        findViewById<Button>(R.id.btn_call)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:88005553535")
            startActivity(intent)
        }
        findViewById<FrameLayout>(R.id.nav_home_fav)?.setOnClickListener { showCatalogScreen() }
        findViewById<FrameLayout>(R.id.nav_profile_fav)?.setOnClickListener { showProfileScreen() }
        findViewById<ImageView>(R.id.btn_back_fav)?.setOnClickListener { showCatalogScreen() }
    }

    // --- ПРОФИЛЬ, ДЕТАЛИ, ЗАЯВКА ---

    fun showProfileScreen() {
        setContentView(R.layout.profile_form)
        findViewById<TextView>(R.id.profile_login)?.text = currentUser?.login
        findViewById<TextView>(R.id.profile_phone)?.text = currentUser?.phone
        findViewById<ImageView>(R.id.btn_back_from_profile)?.setOnClickListener { currentUser = null; showLoginScreen() }
        findViewById<FrameLayout>(R.id.btn_home_from_profile)?.setOnClickListener { showCatalogScreen() }
        findViewById<ImageView>(R.id.btn_edit_profile)?.setOnClickListener { showEditProfileScreen() }
    }

    fun showDetailsScreen(car: Car) {
        setContentView(R.layout.details_form)
        findViewById<TextView>(R.id.txt_detail_name)?.text = "${car.brand} ${car.model}"

        val fullInfo = """
            • Год выпуска: ${car.year}
            • Двигатель: ${car.engine}
            • Трансмиссия: ${car.transmission}
            • Привод: ${car.drive}
            
            Описание:
            ${car.description}
            
            Дополнительно:
            Гарантия юридической чистоты. Доступен кредит и Trade-in.
        """.trimIndent()

        findViewById<TextView>(R.id.txt_detail_specs)?.text = fullInfo
        val img = findViewById<ImageView>(R.id.detail_car_image)
        val id = resources.getIdentifier(car.fullImageName, "drawable", packageName)
        if (id != 0) img?.setImageResource(id)
        findViewById<ImageView>(R.id.btn_back)?.setOnClickListener { showCatalogScreen() }
    }

    fun showRequestScreen(car: Car, fromFav: Boolean) {
        setContentView(R.layout.request_form)
        findViewById<EditText>(R.id.req_car_name)?.setText("${car.brand} ${car.model}")
        val nameIn = findViewById<EditText>(R.id.req_user_name)
        val phoneIn = findViewById<EditText>(R.id.req_user_phone)
        phoneIn?.addTextChangedListener(PhoneMaskWatcher(phoneIn))

        findViewById<Button>(R.id.btn_send_request)?.setOnClickListener {
            val name = nameIn.text.toString().trim()
            val phone = phoneIn.text.toString().trim()
            if (name.isEmpty() || phone.length < 18) {
                Toast.makeText(this, "Заполните обязательные поля (*)", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Заявка отправлена!", Toast.LENGTH_LONG).show()
                if (fromFav) showFavoritesScreen() else showCatalogScreen()
            }
        }
        findViewById<ImageView>(R.id.btn_back_request)?.setOnClickListener { if (fromFav) showFavoritesScreen() else showCatalogScreen() }
    }

    private fun showEditProfileScreen() {
        setContentView(R.layout.profile_edit_form)
        val edLog = findViewById<EditText>(R.id.edit_profile_login)
        val edPhone = findViewById<EditText>(R.id.edit_profile_phone)
        edLog.setText(currentUser?.login); edPhone.setText(currentUser?.phone)
        edPhone.addTextChangedListener(PhoneMaskWatcher(edPhone))
        findViewById<Button>(R.id.btn_save_profile)?.setOnClickListener {
            val nL = edLog.text.toString(); val nP = edPhone.text.toString()
            if (nL.length >= 3 && nP.length >= 18) {
                lifecycleScope.launch {
                    currentUser?.let {
                        db.appDao().updateUser(it.id, nL, nP)
                        currentUser = it.copy(login = nL, phone = nP)
                        showProfileScreen()
                    }
                }
            }
        }
        findViewById<TextView>(R.id.btn_cancel_edit)?.setOnClickListener { showProfileScreen() }
    }

    private fun showForgotPasswordScreen() {
        setContentView(R.layout.forgot_password_form)
        val phoneF = findViewById<EditText>(R.id.forgot_phone_input)
        phoneF?.addTextChangedListener(PhoneMaskWatcher(phoneF))
        findViewById<Button>(R.id.btn_recover_password)?.setOnClickListener {
            lifecycleScope.launch {
                val p = db.appDao().getPasswordByPhone(phoneF.text.toString())
                Toast.makeText(this@MainActivity, if (p != null) "Пароль: $p" else "Не найден", Toast.LENGTH_LONG).show()
            }
        }
        findViewById<TextView>(R.id.btn_back_to_login)?.setOnClickListener { showLoginScreen() }
    }
}

// --- КЛАСС ДЛЯ МАСКИ ТЕЛЕФОНА ---
class PhoneMaskWatcher(private val et: EditText) : TextWatcher {
    private var updating = false
    override fun afterTextChanged(s: Editable?) {
        if (updating) return
        updating = true
        val str = s.toString().replace(Regex("[^\\d]"), "")
        val res = StringBuilder()
        var idx = if (str.startsWith("7") || str.startsWith("8")) 1 else 0
        val mask = "+7 (###) ###-##-##"
        for (m in mask) {
            if (m != '#') res.append(m)
            else if (idx < str.length) res.append(str[idx++]) else break
        }
        et.setText(res.toString()); et.setSelection(res.length); updating = false
    }
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
}
