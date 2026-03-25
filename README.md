# LedgerApp

Android 记账 APP 的第一版工程骨架，基于 Kotlin、Jetpack Compose、Room 和 Hilt。

## 当前包含

- Compose 应用入口
- 4 个底部导航页面占位
- Room 数据库、Entity、Dao
- Hilt 注入骨架
- 首页/新增/统计/设置的基础 UI 占位

## 运行前提

当前工作区机器已经检测到 Java 和 Gradle，但由于版本兼容和路径限制，仓库还没有完成一次成功的本地 Gradle 配置验证。

要在你的开发机上运行，请先准备：

1. Android Studio 最新稳定版
2. JDK 17
3. Android SDK Platform 35

## 当前环境检查结果

当前机器已经具备：

1. Java 21
2. Gradle 9.4.1

但这个项目当前使用的是 Android Gradle Plugin 8.5.2。根据 Android 官方兼容说明，AGP 8.5 对应的 Gradle 版本是 8.7，因此直接用 Gradle 9.4.1 配置项目会失败。

另外，当前项目路径包含中文字符。在 Windows 下，Android Gradle Plugin 会对这类路径做检查。仓库里已经加了 `android.overridePathCheck=true` 作为临时绕过，但更稳的方式仍然是把项目移动到纯 ASCII 路径，例如：

`C:\workspace\ledger-app`

## 建议启动方式

1. 用 Android Studio 打开仓库根目录
2. 将 Gradle 版本切到 8.7，或让 Android Studio 生成/使用兼容 AGP 8.5.2 的 Wrapper
3. 尽量将项目放到纯英文路径
4. 等待 Gradle 同步
5. 首次运行后，再继续实现 Repository、ViewModel 和实际业务逻辑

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
