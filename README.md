# LedgerApp

Android 记账 APP 的第一版工程骨架，基于 Kotlin、Jetpack Compose、Room 和 Hilt。

## 当前包含

- Compose 应用入口
- 4 个底部导航页面占位
- Room 数据库、Entity、Dao
- Hilt 注入骨架
- 首页/新增/统计/设置的基础 UI 占位

## 运行前提

当前工作区机器未检测到 Java 和 Gradle，因此本仓库还没有在本地完成编译验证。

要在你的开发机上运行，请先准备：

1. Android Studio 最新稳定版
2. JDK 17
3. Android SDK Platform 35

## 建议启动方式

1. 用 Android Studio 打开仓库根目录
2. 等待 Gradle 同步
3. 让 Android Studio 自动生成 Gradle Wrapper
4. 首次运行后，再继续实现 Repository、ViewModel 和实际业务逻辑

## 目录概览

```text
app/src/main/java/com/example/ledgerapp/
  data/local/
    dao/
    db/
    entity/
    model/
  di/
  navigation/
  ui/screen/
  ui/theme/
```
