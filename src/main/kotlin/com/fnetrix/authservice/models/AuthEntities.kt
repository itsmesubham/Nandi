package com.fnetrix.authservice.models

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "tenants")
data class Tenant(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val tenantId: Long = 0,
    val name: String,
    val domain: String,
    @Lob val brandingJson: String? = null,
    val jwksUrl: String? = null,
    @Lob val samlMetadata: String? = null,
    @Lob val oauth2Metadata: String? = null,
    @Lob val configJson: String? = null,
    val createdAt: Instant = Instant.now()
)

@Entity
@Table(name = "users")
data class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userId: Long = 0,
    val tenantId: Long,
    val email: String,
    val passwordHash: String,
    @ElementCollection(fetch = FetchType.EAGER)
    val roles: Set<String> = setOf(),
    val mfaSecret: String? = null,
    @Enumerated(EnumType.STRING)
    val status: UserStatus = UserStatus.ACTIVE,
    val createdAt: Instant = Instant.now()
)

@Entity
@Table(name = "tokens")
data class Token(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val tokenId: Long = 0,
    val userId: Long,
    val tenantId: Long,
    @Enumerated(EnumType.STRING)
    val type: TokenType,
    @Lob val value: String,
    val expiresAt: Instant,
    val revoked: Boolean = false
)

@Entity
@Table(name = "roles")
data class Role(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val roleId: Long = 0,
    val tenantId: Long,
    val name: String,
    @ElementCollection(fetch = FetchType.EAGER)
    val permissions: Set<String> = setOf()
)

@Entity
@Table(name = "audit_events")
data class AuditEvent(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val eventId: Long = 0,
    val tenantId: Long,
    val userId: Long?,
    @Enumerated(EnumType.STRING)
    val action: AuditAction,
    val timestamp: Instant = Instant.now(),
    @Lob val dataJson: String? = null
)

@Entity
@Table(name = "plugin_configs")
data class PluginConfig(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val pluginId: Long = 0,
    val tenantId: Long,
    @Enumerated(EnumType.STRING)
    val type: PluginType,
    @Lob val configJson: String? = null,
    val enabled: Boolean = false
)
