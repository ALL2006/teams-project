package com.teams.usermanagement.controller;

import com.teams.usermanagement.dto.UserDTO;
import com.teams.usermanagement.query.UserQuery;
import com.teams.usermanagement.service.UserService;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.Result;
import com.teams.usermanagement.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User Controller
 *
 * @author Teams
 * @since 1.0.0
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User Management APIs")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAuthority('user:query')")
    @Operation(summary = "Query user page")
    public Result<PageResult<UserVO>> getUserPage(UserQuery query) {
        PageResult<UserVO> pageResult = userService.selectUserPage(query);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user:query')")
    @Operation(summary = "Query user detail")
    public Result<UserVO> getUserById(@Parameter(description = "User ID") @PathVariable Long id) {
        UserVO userVO = userService.selectUserDetailById(id);
        return Result.success(userVO);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('user:create')")
    @Operation(summary = "Create user")
    public Result<Long> createUser(@Valid @RequestBody UserDTO userDTO) {
        Long userId = userService.createUser(userDTO);
        return Result.success("User created successfully", userId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('user:update')")
    @Operation(summary = "Update user")
    public Result<Void> updateUser(
            @Parameter(description = "User ID") @PathVariable Long id,
            @Valid @RequestBody UserDTO userDTO) {
        userService.updateUser(id, userDTO);
        return Result.success("User updated successfully");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('user:delete')")
    @Operation(summary = "Delete user")
    public Result<Void> deleteUser(@Parameter(description = "User ID") @PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("User deleted successfully");
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('user:delete')")
    @Operation(summary = "Batch delete users")
    public Result<Void> batchDeleteUsers(@RequestBody Long[] ids) {
        userService.batchDeleteUsers(ids);
        return Result.success("Users deleted successfully");
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('user:update')")
    @Operation(summary = "Update user status")
    public Result<Void> updateUserStatus(
            @Parameter(description = "User ID") @PathVariable Long id,
            @Parameter(description = "Status (0: disabled, 1: enabled)") @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success("User status updated successfully");
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('user:reset-password')")
    @Operation(summary = "Reset user password")
    public Result<Void> resetPassword(@Parameter(description = "User ID") @PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("Password reset successfully");
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:update')")
    @Operation(summary = "Assign roles to user")
    public Result<Void> assignRoles(
            @Parameter(description = "User ID") @PathVariable Long id,
            @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds.toArray(new Long[0]));
        return Result.success("Roles assigned successfully");
    }

    @GetMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:query')")
    @Operation(summary = "Query user roles")
    public Result<List<?>> getUserRoles(@Parameter(description = "User ID") @PathVariable Long id) {
        return Result.success(userService.getUserRoles(id));
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('user:query')")
    @Operation(summary = "Query user permissions")
    public Result<List<String>> getUserPermissions(@Parameter(description = "User ID") @PathVariable Long id) {
        return Result.success(userService.getUserPermissions(id));
    }

    @GetMapping("/check-username")
    @Operation(summary = "Check if username exists")
    public Result<Boolean> checkUsernameExists(
            @Parameter(description = "Username") @RequestParam String username,
            @Parameter(description = "User ID (for update)") @RequestParam(required = false) Long userId) {
        return Result.success(userService.checkUsernameExists(username, userId));
    }

    @GetMapping("/check-email")
    @Operation(summary = "Check if email exists")
    public Result<Boolean> checkEmailExists(
            @Parameter(description = "Email") @RequestParam String email,
            @Parameter(description = "User ID (for update)") @RequestParam(required = false) Long userId) {
        return Result.success(userService.checkEmailExists(email, userId));
    }
}
