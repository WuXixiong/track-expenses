# LedgerApp

Android 记账 APP 的第一版工程骨架，基于 Kotlin、Jetpack Compose、Room 和 Hilt。

## 当前包含

- Compose 应用入口
- 4 个底部导航页面
- Room 数据库、Entity、Dao
- Hilt 注入骨架
- 默认分类初始化
- 新增记账写入 Room
- 首页读取本月汇总和最近记账

## 运行前提

当前工作区机器已经检测到 Java 和 Gradle，项目也已经通过一次 `gradle help --no-daemon` 的本地配置验证。

要在你的开发机上运行，请先准备：

1. Android Studio 最新稳定版
2. JDK 17
3. Android SDK Platform 35

## 当前环境检查结果

当前机器已经具备：

1. Java 21
2. Gradle 9.4.1

当前项目已经升级到：

1. Android Gradle Plugin 9.1.0
2. AGP 9 的 built-in Kotlin 方案
3. Gradle Wrapper 9.3.1

这意味着：

1. 系统 Gradle 9.4.1 可以完成基础配置验证
2. 仓库内已经生成 `gradlew` 和 `gradlew.bat`
3. 日常开发建议优先使用仓库自带的 Wrapper，而不是系统全局 Gradle

另外，当前项目路径包含中文字符。在 Windows 下，Android Gradle Plugin 会对这类路径做检查。仓库里已经加了 `android.overridePathCheck=true` 作为临时绕过，但更稳的方式仍然是把项目移动到纯 ASCII 路径，例如：

`C:\workspace\ledger-app`

## 建议启动方式

1. 用 Android Studio 打开仓库根目录
2. 优先使用仓库自带的 Gradle Wrapper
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
