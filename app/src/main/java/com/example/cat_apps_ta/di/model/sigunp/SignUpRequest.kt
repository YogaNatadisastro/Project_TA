package com.example.cat_apps_ta.di.model.sigunp

import com.google.gson.annotations.SerializedName

data class SignUpRequest(

    @field:SerializedName("first_name")
    val firstName: String? = null,

    @field:SerializedName("last_name")
    val lastName: String? = null,

    @field:SerializedName("birth_date")
    val birthDate: String? = null,

    @field:SerializedName("username")
    val username: String? = null,

    @field:SerializedName("email")
    val email: String? = null,

    @field:SerializedName("password")
    val password: String,

    @field:SerializedName("role_id")
    val roleId: Int


)
