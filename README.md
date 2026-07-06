# 环境数据记录仪（简化版）

基于 Android 的传感器数据采集与展示应用。

## 开发环境

- Android Studio: Dolphin | 2021.3.1
- Gradle: 8.0
- minSdk: 26 (Android 8.0)
- targetSdk: 34 (Android 14)

## 功能清单

- [x] 传感器数据实时显示（光线、温度）
- [x] 后台 Service 定时采集
- [x] SQLite 数据存储
- [x] 数据列表浏览（支持按类型筛选）
- [x] 广播接收器监听电量
- [x] ContentProvider 数据共享
- [x] SharedPreferences 设置（采样频率、后台开关）

## 运行截图

![主界面](screenshots/main.png)
![数据列表](screenshots/list.png)

## APK 下载

[app-debug.apk](app/build/outputs/apk/debug/app-debug.apk)
