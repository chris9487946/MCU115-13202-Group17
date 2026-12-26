package com.example.majorcitytemp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.Locale

class MainActivity : AppCompatActivity() {

    data class WeatherResponse(val main: MainData, val name: String)
    data class MainData(val temp: Double, val humidity: Int)

    private data class City(val query: String, val displayName: String)

    // The 19 locations specified in the assignment.
    private val cities = listOf(
        City("New Taipei City", "新北市"),
        City("Taoyuan", "桃園市"),
        City("Hsinchu", "新竹市"),
        City("Miaoli", "苗栗縣（苗栗市）"),
        City("Taichung", "台中市"),
        City("Changhua", "彰化縣（彰化市）"),
        City("Nantou", "南投縣（南投市）"),
        City("Douliu", "雲林縣（斗六市）"),
        City("Chiayi", "嘉義市"),
        City("Tainan", "台南市"),
        City("Kaohsiung", "高雄市"),
        City("Pingtung", "屏東縣（屏東市）"),
        City("Yilan", "宜蘭縣（宜蘭市）"),
        City("Hualien", "花蓮縣（花蓮市）"),
        City("Taitung", "台東縣（台東市）"),
        City("Keelung", "基隆市"),
        City("Magong", "澎湖縣（馬公市）"),
        City("Jincheng", "金門縣（金城鎮）"),
        City("Nangan", "連江縣（南竿）")
    )

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val citySpinner = findViewById<Spinner>(R.id.spCity)
        val cityNames = cities.map { it.displayName }
        citySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cityNames
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        findViewById<Button>(R.id.btnGetTemp).setOnClickListener {
            fetchWeather(cities[citySpinner.selectedItemPosition])
        }
    }

    private fun fetchWeather(city: City) {
        val apiKey = getString(R.string.open_weather_api_key)
        if (apiKey.isBlank()) {
            showAlertDialog("需要 API Key", "請在 MainActivity.kt 的 apiKey 欄位填入 OpenWeatherMap API key。")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val result = try {
                val url = "https://api.openweathermap.org/data/2.5/weather?q=${city.query}&appid=$apiKey&units=metric"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        "查詢失敗（錯誤代碼：${response.code}）"
                    } else {
                        val body = response.body?.string()
                        if (body.isNullOrBlank()) {
                            "目前沒有天氣資料"
                        } else {
                            val weather = Gson().fromJson(body, WeatherResponse::class.java)
                            "城市：${city.displayName}\n溫度：${String.format(Locale.getDefault(), "%.1f", weather.main.temp)}°C\n濕度：${weather.main.humidity}%"
                        }
                    }
                }
            } catch (e: IOException) {
                "網路連線失敗：${e.message ?: "請檢查網路連線"}"
            } catch (e: Exception) {
                "天氣資料讀取失敗"
            }

            withContext(Dispatchers.Main) {
                showAlertDialog("Weather Result - ${city.displayName}", result)
            }
        }
    }

    private fun showAlertDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("確定", null)
            .show()
    }
}
