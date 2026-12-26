# AI ML Kit 離線翻譯機 (AI Offline Machine Translator)

基於 Google ML Kit On-Device Translation 的 Android 離線雙向翻譯 App。

## ✨ 主要功能特點

1. 🌐 **離線雙向翻譯**
   - 支援 50+ 種多國語言離線翻譯（繁體中文、英文、日文、韓文、西班牙文、法文、德文、俄文、義大利文等）。
   - 常用語言優先顯示於選單頂部，並支援一鍵對調源語言與目標語言。

2. 🎤 **語音輸入 (Speech-to-Text)**
   - 整合系統 SpeechRecognizer 語音識別，點擊麥克風即可直接對著手機說話輸入文字。

3. 🔊 **語音朗讀 (Text-to-Speech)**
   - 整合 Android TextToSpeech 語音發音引擎，點擊喇叭圖示朗讀翻譯結果。

4. 📋 **一鍵複製與清除**
   - 提供快速一鍵清除輸入框與一鍵複製翻譯結果至剪貼簿功能。

5. 📦 **離線語言包管理 (Model Manager)**
   - 自動檢測與管理本機下載的離線語言模型，支援依需求離線下載與刪除語言包。

6. 🎨 **現代化 Material Design 介面**
   - 採用全新質感 Material Card 佈局，圓角卡片與直觀圖示按鈕設計。

## 🛠 技術架構
- **Android Gradle Plugin / AGP**: 7.4.2 (Compile SDK 34)
- **ML Kit Translation SDK**: `com.google.mlkit:translate:17.0.3`
- **Architecture**: MVVM (Android ViewModel, LiveData / MediatorLiveData)
- **Language**: Kotlin 1.8.22
- **UI Components**: Material Components, ConstraintLayout, NestedScrollView, ViewBinding

## 🚀 如何運行
1. 在 Android Studio 開啟本專案。
2. 連接 Android 裝置或啟動 Emulator（Android 5.0 API 21 以上）。
3. 執行 `assembleDebug` 或直接點擊 Run 即可安裝並體驗。
