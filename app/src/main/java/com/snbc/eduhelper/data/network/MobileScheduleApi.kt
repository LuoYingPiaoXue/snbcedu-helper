package com.snbc.eduhelper.data.network

import com.snbc.eduhelper.data.model.CurriculumResponse
import com.snbc.eduhelper.data.model.StudentRosterResponse
import com.snbc.eduhelper.data.model.TeachingWeekResponse
import com.snbc.eduhelper.data.model.TimeModeResponse
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 强智移动端课表与教学周次 API 接口定义
 */
interface MobileScheduleApi {

    /**
     * 查询学期课表
     *
     * @param token JWT 鉴权 Token
     * @param week 查询周次："all" (全学期)、"" (当前教学周)、"1"~"20" (指定周)
     * @param timeModeId 课表时间模式 ID (默认留空)
     */
    @POST("student/curriculum")
    suspend fun getCurriculum(
        @Header("token") token: String,
        @Query("week") week: String = "all",
        @Query("kbjcmsid") timeModeId: String = ""
    ): CurriculumResponse

    /**
     * 获取当前学期有效教学周列表 (1~20 周)
     *
     * @param token JWT 鉴权 Token
     */
    @POST("teachingWeek")
    suspend fun getTeachingWeeks(
        @Header("token") token: String
    ): TeachingWeekResponse

    /**
     * 获取课表时间模式列表
     */
    @POST("Get_sjkbms")
    suspend fun getTimeModes(
        @Header("token") token: String
    ): TimeModeResponse

    /**
     * 查询指定课程排课任务的选课花名册
     *
     * @param token JWT 鉴权 Token
     * @param courseTaskId 教学任务 ID (jx0404id)
     */
    @POST("kbxkrsList")
    suspend fun getStudentRoster(
        @Header("token") token: String,
        @Query("jx0404id") courseTaskId: String
    ): StudentRosterResponse

    companion object {
        const val BASE_URL = "http://jwgl.snouedu.cn/njwhd/"

        fun create(): MobileScheduleApi {
            return OkHttpMobileScheduleApi()
        }
    }
}
