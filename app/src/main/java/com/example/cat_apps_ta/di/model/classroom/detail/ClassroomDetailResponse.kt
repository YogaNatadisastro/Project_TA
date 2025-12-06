package com.example.cat_apps_ta.di.model.classroom.detail

import com.google.gson.annotations.SerializedName

data class ClassroomDetailResponse(

	@field:SerializedName("joined_at")
	val joinedAt: String? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("classroom")
	val classroom: ClassroomDetail? = null
)

data class ClassroomDetail(

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("class_name")
	val className: String? = null
)
