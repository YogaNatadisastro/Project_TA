package com.example.cat_apps_ta.di.model.module

import com.google.gson.annotations.SerializedName

data class ModuleListResponse(

	@field:SerializedName("resources")
	val resources: List<ResourcesItem?>? = null
)

data class ResourcesItem(

	@field:SerializedName("resource_path")
	val resourcePath: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("resource_name")
	val resourceName: String? = null
)
