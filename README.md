# 商小院助手 · SNBC Edu Helper

> 面向强智教务系统学生的轻量校园助手 — Kotlin + Jetpack Compose + Miuix LiquidGlass

<!-- TODO: 在此处插入应用截图（今日 / 课表页），建议 2-4 张竖屏截图并排展示 -->

一个纯原生 Android 应用，将课表、待办、成绩与宿舍电费整合进五个标签页，
采用 HyperOS 风格的 LiquidGlass 视觉语言：毛玻璃模糊表面、高光反射描边与自适应着色遮罩。

## ✨ 功能特性

| 标签页 | 功能 |
| --- | --- |
| **今日** | 动态问候、下节课 / 休息焦点卡片、课程与日程混合时间轴、即将到来的活动 |
| **待办** | 轻量任务清单、课间事项标记、按课程关联、自动清理策略 |
| **课表** | 7×12 全周课表网格、周次胶囊切换、单双周 / 非连续周次折叠显示、课程详情 |
| **更多** | 成绩查询（学分 / GPA / 历年成绩分析）、宿舍电费查询（余额 / 用电量 / 欠费断电告警） |
| **设置** | 学期起止配置、教务账号绑定同步、自定义壁纸与遮罩调节、深色模式 |

## 📦 下载安装

前往 [Releases](../../releases) 页面下载最新 APK，支持 Android 8.0（API 26）及以上。

## 🔧 自行构建

环境要求：Android Studio（需支持 AGP 8.13 / Compile SDK 36）与 JDK 17。

```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建（签名配置见下文）
./gradlew assembleRelease

# 运行单元测试
./gradlew testDebugUnitTest
```

Release 签名采用约定优于配置的方式：项目根目录存在 `keystore.properties` 时使用其中
指定的正式密钥签名，否则自动回退 debug 签名，保证克隆后开箱即构建。
参考 `keystore.properties.example` 创建自己的配置，密钥文件（`*.jks` / `*.keystore`）
与 `keystore.properties` 均已被 `.gitignore` 排除，切勿提交。

## 🏫 适配说明

- **教务端**：强智科技移动端教务接口（学号密码登录，JWT Token + AES-128-ECB 加密传输）。
- **电表端**：校园智能电表 Web 查询系统（HTML 解析）。
- 目前仅在作者所在学校实测通过。其他使用强智教务系统的学校理论上可直接适配，欢迎提交 Issue 反馈适配结果。

## 🔐 隐私与安全

- 教务账号密码仅保存在本设备，通过 Android Keystore 硬件加密存储，不经任何中间服务器转发。
- 应用本身不设远端服务器，所有请求均由设备直连学校教务 / 电表系统。
- 仓库遵循脱敏发布策略：所有示例与测试数据均为占位样例。

## ⚠️ 免责声明

本项目仅供学习交流使用，请勿用于商业用途。使用本项目访问教务系统所产生的任何后果由使用者自行承担。
使用前请确认遵守所在学校的相关规定。

## 🤝 贡献

欢迎提交 Issue 与 Pull Request。工程规范与架构约定见 [AGENTS.md](AGENTS.md)。

## 📄 开源协议

[Apache License 2.0](LICENSE)。应用内"第三方开源声明"页面列出了所有依赖组件的详细许可信息。

## 🙏 致谢

- [Miuix](https://github.com/compose-miuix-ui/miuix) — HyperOS 风格 Compose Multiplatform UI 框架
- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) — LiquidGlass 背景模糊与形状渲染
- [Kotlin / Jetpack Compose](https://developer.android.com/compose) — 语言与 UI 框架
