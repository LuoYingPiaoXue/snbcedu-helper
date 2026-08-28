package com.snbc.eduhelper.ui.about

data class ThirdPartyLibrary(
    val name: String,
    val artifact: String,
    val version: String,
    val license: String = "Apache-2.0",
    val description: String,
    val url: String
)

object ThirdPartyLicensesData {
    val libraries = listOf(
        ThirdPartyLibrary(
            name = "Miuix UI",
            artifact = "top.yukonga.miuix.kmp:miuix-ui",
            version = "0.9.3",
            license = "Apache-2.0",
            description = "HyperOS / MIUI 风格的 Compose 现代化跨平台 UI 组件库",
            url = "https://github.com/compose-miuix-ui/miuix"
        ),
        ThirdPartyLibrary(
            name = "Miuix Preference",
            artifact = "top.yukonga.miuix.kmp:miuix-preference",
            version = "0.9.3",
            license = "Apache-2.0",
            description = "Miuix 设置与偏好项组件套件",
            url = "https://github.com/compose-miuix-ui/miuix"
        ),
        ThirdPartyLibrary(
            name = "Miuix Icons",
            artifact = "top.yukonga.miuix.kmp:miuix-icons",
            version = "0.9.3",
            license = "Apache-2.0",
            description = "HyperOS 风格矢量图标资源集合",
            url = "https://github.com/compose-miuix-ui/miuix"
        ),
        ThirdPartyLibrary(
            name = "AndroidLiquidGlass",
            artifact = "Kyant0/AndroidLiquidGlass",
            version = "2.0",
            license = "Apache-2.0",
            description = "Android 平台拟物毛玻璃拟态质感组件与视效设计范式",
            url = "https://github.com/Kyant0/AndroidLiquidGlass"
        ),
        ThirdPartyLibrary(
            name = "Backdrop (LiquidGlass)",
            artifact = "io.github.kyant0:backdrop",
            version = "2.0.0",
            license = "Apache-2.0",
            description = "Android 实时图层模糊采样与拟物玻璃渲染底层核心",
            url = "https://github.com/Kyant0/Backdrop"
        ),
        ThirdPartyLibrary(
            name = "Shapes",
            artifact = "io.github.kyant0:shapes",
            version = "1.2.0",
            license = "Apache-2.0",
            description = "Compose 平滑连续曲率圆角与图形轮廓绘制库",
            url = "https://github.com/Kyant0/Shapes"
        ),
        ThirdPartyLibrary(
            name = "Coil Compose",
            artifact = "io.coil-kt:coil-compose",
            version = "2.7.0",
            license = "Apache-2.0",
            description = "Kotlin 优先的高性能异步图片加载框架",
            url = "https://github.com/coil-kt/coil"
        ),
        ThirdPartyLibrary(
            name = "Retrofit",
            artifact = "com.squareup.retrofit2:retrofit",
            version = "2.11.0",
            license = "Apache-2.0",
            description = "类型安全的 Android 与 Java RESTful HTTP 客户端",
            url = "https://github.com/square/retrofit"
        ),
        ThirdPartyLibrary(
            name = "Retrofit Kotlinx Serialization Converter",
            artifact = "com.squareup.retrofit2:converter-kotlinx-serialization",
            version = "2.11.0",
            license = "Apache-2.0",
            description = "Retrofit 针对 Kotlinx Serialization 的转换器适配器",
            url = "https://github.com/square/retrofit"
        ),
        ThirdPartyLibrary(
            name = "OkHttp",
            artifact = "com.squareup.okhttp3:okhttp",
            version = "4.12.0",
            license = "Apache-2.0",
            description = "底层 HTTP & HTTP/2 客户端，支持拦截器与连接复用",
            url = "https://github.com/square/okhttp"
        ),
        ThirdPartyLibrary(
            name = "Ksoup",
            artifact = "com.fleeksoft.ksoup:ksoup",
            version = "0.2.0",
            license = "Apache-2.0",
            description = "Kotlin 多平台 HTML 文档解析与 DOM 遍历引擎",
            url = "https://github.com/fleeksoft/ksoup"
        ),
        ThirdPartyLibrary(
            name = "Kotlinx Serialization JSON",
            artifact = "org.jetbrains.kotlinx:kotlinx-serialization-json",
            version = "1.7.3",
            license = "Apache-2.0",
            description = "Kotlin 官方无反射跨平台 JSON 序列化/反序列化库",
            url = "https://github.com/Kotlin/kotlinx.serialization"
        ),
        ThirdPartyLibrary(
            name = "Kotlinx Datetime",
            artifact = "org.jetbrains.kotlinx:kotlinx-datetime",
            version = "0.6.1",
            license = "Apache-2.0",
            description = "Kotlin 跨平台日期与时间运算标准库",
            url = "https://github.com/Kotlin/kotlinx-datetime"
        ),
        ThirdPartyLibrary(
            name = "Kotlin Standard Library & Coroutines",
            artifact = "org.jetbrains.kotlin:kotlin-stdlib",
            version = "2.4.10",
            license = "Apache-2.0",
            description = "Kotlin 基础库与异步协程并发调度运行时",
            url = "https://github.com/JetBrains/kotlin"
        ),
        ThirdPartyLibrary(
            name = "AndroidX Jetpack Compose Suite",
            artifact = "androidx.compose.ui / foundation / material3",
            version = "2024.10.01",
            license = "Apache-2.0",
            description = "Google 官方声明式 UI 工具包与现代渲染引擎",
            url = "https://developer.android.com/jetpack/compose"
        ),
        ThirdPartyLibrary(
            name = "AndroidX Core KTX",
            artifact = "androidx.core:core-ktx",
            version = "1.15.0",
            license = "Apache-2.0",
            description = "Android 核心组件的 Kotlin 扩展与兼容层支持",
            url = "https://developer.android.com/jetpack/androidx"
        ),
        ThirdPartyLibrary(
            name = "AndroidX Lifecycle & ViewModel",
            artifact = "androidx.lifecycle:lifecycle-runtime / viewmodel",
            version = "2.8.7",
            license = "Apache-2.0",
            description = "Android 架构组件：生命周期感知与状态持久化 ViewModel",
            url = "https://developer.android.com/jetpack/androidx"
        ),
        ThirdPartyLibrary(
            name = "AndroidX Activity Compose",
            artifact = "androidx.activity:activity-compose",
            version = "1.9.3",
            license = "Apache-2.0",
            description = "Jetpack Compose 与 Android Activity 桥接与返回拦截支持",
            url = "https://developer.android.com/jetpack/androidx"
        ),
        ThirdPartyLibrary(
            name = "AndroidX DataStore Preferences",
            artifact = "androidx.datastore:datastore-preferences",
            version = "1.1.2",
            license = "Apache-2.0",
            description = "异步、类型安全的键值对配置持久化数据存储框架",
            url = "https://developer.android.com/topic/libraries/architecture/datastore"
        ),
        ThirdPartyLibrary(
            name = "AndroidX Security Crypto",
            artifact = "androidx.security:security-crypto",
            version = "1.1.0-alpha06",
            license = "Apache-2.0",
            description = "基于 Android Keystore 硬件安全芯片的凭证加密存储库",
            url = "https://developer.android.com/jetpack/androidx"
        ),
        ThirdPartyLibrary(
            name = "AndroidX NavigationEvent Compose",
            artifact = "androidx.navigationevent:navigationevent-compose",
            version = "1.0.0",
            license = "Apache-2.0",
            description = "Compose 导航事件与多页面状态流转管理",
            url = "https://developer.android.com/jetpack/androidx"
        )
    )
}
