Major City Weather - Android Studio 專案

專案設定
- Language: Kotlin
- Compile SDK: 34
- Target SDK: 34
- Min SDK: 23
- Package: com.example.majorcityweather

功能
- 下拉式選單列出老師指定的 19 個台灣縣市／代表城市
- 點擊 Get Weather 後，使用 Open-Meteo API 取得目前溫度與相對濕度
- 以 AlertDialog 顯示城市、溫度、濕度

開啟方式
1. 解壓縮 MajorCityWeather.zip。
2. 開啟 Android Studio。
3. 選擇 Open，指定解壓縮後的 MajorCityWeather 資料夾（不是 app 資料夾）。
4. 等待 Gradle Sync 完成。
5. 使用 API 34 的模擬器或 Android 手機執行。

注意
- 查詢即時天氣需要網路連線。
- 天氣資料由 Open-Meteo 提供，不需要 API Key。
- 若第一次同步失敗，請確認 Android Studio 的 Gradle/JDK 設定與網路連線。
