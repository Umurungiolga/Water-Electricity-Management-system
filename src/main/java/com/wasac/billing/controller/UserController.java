package com.wasac.billing.controller;

import com.wasac.billing.domain.enums.Role;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.user.UserResponse;
import com.wasac.billing.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "1. User Management", description = "Administer system users (ADMIN only)")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all users (ADMIN)")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate / deactivate a user (ADMIN)")
    public UserResponse setStatus(@PathVariable Long id, @RequestParam Status status) {
        return userService.setStatus(id, status);
    }

    @PatchMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Replace a user's roles (ADMIN)")
    public UserResponse setRoles(@PathVariable Long id, @RequestBody Set<Role> roles) {
        return userService.setRoles(id, roles);
    }
}
