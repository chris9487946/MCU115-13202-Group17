package com.example.majorcityweather

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

class MainActivity : Activity() {

    private val executor = Executors.newSingleThreadExecutor()

    // 老師指定的台灣 19 個縣市／代表城市
    private val cities = listOf(
        City("New Taipei City 新北市", 25.0169, 121.4628),
        City("Taoyuan City 桃園市", 24.9937, 121.3010),
        City("Hsinchu City 新竹市", 24.8138, 120.9675),
        City("Miaoli County 苗栗縣（苗栗市）", 24.5644, 120.8207),
        City("Taichung City 台中市", 24.1477, 120.6736),
        City("Changhua County 彰化縣（彰化市）", 24.0518, 120.5161),
        City("Nantou County 南投縣（南投市）", 23.9157, 120.6639),
        City("Yunlin County 雲林縣（斗六市）", 23.7070, 120.5439),
        City("Chiayi City 嘉義市", 23.4801, 120.4491),
        City("Tainan City 台南市", 22.9999, 120.2269),
        City("Kaohsiung City 高雄市", 22.6273, 120.3014),
        City("Pingtung County 屏東縣（屏東市）", 22.6690, 120.4860),
        City("Yilan County 宜蘭縣（宜蘭市）", 24.7570, 121.7530),
        City("Hualien County 花蓮縣（花蓮市）", 23.9872, 121.6015),
        City("Taitung County 台東縣（台東市）", 22.7972, 121.0714),
        City("Keelung City 基隆市", 25.1276, 121.7392),
        City("Penghu County 澎湖縣（馬公市）", 23.5655, 119.5793),
        City("Kinmen County 金門縣（金城鎮）", 24.4321, 118.3171),
        City("Lienchiang County 連江縣（南竿）", 26.1605, 119.9510)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinner = findViewById<Spinner>(R.id.citySpinner)
        val button = findViewById<Button>(R.id.getWeatherButton)
        val status = findViewById<TextView>(R.id.statusText)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cities.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        button.setOnClickListener {
            val selectedCity = cities[spinner.selectedItemPosition]
            status.text = "正在查詢 ${selectedCity.name} ..."
            button.isEnabled = false
            getWeather(selectedCity) { result ->
                runOnUiThread {
                    button.isEnabled = true
                    status.text = if (result == null) "查詢失敗，請確認網路連線後再試一次。" else "查詢完成"
                    if (result != null) {
                        AlertDialog.Builder(this)
                            .setTitle("Current Weather")
                            .setMessage(
                                "City: ${selectedCity.name}\n" +
                                "Temperature: ${result.first} °C\n" +
                                "Humidity: ${result.second}%"
                            )
                            .setPositiveButton("OK", null)
                            .show()
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Weather")
                            .setMessage("目前無法取得天氣資料，請稍後再試。")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                }
            }
        }
    }

    private val apiKey = "8184886211344a96a4465a28b214a8a5"

    private fun getWeather(city: City, callback: (Pair<String, String>?) -> Unit) {
        executor.execute {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(
                    "https://api.openweathermap.org/data/2.5/weather" +
                        "?lat=${city.latitude}&lon=${city.longitude}" +
                        "&appid=$apiKey&units=metric"
                )
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10000
                    readTimeout = 10000
                }
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val mainObj = JSONObject(response).getJSONObject("main")
                val temperature = mainObj.getDouble("temp").toString()
                val humidity = mainObj.getInt("humidity").toString()
                callback(Pair(temperature, humidity))
            } catch (e: Exception) {
                callback(null)
            } finally {
                connection?.disconnect()
            }
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
