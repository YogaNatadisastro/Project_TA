package com.example.cat_apps_ta.di.model.student.classroom

import com.google.gson.annotations.SerializedName

data class StudentClassroomResponse(

	@field:SerializedName("student_classrooms")
	val studentClassrooms: List<StudentClassroomsItem?>? = null,

	@field:SerializedName("user")
	val user: User? = null
)

data class User(

	@field:SerializedName("role_id")
	val roleId: Int? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("username")
	val username: String? = null
)

data class StudentClassroomsItem(

	@field:SerializedName("joined_at")
	val joinedAt: String? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("classroom")
	val classroom: Classroom? = null,

	@field:SerializedName("id")
	val id: Int? = null
)

data class Classroom(

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("class_name")
	val className: String? = null
)
