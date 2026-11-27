package com.example.a0112523013_fachrireyhan_p1.data.remote

/** DTO untuk merepresentasikan data user dari endpoint JSONPlaceholder `/users`. */
data class RemoteUserDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val website: String = "",
    val address: RemoteAddressDto? = null,
    val company: RemoteCompanyDto? = null
)

data class RemoteAddressDto(
    val street: String = "",
    val suite: String = "",
    val city: String = "",
    val zipcode: String = ""
)

data class RemoteCompanyDto(
    val name: String = "",
    val catchPhrase: String = ""
)
