package com.fnetrix.authservice.models

enum class TokenType {
    JWT, OAUTH2, SAML, SESSION
}

enum class UserStatus {
    ACTIVE, INACTIVE, LOCKED, PENDING, DELETED
}

enum class PluginType {
    PASSWORD, OTP, SAML, OAUTH2, WEBAUTHN
}

enum class AuditAction {
    LOGIN, LOGOUT, REGISTER, TOKEN_ISSUE, TOKEN_REVOKE, PLUGIN_ENABLE, PLUGIN_DISABLE, MFA_ENROLL, MFA_VERIFY
}
