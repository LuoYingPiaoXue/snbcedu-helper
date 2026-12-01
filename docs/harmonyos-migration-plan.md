# 商小院助手 HarmonyOS 迁移方案

> 版本：v1.0（2026-11-17）
> 前提：UI 组件库可以更换（不要求保留 Miuix）。
> 结论先行：HarmonyOS NEXT 不运行 Android/JVM 应用，Kotlin 无法复用，本方案是**按现有逻辑用 ArkTS + ArkUI 重写**，而不是二进制或源码级移植。方案的核心思想：**协议先行、测试当规约、数据层先于 UI**，让最高风险（协议等价性、日期算法）在最便宜的阶段被排除。

---

## 1. 现状盘点（迁移资产清单）

| 模块 | 文件数 | 技术依赖 | 迁移方式 |
|---|---|---|---|
| UI 层（`ui/*`） | 88 | Compose、Miuix、backdrop、Coil | **全部重写**（ArkUI） |
| 数据层（`data/*`） | 34 | OkHttp、ksoup、kotlinx-serialization、EncryptedSharedPreferences、DataStore | 逻辑重写，接口/报文规约直接复用 |
| 模型层（`model/*`） | ~12 | 纯 Kotlin + java.time | 直译为 ArkTS interface + 自写日期工具 |
| 工具（`utils/*`） | 2 | javax.crypto、Bitmap | 重写（逻辑极短） |
| 通知（`notification/`） | 0 | —（Android 侧尚未实现） | 直接按鸿蒙方案新建，**零迁移成本** |
| 单元测试 | 10 | JUnit | 用例与期望值当规约，hypium 重写 |
| 合计 | 125 文件 / ≈20.6k 行 | | |

**可无损复用的资产（与代码无关）：**
1. 接口清单与报文格式 —— `data/network/MobileScheduleApi.kt` 的 Retrofit 注解本身就是接口文档；
2. 测试期望值 —— `QzCryptoUtilsTest`（密文向量）、`ElectricityMeterParserTest`（HTML→结构化）、`CourseTimeUtilsTest`（周次/时间边界）；
3. 数据模型 schema —— `model/` 与 `data/model/` 的字段定义；
4. `data → repository → viewmodel → ui` 分层架构，在 ArkTS 中同样成立。

---

## 2. 目标技术栈与依赖映射

| 能力 | Android 侧（现状） | HarmonyOS 侧（目标） | 备注 |
|---|---|---|---|
| 语言 | Kotlin (JVM 17) | ArkTS | 声明式 UI 范式接近 Compose，但语法与状态模型不同 |
| UI | Compose + Miuix + backdrop | ArkUI（系统组件）| 玻璃质感用 `backgroundBlurStyle` / `backgroundEffect` 近似，见 §7.4 |
| 网络 | OkHttp3 | `@ohos.net.http` 或 Remote Communication Kit（rcp） | 自定义 UA、`token` header 均可覆盖 |
| JSON | kotlinx-serialization | `JSON.parse` + 手写 `fromJson` 映射 | schema 小而稳定，不建议引入反射类转换库 |
| 加密 | `javax.crypto` AES-128-ECB/PKCS5 | `@ohos.security.cryptoFramework`；不可用则纯 TS 实现 | 固定密钥、无 IV，纯 TS 实现约 200 行，见 §7.2 |
| HTML 解析 | fleeksoft/ksoup | 手写轻量解析器 | 电费页结构简单，见 §7.3 |
| 键值存储 | SharedPreferences / DataStore | `@ohos.data.preferences` | API 语义相近 |
| 凭据安全 | EncryptedSharedPreferences + Keystore | **Asset Store**（`@ohos.security.asset`）或 HUKS | Asset Store 专为凭据设计，首选 |
| 图片加载 | Coil | ImageKnife（ohpm） | |
| 日期 | java.time | dayjs（纯 JS 可引入）+ 自写 LocalDate 语义层 | 见 §7.1，**最大隐性风险** |
| 通知 | AlarmManager + BroadcastReceiver（未实现） | `@ohos.reminderAgentManager` + `@ohos.notificationManager` | 需通知授权与代理提醒权限 |
| 版本号 | BuildConfig | `app.json5` + `@ohos.bundle.bundleManager` | 保持"单一事实来源"规则 |
| 构建 | Gradle / AGP | hvigor / DevEco Studio | 签名证书 Profile 体系不同 |
| 测试 | JUnit | hypium（Local Unit Test） | |

