package com.example.cat_apps_ta.di.model.classroom.teacher

import com.google.gson.annotations.SerializedName

data class ClassroomResponse(

	@field:SerializedName("classrooms")
	val classrooms: List<ClassroomsItem?>? = null,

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

data class ClassroomsItem(

	@field:SerializedName("enroll_key")
	val enrollKey: String? = null,

	@field:SerializedName("subject")
	val subject: Subject? = null,

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("class_name")
	val className: String? = null,

	@field:SerializedName("user")
	val user: User? = null
)

data class Subject(

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: Int? = null
)
