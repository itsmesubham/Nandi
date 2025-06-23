package com.fnetrix.authservice.dto

data class TenantRegisterRequest(
    val name: String,
    val domain: String,
    val adminEmail: String,
    val brandingJson: String? = null,
    val enabledAuthMethods: Set<String> = setOf(),
    val configJson: String? = null
)
