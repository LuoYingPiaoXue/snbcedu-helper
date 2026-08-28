package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class StudentProfile(
    val studentId: String = "",
    val name: String = "",
    val department: String = "",
    val major: String = "",
    val className: String = "",
    val gender: String = "",
    val birthday: String = "",
    val ethnicity: String = ""
)