**明确不采用的路线**：Kotlin Multiplatform 官方无 ohos target；社区 ohos target / Compose-for-ohos 均处于实验阶段，工具链与 Miuix 依赖链都无法满足生产要求。若目标只是"老款 HarmonyOS（4.x 及以前）能装"，直接发 APK 即可，不需要本方案。

---

## 3. 工程结构规划

HarmonyOS 工程按现有分层一一对应，降低对照成本：

```
entry/src/main/ets/
├── model/            ← model/*.kt 直译（interface + fromJson）
├── data/
│   ├── network/      ← OkHttpMobileScheduleApi / AuthApi / GradeApi / ElectricityParser
│   ├── repository/   ← Auth / Schedule / Todo / Grade / DormElectricity
│   ├── local/        ← preferences 实现的课程/待办 DAO
│   ├── security/     ← SecureCredentialStorage（Asset Store 实现）
│   └── term/         ← AcademicTermManager
├── utils/            ← QzCrypto / CourseTimeUtils / WallpaperManager
├── pages/            ← ui/* 逐页面对应（today/todo/schedule/more/settings/grade/electricity/about）
├── common/           ← ui/common（玻璃卡片、底栏、弹层等通用组件）
└── viewmodel/        ← 6 个 ViewModel → @ObservedV2 类
```

延续 Android 侧的工程纪律：**文件 ≤ 250 行、不可单源硬编码版本号、滚动列表底部留出导航栏安全距离**（鸿蒙侧同样有底部避让高度 `avoidArea` 需处理）。

---

## 4. 阶段计划（每阶段设验收门）

### Phase 0 — 环境与骨架（1–2 天）
- DevEco Studio 工程初始化、签名调试（自动签名）、hvigor 跑通空壳。
- 建立目录骨架与代码规范（对应 AGENTS.md 的规则移植一份 `AGENTS-harmonyos.md`）。
- **验收门**：真机/模拟器跑通 "Hello ArkUI" + 自动签名安装。

### Phase 1 — 协议与数据核心层（10–15 天）★ 最高风险，最先做
按依赖顺序：

1. **日期工具库**（`utils/CourseTimeUtils` 对应物）
   - 用 dayjs + 插件兜底常用运算；自写 `LocalDate` 语义（无时区污染的纯日期、星期、日期差、学期第 N 周推算）。
   - 移植 `CourseTimeUtilsTest` 全部用例到 hypium，**先跑绿再往下走**。
2. **加密等价**
   - 实现 `QzCryptoUtils.encryptPassword`：JSON 包装 → AES-128-ECB(PKCS5/7) → 双重 Base64。
   - 以 Android 侧 `QzCryptoUtilsTest` 的输入/输出向量做逐字节比对（差一个字符即登录失败）。
3. **网络客户端**
   - `http`/rcp 封装：UA=`Mozilla/5.0 (Linux; Android 14; Mobile) ...`、`token` header、超时与错误映射。
   - 放开明文 HTTP（教务接口为 `http://`，见 §7.5）。
   - 登录（`MobileAuthApi`）→ 保存 JWT。
4. **HTML 电费解析器**：手写解析 + 移植 `ElectricityMeterParserTest` 用例。
5. **模型与序列化**：`model/`、`data/model/` 全部 interface 化 + 手写 `fromJson`；对齐 JSON 字段名。
6. **存储**：preferences DAO（课程/待办/配置）+ Asset Store 凭据（含"明文旧数据平滑迁移"逻辑的鸿蒙对应物——首版可省略）。
7. **Repository 层**：五个仓库逻辑照搬（含 mock 数据清理守卫 `MockDataProvider` 语义）。
   - 同步移植 `MobileCurriculumTest`、`MockDataClearingTest`、`AcademicTermManagerTest`。
- **验收门（硬性）**：在真机上用真实账号完成 **登录 → 拉取课表 → 查成绩 → 查电费** 全链路（可用临时调试页展示原始数据）。协议风险到此清零。

