package com.teams.usermanagement.controller;

import com.teams.usermanagement.dto.PermissionDTO;
import com.teams.usermanagement.service.PermissionService;
import com.teams.usermanagement.vo.Result;
import com.teams.usermanagement.vo.PermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Permission Controller
 *
 * @author Teams
 * @since 1.0.0
 */
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
@Tag(name = "Permission Management", description = "Permission Management APIs")
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('permission:query')")
    @Operation(summary = "Query permission tree")
    public Result<List<PermissionVO>> getPermissionTree(
            @Parameter(description = "Status filter") @RequestParam(required = false) Integer status) {
        List<PermissionVO> tree = permissionService.selectPermissionTree(status);
        return Result.success(tree);
    }

    @GetMapping("/type")
    @PreAuthorize("hasAuthority('permission:query')")
    @Operation(summary = "Query permissions by type")
    public Result<List<PermissionVO>> getPermissionsByType(
            @Parameter(description = "Permission type (menu, button, API)") @RequestParam String type,
            @Parameter(description = "Status filter") @RequestParam(required = false) Integer status) {
        List<PermissionVO> permissions = permissionService.selectPermissionsByType(type, status);
        return Result.success(permissions);
    }

    @GetMapping("/menu")
    @PreAuthorize("hasAuthority('permission:query')")
    @Operation(summary = "Query menu permissions for current user")
    public Result<List<PermissionVO>> getMenuPermissions() {
        Long userId = getCurrentUserId();
        List<PermissionVO> permissions = permissionService.selectMenuPermissionsByUserId(userId);
        return Result.success(permissions);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    @Operation(summary = "Query permission detail")
    public Result<PermissionVO> getPermissionById(@Parameter(description = "Permission ID") @PathVariable Long id) {
        PermissionVO permissionVO = permissionService.selectPermissionDetailById(id);
        return Result.success(permissionVO);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('permission:create')")
    @Operation(summary = "Create permission")
    public Result<Long> createPermission(@Valid @RequestBody PermissionDTO permissionDTO) {
        Long permissionId = permissionService.createPermission(permissionDTO);
        return Result.success("Permission created successfully", permissionId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:update')")
    @Operation(summary = "Update permission")
    public Result<Void> updatePermission(
            @Parameter(description = "Permission ID") @PathVariable Long id,
            @Valid @RequestBody PermissionDTO permissionDTO) {
        permissionService.updatePermission(id, permissionDTO);
        return Result.success("Permission updated successfully");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:delete')")
    @Operation(summary = "Delete permission")
    public Result<Void> deletePermission(@Parameter(description = "Permission ID") @PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("Permission deleted successfully");
    }

    @GetMapping("/check-code")
    @Operation(summary = "Check if permission code exists")
    public Result<Boolean> checkPermissionCodeExists(
            @Parameter(description = "Permission code") @RequestParam String permissionCode,
            @Parameter(description = "Permission ID (for update)") @RequestParam(required = false) Long permissionId) {
        return Result.success(permissionService.checkPermissionCodeExists(permissionCode, permissionId));
    }

    /**
     * Get current user ID
     */
    private Long getCurrentUserId() {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof String) {
                    return Long.parseLong((String) principal);
                }
                if (principal instanceof com.teams.usermanagement.security.CustomUserPrincipal customUserPrincipal) {
                    return customUserPrincipal.getUserId();
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
}
