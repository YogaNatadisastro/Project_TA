package com.example.cat_apps_ta.di.model.student.classroom.crete

import com.google.gson.annotations.SerializedName

data class StudentClassroomRequest(

	@field:SerializedName("enroll_key")
	val enrollKey: String? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null
)
