package com.example.cat_apps_ta.di.model.module

import com.google.gson.annotations.SerializedName

data class ModuleResourceResponse(

	@field:SerializedName("resourceId")
	val resourceId: Int? = null,

	@field:SerializedName("moduleName")
	val moduleName: String? = null,

	@field:SerializedName("resourceName")
	val resourceName: String? = null,

	@field:SerializedName("moduleID")
	val moduleID: String? = null
)
