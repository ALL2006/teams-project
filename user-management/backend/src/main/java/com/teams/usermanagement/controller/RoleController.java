package com.teams.usermanagement.controller;

import com.teams.usermanagement.dto.RoleDTO;
import com.teams.usermanagement.query.RoleQuery;
import com.teams.usermanagement.service.RoleService;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.Result;
import com.teams.usermanagement.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Role Controller
 *
 * @author Teams
 * @since 1.0.0
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "Role Management APIs")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasAuthority('role:query')")
    @Operation(summary = "Query role page")
    public Result<PageResult<RoleVO>> getRolePage(RoleQuery query) {
        PageResult<RoleVO> pageResult = roleService.selectRolePage(query);
        return Result.success(pageResult);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('role:query')")
    @Operation(summary = "Query all roles")
    public Result<List<RoleVO>> getAllRoles() {
        List<RoleVO> roles = roleService.selectAllRoles();
        return Result.success(roles);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('role:query')")
    @Operation(summary = "Query role detail")
    public Result<RoleVO> getRoleById(@Parameter(description = "Role ID") @PathVariable Long id) {
        RoleVO roleVO = roleService.selectRoleDetailById(id);
        return Result.success(roleVO);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('role:create')")
    @Operation(summary = "Create role")
    public Result<Long> createRole(@Valid @RequestBody RoleDTO roleDTO) {
        Long roleId = roleService.createRole(roleDTO);
        return Result.success("Role created successfully", roleId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('role:update')")
    @Operation(summary = "Update role")
    public Result<Void> updateRole(
            @Parameter(description = "Role ID") @PathVariable Long id,
            @Valid @RequestBody RoleDTO roleDTO) {
        roleService.updateRole(id, roleDTO);
        return Result.success("Role updated successfully");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:delete')")
    @Operation(summary = "Delete role")
    public Result<Void> deleteRole(@Parameter(description = "Role ID") @PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("Role deleted successfully");
    }

    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:assign-permission')")
    @Operation(summary = "Assign permissions to role")
    public Result<Void> assignPermissions(
            @Parameter(description = "Role ID") @PathVariable Long id,
            @RequestBody List<Long> permissionIds) {
        roleService.assignPermissions(id, permissionIds.toArray(new Long[0]));
        return Result.success("Permissions assigned successfully");
    }

    @PutMapping("/{id}/data-scope")
    @PreAuthorize("hasAuthority('role:data-scope')")
    @Operation(summary = "Assign data scope departments to role")
    public Result<Void> assignDataScope(
            @Parameter(description = "Role ID") @PathVariable Long id,
            @RequestBody List<Long> deptIds) {
        roleService.assignDataScope(id, deptIds.toArray(new Long[0]));
        return Result.success("Data scope assigned successfully");
    }

    @GetMapping("/check-code")
    @Operation(summary = "Check if role code exists")
    public Result<Boolean> checkRoleCodeExists(
            @Parameter(description = "Role code") @RequestParam String roleCode,
            @Parameter(description = "Role ID (for update)") @RequestParam(required = false) Long roleId) {
        return Result.success(roleService.checkRoleCodeExists(roleCode, roleId));
    }
}
