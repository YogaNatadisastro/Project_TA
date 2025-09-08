package com.example.cat_apps_ta.di.model.subject

import com.google.gson.annotations.SerializedName

data class SubjectResponse(

	@field:SerializedName("SubjectResponse")
	val subjectResponse: List<SubjectResponseItem?>? = null
)

data class SubjectResponseItem(

	@field:SerializedName("subject_name")
	val subjectName: String? = null,

	@field:SerializedName("id")
	val id: Int? = null
)
