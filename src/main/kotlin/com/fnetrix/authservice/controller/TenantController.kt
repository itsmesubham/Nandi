package com.fnetrix.authservice.controller

import com.fnetrix.authservice.dto.TenantRegisterRequest
import com.fnetrix.authservice.dto.TenantUpdateRequest
import com.fnetrix.authservice.models.Tenant
import com.fnetrix.authservice.services.TenantService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/tenants")
class TenantController(private val tenantService: TenantService) {

    @PostMapping("/register")
    fun registerTenant(@RequestBody dto: TenantRegisterRequest): ResponseEntity<Tenant> {
        val tenant = tenantService.registerTenant(dto)
        return ResponseEntity.ok(tenant)
    }

    @GetMapping("/list")
    fun listTenants(): ResponseEntity<List<Tenant>> =
        ResponseEntity.ok(tenantService.getAllTenants())

    @GetMapping("/{id}")
    fun getTenant(@PathVariable id: Long): ResponseEntity<Tenant> =
        tenantService.getTenantById(id)?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()

    @PutMapping("/{id}")
    fun updateTenant(@PathVariable id: Long, @RequestBody dto: TenantUpdateRequest): ResponseEntity<Tenant> {
        val updated = tenantService.updateTenant(id, dto)
        return updated?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()
    }

    @DeleteMapping("/{id}")
    fun deleteTenant(@PathVariable id: Long): ResponseEntity<Void> {
        tenantService.deleteTenant(id)
        return ResponseEntity.noContent().build()
    }
}