### Phase 2 — UI 框架层（5–8 天）
- 5-Tab 底部导航（Tabs/自定义胶囊底栏）、页面路由（Navigation）、主题与深色模式、壁纸背景加载（ImageKnife）。
- 玻璃卡片通用组件 `LiquidGlassCard` 的 ArkUI 近似实现（§7.4），定稿视觉基线。
- ViewModel 基建：`@ObservedV2`/`@Trace` + 事件流封装，统一 UiState 模式。
- **验收门**：空数据状态下 5 个 Tab 均可导航、玻璃卡片在深/浅色与复杂壁纸上可读。

### Phase 3 — 页面逐个迁移（15–25 天）
按"先验证链路、后精修交互"排序：

| 顺序 | 页面 | 要点 | 难度 |
|---|---|---|---|
| 1 | 设置（22 文件，拆多批） | 登录底弹层、学期配置、作息时间编辑器 | 中 |
| 2 | 课表（9 文件） | 7×12 网格、周次胶囊、课程详情底弹层；拖拽调课放 Phase 4 | **高** |
| 3 | 今日（17 文件） | 问候头、下节课焦点卡、混合时间线 | 中 |
| 4 | 待办（6 文件） | 勾选动画、标签筛选、自动清理 | 低 |
| 5 | 更多 + 成绩（10 文件） | 功能枢纽、学期/类型筛选底弹层 | 低 |
| 6 | 电费（6 文件） | 绑定卡、仪表盘 | 低 |
| 7 | 关于/开源许可（3 文件） | 版本号读 bundleManager，许可清单同步 | 低 |

- 每完成一页，Android 与鸿蒙双机并排走查（数据一致性 + 视觉验收）。
- **验收门**：全部功能页可用，与 Android 版功能对等（拖拽调课、通知除外）。

### Phase 4 — 精修与发布（5–10 天）
1. **课表拖拽调课**：长按 + Pan 手势 + 网格命中重算（Android 侧 `ScheduleDragState`/`DampedDragAnimation` 的行为基线，需逐条对照，§7.6）。
2. **通知**：`reminderAgentManager` 实现上课提醒（Android 侧尚未实现，两侧按同一 PRD 各自落地）。
3. **数据迁移工具**（§5）：Android 侧加"导出数据"，鸿蒙侧加"导入数据"。
4. 性能与动效打磨、安全审计（凭据不落日志、明文密码不进导出）。
5. 发布准备：应用图标/启动页、隐私政策、AppGallery 提审（含明文传输用途说明）。
- **验收门**：提审包通过内部全功能回归 + 上架。

---

## 5. 用户数据迁移（Android → HarmonyOS）

两侧沙箱不通，无法自动迁移。采用**显式导出/导入**：

- Android 侧新增"设置 → 数据迁移 → 导出"：通过 SAF 生成 JSON 文件（课程、待办、事件、学期配置、作息时间；**绝不含密码/JWT/电表号**）。
- 鸿蒙侧新增"导入"：`@ohos.file.picker` 选文件 → 校验 schema 版本 → 写入本地存储 → 引导重新登录。
- 传输通道由用户自选（文件传输助手、网盘等），schema 带版本号字段以便演进：

```json
{
  "schemaVersion": 1,
  "exportedAt": "2026-11-17T00:00:00Z",
  "appVersion": "1.0.0",
  "courses": [], "todos": [], "events": [],
  "scheduleConfig": {}, "academicTerm": {}
}
```

---

## 6. 测试策略

| Android 测试文件 | 处理 |
|---|---|
| QzCryptoUtilsTest | **必须**移植，向量逐字节比对 |
| CourseTimeUtilsTest | **必须**移植（周次/时间边界） |
| ElectricityMeterParserTest | **必须**移植（含降级路径） |
| MobileCurriculumTest / MockDataClearingTest / AcademicTermManagerTest | 移植 |
| CourseOverlapRefinementTest / P0~P2 缺陷回归 | 移植（这些是踩过的坑，最防回归） |
| 其余 | 视进度 |

手工验收：维护一份双端对照清单（登录、同步、5 Tab、课表拖拽、导入导出、深浅色、壁纸）。

---

## 7. 关键难点专项方案

### 7.1 日期与周次计算（隐性风险最高）
JS `Date` 带时区语义，直接做"学期第 N 周"会在跨时区/午夜场景出错。方案：自建 `LocalDateYMD`（year/month/day 整数三元组 + 星期 + 差值运算），所有课表逻辑只经它，dayjs 仅用于展示层格式化。以移植的 `CourseTimeUtilsTest` 跑绿为准。

