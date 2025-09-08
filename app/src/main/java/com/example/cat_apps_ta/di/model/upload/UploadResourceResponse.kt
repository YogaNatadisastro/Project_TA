package com.example.cat_apps_ta.di.model.upload

import com.google.gson.annotations.SerializedName

data class UploadResourceResponse(

	@field:SerializedName("resource_data")
	val resourceData: ResourceData? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResourceData(

	@field:SerializedName("resource_path")
	val resourcePath: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("resource_name")
	val resourceName: String? = null
)
