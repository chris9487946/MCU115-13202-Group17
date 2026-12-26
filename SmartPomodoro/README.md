# 智慧番茄鐘專注計時器

依照題目 PDF 製作的 Kotlin + XML Android 專案，包含背景前景服務、自訂與系統廣播接收器、開機廣播及完成頁面。

## 開啟方式

1. 在 Android Studio 選擇 **Open**，開啟本資料夾。
2. 使用 JDK 17，等待 Gradle Sync 完成。
3. 建立 API 26 以上模擬器後按 **Run**。

## 測試

- 按 Start Focus：狀態改為 Focusing，通知列與畫面每秒更新。
- 按電源鍵關閉再開啟螢幕：顯示剩餘分鐘 Toast。
- 插入/拔除有線耳機：顯示狀態 Toast。
- 按 STOP：停止服務並重設為 25:00。
- 欲快速測試完成頁，可暫時把 `DEFAULT_DURATION_MILLIS` 改為 `10_000L`。

> Android 8 起，長時間背景工作必須以前景服務顯示常駐通知；這仍保留題目要求的 Service 與 BroadcastReceiver 架構。

本專案使用 Android Gradle Plugin 9.4.1 的內建 Kotlin 支援，不需另外套用 Kotlin Android plugin。