### 7.2 强智协议逐字节等价
`"password"` JSON 包装 → AES-128-ECB/PKCS7 → Base64 → 再 Base64。密钥为协议混淆密钥（硬编码于强智前端）。先验证目标 API 版本 `cryptoFramework` 的 ECB 支持；若受限，纯 TS 实现（ECB 无 IV、分块独立，实现简单且易用向量自测）。

### 7.3 电费页解析
ksoup 无 ArkTS 等价物。电费页为简单表格 + 标题，手写基于正则/字符串扫描的解析器即可，复杂度低；用现有测试用例（含"房间信息"标题清洗等分支）防回归。注意页面若为非 UTF-8 编码，需按响应字节手动解码后再解析。

### 7.4 LiquidGlass 视觉替代
backdrop/shapes 为 Compose 自绘专属。ArkUI 近似路径：
- `backgroundBlurStyle(BlurStyle/Material)` 或 API 12+ `backgroundEffect`（可控 radius/saturation/亮度/自适应取色）做毛玻璃底；
- `border` + 渐变描边模拟高光反射边；
- 壁纸区域取色做自适应 tint。
预期效果可达"神似而非一致"，需要一轮视觉验收并接受与 Android 版的观感差异。

### 7.5 明文 HTTP 与上架
教务接口为 `http://`。工程侧需按当前 DevEco 版本确认明文流量的放行方式；AppGallery 提审需说明明文传输的必要性（校园教务系统不支持 HTTPS）。若审核受阻，备选：自建 HTTPS 反向代理（成本与合规需另评估）。

### 7.6 课表拖拽调课
两套手势模型不同（`detectDragGestures` vs Pan/LongPress 组合）。先固定行为基线（从 Android 版录制：触发阈值、吸附规则、越界处理、确认弹层），再在 ArkUI 用 `PanGesture` + 手势竞争实现，逐条对照验收。建议放在 Phase 4 专项处理，不阻塞主线。

---

## 8. 风险登记表

| # | 风险 | 概率 | 影响 | 缓解 |
|---|---|---|---|---|
| R1 | 日期/周次算法迁移出错 | 中 | 高（课表全错） | Phase 1 先行 + 测试规约 |
| R2 | 加密输出与协议不符 | 低 | 高（无法登录） | 逐字节向量比对 |
| R3 | cryptoFramework 不支持所需模式 | 低 | 低 | 纯 TS 实现（约 200 行） |
| R4 | 明文 HTTP 上架受阻 | 中 | 高 | 提审说明 / HTTPS 代理备选 |
| R5 | 玻璃效果观感不达标 | 高 | 低（视觉妥协） | Phase 2 定稿基线，提前管理预期 |
| R6 | 拖拽交互手感不一致 | 中 | 中 | 行为基线 + Phase 4 专项 |
| R7 | 老用户数据丢失引发流失 | 中 | 中 | 导出/导入工具 + 发布公告引导 |
| R8 | ArkTS 生态库缺位（HTML 解析等） | 中 | 低 | 均已给出轻量自研方案 |
| R9 | 双端并行维护成本 | 高 | 中 | 明确鸿蒙版为独立产品线；共享"协议规约文档"而非代码 |

---

## 9. 工作量估算与里程碑

单名熟悉 ArkTS 的开发；若 ArkTS 为新技能，Phase 1/3 各 +30–50%。

| 阶段 | 估时 | 里程碑 |
|---|---|---|
| Phase 0 | 1–2 天 | M0 工程跑通 |
| Phase 1 | 10–15 天 | **M1 真机登录+全接口打通**（决定 go/no-go） |
| Phase 2 | 5–8 天 | M2 UI 骨架与视觉基线 |
| Phase 3 | 15–25 天 | M3 功能对等 |
| Phase 4 | 5–10 天 | M4 提审上架 |
| **合计** | **约 6–9 周** | |

---

## 10. Go/No-Go 决策点

- **M1 后**：若真机全链路打通且明文 HTTP 可用 → 继续；若协议层出现无法绕过的系统限制（如明文被硬禁）→ 评估代理方案或终止。
- **M2 后**：若玻璃视觉与交互基线可接受 → 继续；否则确认降级方案（纯色/轻透明卡片）后再投入 Phase 3。
