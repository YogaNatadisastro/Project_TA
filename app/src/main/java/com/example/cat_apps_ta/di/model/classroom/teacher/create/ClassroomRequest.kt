package com.example.cat_apps_ta.di.model.classroom.teacher.create

import com.google.gson.annotations.SerializedName

data class ClassroomRequest(

	@field:SerializedName("subject_id")
	val subjectId: Int? = null,

	@field:SerializedName("enroll_key")
	val enrollKey: String? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("class_name")
	val className: String? = null
)
