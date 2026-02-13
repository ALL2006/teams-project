package com.teams.usermanagement.controller;

import com.teams.usermanagement.dto.ChangePasswordDTO;
import com.teams.usermanagement.dto.LoginDTO;
import com.teams.usermanagement.service.AuthService;
import com.teams.usermanagement.service.UserService;
import com.teams.usermanagement.vo.LoginVO;
import com.teams.usermanagement.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication APIs")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "User login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(loginVO);
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh access token")
    public Result<String> refreshToken(@RequestParam String refreshToken) {
        String newToken = authService.refreshToken(refreshToken);
        return Result.success(newToken);
    }

    @GetMapping("/current-user")
    @Operation(summary = "Get current user info")
    public Result<LoginVO.UserInfo> getCurrentUser() {
        LoginVO.UserInfo userInfo = authService.getCurrentUserInfo();
        return Result.success(userInfo);
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(dto);
        return Result.success("Password changed successfully");
    }
}
