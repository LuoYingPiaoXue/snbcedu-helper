package com.snbc.eduhelper.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.snbc.eduhelper.data.model.DormElectricityInfo
import com.snbc.eduhelper.data.network.ElectricityMeterParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class DormElectricityRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("snbc_dorm_electricity_prefs", Context.MODE_PRIVATE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _boundDormRoomFlow = MutableStateFlow<String?>(null)
    val boundDormRoomFlow: StateFlow<String?> = _boundDormRoomFlow.asStateFlow()

    private val _latestElectricityInfoFlow = MutableStateFlow<DormElectricityInfo?>(null)
    val latestElectricityInfoFlow: StateFlow<DormElectricityInfo?> = _latestElectricityInfoFlow.asStateFlow()

    init {
        val savedRoom = prefs.getString(KEY_BOUND_DORM_ROOM, null)
        _boundDormRoomFlow.value = savedRoom?.ifBlank { null }
    }

    /**
     * 绑定宿舍房间号
     */
    fun bindRoom(room: String) {
        val trimmed = room.trim()
        if (trimmed.isNotBlank()) {
            _boundDormRoomFlow.value = trimmed
            prefs.edit().putString(KEY_BOUND_DORM_ROOM, trimmed).apply()
        }
    }

    /**
     * 解绑/重置宿舍房间号
     */
    fun unbindRoom() {
        _boundDormRoomFlow.value = null
        _latestElectricityInfoFlow.value = null
        prefs.edit().remove(KEY_BOUND_DORM_ROOM).apply()
    }

    /**
     * 查询宿舍电表数据
     *
     * @param room 房间号 (如 "3-302")
     */
    suspend fun fetchElectricityInfo(room: String): Result<DormElectricityInfo> = withContext(Dispatchers.IO) {
        val trimmedRoom = room.trim()
        if (trimmedRoom.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("房间名称不能为空"))
        }

        try {
            val formBody = FormBody.Builder()
                .add("fjmc", trimmedRoom)
                .build()

            val request = Request.Builder()
                .url(QUERY_URL)
                .post(formBody)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build()

            val response = client.newCall(request).execute()
            val html = response.body?.string() ?: ""
            val code = response.code
            response.close()

            if (!response.isSuccessful || html.isBlank()) {
                return@withContext Result.failure(IOException("电表服务请求失败 (HTTP $code)"))
            }

            val info = ElectricityMeterParser.parseHtml(html, trimmedRoom)
            _latestElectricityInfoFlow.value = info
            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val KEY_BOUND_DORM_ROOM = "key_bound_dorm_room"
        private const val QUERY_URL = "http://zndb.snouedu.cn/admin/sys!chaxun.action"

        @Volatile
        private var instance: DormElectricityRepository? = null

        fun init(context: Context): DormElectricityRepository {
            return instance ?: synchronized(this) {
                instance ?: DormElectricityRepository(context.applicationContext).also { instance = it }
            }
        }

        fun getInstance(): DormElectricityRepository {
            return instance ?: error("DormElectricityRepository is not initialized. Call init(context) first.")
        }
    }
}
