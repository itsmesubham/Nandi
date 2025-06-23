package com.fnetrix.authservice.dto

data class TenantUpdateRequest(
    val name: String?,
    val domain: String?,
    val brandingJson: String?,
    val enabledAuthMethods: Set<String>?,
    val configJson: String?
)