package com.recipes.backend.controller;

import com.recipes.backend.dto.AdminUserDTO;
import com.recipes.backend.service.AdminUserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<AdminUserDTO> getUsers() {
        return adminUserService.getUsers();
    }

    @PutMapping("/{id}/role")
    public AdminUserDTO assignAdminRole(@PathVariable Long id) {
        return adminUserService.assignAdminRole(id);
    }
}