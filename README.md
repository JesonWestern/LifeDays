# 岁月 · LifeDays

一个用 Jetpack Compose 写的 Android 小应用：选一个日子，看看你来到这个世界多久了。

滚轮停在今天，往回滚就是你的过去。选定日期后，应用会把这段人生拆成一堆数字：活了多少天、精确年龄、生命进度、下一个生日、千天里程碑，以及心跳、呼吸、睡眠这些略带调侃的估算。

> 只做公历计算，所有数据留在本机，不联网、不上传。

## 截图

| 生日当天 | 人生档案 | 未来日期 |
| :---: | :---: | :---: |
| ![生日当天](screenshots/17_birthday.png) | ![人生档案](screenshots/19_detail.png) | ![未来日期](screenshots/12_future.png) |

## 功能

- **滚轮选日**：年 / 月 / 日三列滚轮，自动收敛非法日期（如 2 月 30 日）
- **实时秒表**：精确到秒展示已存活时间，卡片每秒跳动
- **精确年龄**：X 岁 Y 个月 Z 天，同时给出总天数、周数、月数、小时数
- **生命进度**：以 80 岁为刻度的进度条，附剩余天数
- **生日信息**：出生那天是星期几、星座、生肖、诞生石、季节、当年第几天、是否闰年 / 闰日
- **倒计时**：距离下一个生日还有多少天、下次生日将满几岁、下一个千天里程碑
- **趣味估算**：心跳次数、呼吸次数、睡眠天数、月亮绕地球圈数
- **未来日期**：选择还没到的日子时，切换成橙色倒计时主题，并配一句应景吐槽
- **本地保存**：把选中的日期设为「我的生日」，用 DataStore 持久化，冷启动自动恢复
- **一键分享**：把人生数据生成文本，通过系统分享面板发给别人
- **深浅色主题**：跟随系统切换

## 技术栈

| 项目 | 版本 |
| --- | --- |
| 语言 | Kotlin 2.3.10 |
| UI | Jetpack Compose（BOM 2026.09.00）+ Material 3 |
| 构建 | AGP 9.2.1 / Gradle 9.4.1 |
| 存储 | DataStore Preferences 1.2.1 |
| 最低系统 | Android 8.0（API 26） |
| 目标系统 | Android 14（API 34） |
| 编译 SDK | API 37 |

## 构建

需要 JDK 17+ 和 Android SDK（compileSdk 37）。

```bash
# Debug
./gradlew assembleDebug

# Release（未签名，需自行配置签名后安装）
./gradlew assembleRelease
```

Windows 下使用 `gradlew.bat`。产物位于 `app/build/outputs/apk/`。

> `local.properties` 中的 `sdk.dir` 指向本机 SDK 路径，已被 git 忽略；换机器后请用 Android Studio 打开项目或自行创建该文件。

## 下载

前往 [Releases](../../releases/latest) 下载已签名的 APK 直接安装。

Release APK 使用项目专用密钥签名，密钥与口令不随仓库分发。

## 隐私

- 应用没有声明 `INTERNET` 权限，不具备联网能力
- 生日只保存在本机 DataStore 中
- 分享功能仅在你主动点击时调用系统分享面板

## 免责声明

本应用用于娱乐与自我回顾。生肖未按农历春节精确切分，心跳、呼吸、睡眠、月亮公转等数据均为粗略估算，不构成任何医学、法律或财务建议。

## License

本项目采用 [PolyForm Noncommercial License 1.0.0](LICENSE)：

- ✅ 允许个人学习、研究、实验、业余项目及非营利组织使用
- ✅ 允许修改和分发，但必须保留许可证与版权声明
- ❌ **禁止任何商业用途**，包括但不限于付费分发、广告变现、捆绑销售、企业内部商业使用

如需商业授权，请通过 Issue 联系作者。

---

Required Notice: Copyright (c) 2026 zhouyanyan
