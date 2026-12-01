# AGENTS.md — Engineering & Architecture Guidelines

## 1. Project Overview & Tech Stack
- **Product**: 商小院助手 (SNBC Edu Helper) — campus assistant for course schedule, todos, grade query, and dorm electricity meter lookup.
- **Platform**: Pure native Android — Kotlin + Jetpack Compose
- **SDK**: minSdk 33 (Android 13) · targetSdk / compileSdk 36 (Android 16) · JVM 17
- **UI Design System**: HyperOS / MIUI aesthetics powered by Miuix Compose
  - Libraries: `top.yukonga.miuix.kmp:miuix-ui` / `miuix-icons` / `miuix-preference` / `miuix-glass` / `miuix-blur` / `miuix-material`
  - Visual language: Miuix glass material (blurred backdrop under colour layers, rim strokes, glass shadows)
  - Glass rendering: `miuix-glass` on `miuix-blur` + `miuix-material`; every glass effect renders through `RuntimeShader`, hence minSdk 33
- **Network & Parsing**:
  - HTTP: OkHttp3 performs all requests (Retrofit annotations on `MobileScheduleApi` serve as endpoint documentation only)
  - Serialization: kotlinx-serialization-json
  - Auth: JWT bearer token sent in the `token` header; passwords wrapped with AES-128-ECB per the QiangZhi mobile EDU protocol (`utils/QzCryptoUtils.kt`)
  - HTML: `com.fleeksoft.ksoup` (electricity meter pages)
- **Persistence** (no ORM):
  - JSON-serialized stores in `SharedPreferences` (courses, todos, schedule config)
  - DataStore Preferences (academic term state)
  - Hardware-encrypted `SharedPreferences` for credentials (`data/security/SecureCredentialStorage.kt`)
- **DateTime**: `java.time` used directly (minSdk 33, no desugaring required)

## 2. UI Design System Reference (Ground Truth)
> **MANDATORY REFERENCE**: The official Miuix source lives at
> https://github.com/compose-miuix-ui/miuix (Maven namespace `top.yukonga.miuix.kmp`).

1. **API Verification Before Generation**: Before writing any Miuix UI component, verify exact package paths, parameters, slots, and modifier extensions against the official repository.
2. **Zero Hallucination Policy**: Strictly prohibit inventing non-existent parameters or fake Miuix composables. When customizing component variants, follow the implementation patterns found in the official source.
3. **License Hygiene**: The third-party license catalog lives in `ui/about/ThirdPartyLibrary.kt` — register every new dependency there.

## 3. Architecture & Navigation Rules

### UI Layer Rules
1. **5-Tab Floating Navigation** (capsule `FloatingDock` on Miuix `GlassNavigationBar`):
   1. **Today (今日)**: dynamic greeting header, "Next Class / Rest" focus card, mixed timeline (courses + events), upcoming future events.
   2. **Todo (待办)**: lightweight task list with checkbox animations and tag filtering.
   3. **Schedule (课表)**: full 7×12 weekly grid, dynamic week capsule switcher, course detail bottom sheets.
   4. **More (更多)**: feature hub hosting Grade Query (成绩查询) and Dorm Electricity Meter (宿舍电费查询).
   5. **Settings (设置)**: academic term config, account sync, custom wallpaper & mask adjustments, UI preferences.
2. Use `MiuixTheme`, `Scaffold`, `TopAppBar`, `Card`, `Button`, and `BottomSheet` from Miuix, and `AppTextField` for text input — it bridges a hoisted `String` to Miuix's state-based `TextField`; the value-based overload is deprecated.
3. Card containers must use `LiquidGlassCard` / `Modifier.liquidGlassCard` (Miuix popup material over the blurred backdrop, with a dark mask that holds text contrast) to stay legible over complex wallpapers; avoid solid opaque dark surfaces. Text-bearing surfaces keep glass `shading` off: the refraction shader colours a surface from the ambient backdrop and cannot hold text contrast.
4. **File bounds**: no single Compose file may exceed 250 lines.
5. All scrollable lists (`LazyColumn`) must provide `contentPadding = PaddingValues(bottom = 96.dp)` to clear the floating bottom bar.
6. **Version single source of truth**: `versionName` / `versionCode` are defined only in `app/build.gradle.kts`; UI (About screen) reads them from `BuildConfig` — never hardcode versions in composables.

### Coding & State Management Rules
1. **Single Source of Truth**: UI exclusively consumes immutable `UiState` data classes emitted by ViewModels via `StateFlow`.
2. **Layering**: `data/network` (OkHttp clients) → `data/repository` (business logic + persistence) → `ui/*` ViewModels → Compose screens.
3. **Real Data Replaces Mock**: on first successful EDU login + sync, all mock courses, todos, and events must be cleared immediately (`MockDataProvider.isMock*` guards).
4. **Logging**: `Log.e` / `Log.w` for genuine failures only; never log credentials, tokens, or raw response bodies. Release builds strip debug logging via ProGuard (`-assumenosideeffects`).

## 4. Data Privacy & Desensitization (Public-Repo Policy)
This repository is publicly readable. Absolutely never commit:
- Real student IDs, names, class names, passwords, tokens, dorm/meter numbers, or captured HTTP traffic dumps.
- Mock and test fixtures must use desensitized placeholders only — e.g. student ID `202600000000`, name `张三`, blank passwords, meter numbers `9000000000xx`.
- Local-only files are git-ignored by design: `local.properties`, `.idea/`, `.claude/`, `build/`, `.gradle/`, `captures/`, `keystore.properties`, `*.jks`, `*.keystore`.
- Release signing: `app/build.gradle.kts` reads `keystore.properties` when present, else falls back to the debug key. Never commit keystores or passwords.

## 5. Execution Policy
- **Clean Build Gate**: `./gradlew assembleDebug` must succeed with zero errors and zero warnings; `./gradlew testDebugUnitTest` must pass.
- **Zero Constant Background Overhead**: no persistent foreground services; rely on system-managed `AlarmManager` and `BroadcastReceiver` for notifications.
- **Keep Atomic & Clean**: do not modify unrelated modules during atomic bugfixes or feature updates.
