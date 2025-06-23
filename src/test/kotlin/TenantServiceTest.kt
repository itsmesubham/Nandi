// File: src/test/kotlin/com/fnetrix/authservice/services/TenantServiceTest.kt
package com.fnetrix.authservice.services

import com.fnetrix.authservice.dto.TenantRegisterRequest
import com.fnetrix.authservice.dto.TenantUpdateRequest
import com.fnetrix.authservice.models.Tenant
import com.fnetrix.authservice.repo.TenantRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.verify
import org.springframework.dao.EmptyResultDataAccessException
import java.util.*

class TenantServiceTest {
    private lateinit var tenantRepository: TenantRepository
    private lateinit var tenantService: TenantService

    @BeforeEach
    fun setUp() {
        tenantRepository = mockk(relaxed = true)
        tenantService = TenantService(tenantRepository)
    }

    @Test
    fun `registerTenant should save and return new tenant`() {
        val req = TenantRegisterRequest("TestOrg", "test.com", null.toString(), null)
        val tenant = Tenant(1, "TestOrg", "test.com", null, null, null, null, null)
        every { tenantRepository.save(any()) } returns tenant

        val result = tenantService.registerTenant(req)

        assertEquals("TestOrg", result.name)
        assertEquals("test.com", result.domain)
        verify(exactly = 1) { tenantRepository.save(any()) }
    }

    @Test
    fun `getAllTenants should return all tenants`() {
        val tenants = listOf(Tenant(1, "A", "a.com", null, null, null, null, null),
            Tenant(2, "B", "b.com", null, null, null, null, null))
        every { tenantRepository.findAll() } returns tenants

        val result = tenantService.getAllTenants()
        assertEquals(2, result.size)
        assertEquals("A", result[0].name)
        verify { tenantRepository.findAll() }
    }

    @Test
    fun `getTenantById should return tenant when exists`() {
        val tenant = Tenant(1, "TestOrg", "test.com", null, null, null, null, null)
        every { tenantRepository.findById(1) } returns Optional.of(tenant)

        val result = tenantService.getTenantById(1)
        assertNotNull(result)
        assertEquals(1, result?.tenantId)
        verify { tenantRepository.findById(1) }
    }

    @Test
    fun `getTenantById should return null when not exists`() {
        every { tenantRepository.findById(1) } returns Optional.empty()
        val result = tenantService.getTenantById(1)
        assertNull(result)
    }

    @Test
    fun `updateTenant should update tenant fields`() {
        val oldTenant = Tenant(1, "OldName", "olddomain.com", null, null, null, null, null)
        val dto = TenantUpdateRequest(
            name = "NewName", domain = null, brandingJson = null, configJson = null,
            enabledAuthMethods = TODO()
        )
        every { tenantRepository.findById(1) } returns Optional.of(oldTenant)
        every { tenantRepository.save(any()) } answers { firstArg() }

        val result = tenantService.updateTenant(1, dto)
        assertEquals("NewName", result?.name)
        assertEquals("olddomain.com", result?.domain)
        verify { tenantRepository.save(any()) }
    }

    @Test
    fun `updateTenant should return null if tenant not found`() {
        every { tenantRepository.findById(1) } returns Optional.empty()
        val dto = TenantUpdateRequest(
            name = "NewName",
            domain = TODO(),
            brandingJson = TODO(),
            enabledAuthMethods = TODO(),
            configJson = TODO()
        )
        val result = tenantService.updateTenant(1, dto)
        assertNull(result)
    }

    @Test
    fun `deleteTenant should call deleteById`() {
        every { tenantRepository.deleteById(1) } returns Unit
        tenantService.deleteTenant(1)
        verify { tenantRepository.deleteById(1) }
    }

    @Test
    fun `deleteTenant should handle non-existing tenant gracefully`() {
        every { tenantRepository.deleteById(99) } throws EmptyResultDataAccessException(1)
        assertDoesNotThrow { tenantService.deleteTenant(99) }
    }
}
