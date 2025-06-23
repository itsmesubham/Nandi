package com.fnetrix.authservice.services

import com.fnetrix.authservice.models.Tenant
import com.fnetrix.authservice.repo.TenantRepository
import com.fnetrix.authservice.dto.TenantRegisterRequest
import com.fnetrix.authservice.dto.TenantUpdateRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TenantService(private val tenantRepository: TenantRepository) {

    @Transactional
    fun registerTenant(dto: TenantRegisterRequest): Tenant {
        require(dto.name.isNotBlank()) { "Tenant name cannot be blank" }
        require(dto.domain.isNotBlank()) { "Domain cannot be blank" }

        val tenant = Tenant(
            name = dto.name,
            domain = dto.domain,
            brandingJson = dto.brandingJson,
            jwksUrl = null,
            samlMetadata = null,
            oauth2Metadata = null,
            configJson = dto.configJson
        )
        return tenantRepository.save(tenant)
    }

    fun getAllTenants(): List<Tenant> = tenantRepository.findAll()

    fun getTenantById(id: Long): Tenant? = tenantRepository.findById(id).orElse(null)

    @Transactional
    fun updateTenant(id: Long, dto: TenantUpdateRequest): Tenant? {
        val tenant = tenantRepository.findById(id).orElse(null) ?: return null
        val updated = tenant.copy(
            name = dto.name ?: tenant.name,
            domain = dto.domain ?: tenant.domain,
            brandingJson = dto.brandingJson ?: tenant.brandingJson,
            configJson = dto.configJson ?: tenant.configJson
        )
        return tenantRepository.save(updated)
    }

    @Transactional
    fun deleteTenant(id: Long) = tenantRepository.deleteById(id)
}
