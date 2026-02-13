package com.teams.usermanagement.service.impl;

import cn.hutool.core.util.StrUtil;
import com.teams.usermanagement.dto.LoginDTO;
import com.teams.usermanagement.entity.LoginLog;
import com.teams.usermanagement.entity.User;
import com.teams.usermanagement.exception.BusinessException;
import com.teams.usermanagement.mapper.LoginLogMapper;
import com.teams.usermanagement.mapper.UserMapper;
import com.teams.usermanagement.security.CustomUserPrincipal;
import com.teams.usermanagement.security.JwtTokenProvider;
import com.teams.usermanagement.service.AuthService;
import com.teams.usermanagement.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Authentication Service Implementation
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;
    private final LoginLogMapper loginLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(LoginDTO loginDTO) {
        // Check login attempts
        Long failedCount = loginLogMapper.countRecentFailedLogins(loginDTO.getUsername(), 30);
        if (failedCount >= 5) {
            recordLoginLog(loginDTO.getUsername(), loginDTO, null, "Account locked due to too many failed attempts", 0);
            throw new BusinessException("Account locked due to too many failed attempts, please try again later");
        }

        try {
            // Authenticate
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDTO.getUsername(),
                            loginDTO.getPassword()
                    )
            );

            CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
            User user = principal.getUser();

            // Check user status
            if (user.getStatus() != 1) {
                String message = user.getStatus() == 0 ? "Account is disabled" : "Account is locked";
                recordLoginLog(user.getUsername(), loginDTO, user, message, 0);
                throw new BusinessException(message);
            }

            // Generate tokens
            List<String> roles = principal.getRoles();
            List<String> permissions = principal.getPermissions();

            String accessToken = tokenProvider.generateToken(user.getId(), user.getUsername(), roles, permissions);
            String refreshToken = tokenProvider.generateRefreshToken(user.getId());

            // Update last login info
            userMapper.updateLastLogin(user.getId(), getClientIp());

            // Record login log
            recordLoginLog(user.getUsername(), loginDTO, user, "Login successful", 1);

            // Build response
            LoginVO response = new LoginVO();
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            response.setExpiresIn(tokenProvider.getExpirationSeconds());

            LoginVO.UserInfo userInfo = new LoginVO.UserInfo();
            userInfo.setId(user.getId());
            userInfo.setUsername(user.getUsername());
            userInfo.setRealName(user.getRealName());
            userInfo.setNickname(user.getNickname());
            userInfo.setEmail(user.getEmail());
            userInfo.setPhone(user.getPhone());
            userInfo.setAvatar(user.getAvatar());
            userInfo.setDepartmentId(user.getDepartmentId());
            userInfo.setIsAdmin(user.getIsAdmin());
            userInfo.setType(user.getType());
            response.setUserInfo(userInfo);

            log.info("User login successful: {}", user.getUsername());
            return response;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            recordLoginLog(loginDTO.getUsername(), loginDTO, null, "Login failed: " + e.getMessage(), 0);
            log.error("Login failed for user {}: {}", loginDTO.getUsername(), e.getMessage());
            throw new BusinessException("Username or password is incorrect");
        }
    }

    @Override
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            SecurityContextHolder.clearContext();
            log.info("User logged out");
        }
    }

    @Override
    public String refreshToken(String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            throw new BusinessException("Refresh token cannot be empty");
        }

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("Invalid or expired refresh token");
        }

        Long userId = tokenProvider.getUserIdFromToken(refreshToken);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("Account is disabled or locked");
        }

        // Get user roles and permissions
        List<String> roles = userMapper.selectRolesByUserId(userId).stream()
                .map(role -> role.getRoleCode())
                .toList();

        List<String> permissions = userMapper.selectPermissionsByUserId(userId).stream()
                .map(permission -> permission.getPermissionCode())
                .toList();

        return tokenProvider.generateToken(userId, user.getUsername(), roles, permissions);
    }

    @Override
    public LoginVO.UserInfo getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserPrincipal)) {
            throw new BusinessException("Unable to get current user information");
        }

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();

        LoginVO.UserInfo userInfo = new LoginVO.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setNickname(user.getNickname());
        userInfo.setEmail(user.getEmail());
        userInfo.setPhone(user.getPhone());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setDepartmentId(user.getDepartmentId());
        userInfo.setIsAdmin(user.getIsAdmin());
        userInfo.setType(user.getType());

        return userInfo;
    }

    /**
     * Record login log
     */
    private void recordLoginLog(String username, LoginDTO loginDTO, User user, String message, Integer status) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(username);
            loginLog.setLoginType(loginDTO.getLoginType());
            loginLog.setOperatorId(user != null ? user.getId() : null);
            loginLog.setOperatorName(user != null ? user.getRealName() : null);
            loginLog.setLoginIp(getClientIp());
            loginLog.setBrowser("Unknown");
            loginLog.setOs("Unknown");
            loginLog.setStatus(status);
            loginLog.setMsg(message);
            loginLog.setLoginTime(LocalDateTime.now());

            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            log.error("Failed to record login log: {}", e.getMessage());
        }
    }

    /**
     * Get client IP address
     */
    private String getClientIp() {
        try {
            org.springframework.web.context.request.RequestAttributes requestAttributes =
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                HttpServletRequest request =
                        ((org.springframework.web.context.request.ServletRequestAttributes) requestAttributes).getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                return ip;
            }
        } catch (Exception e) {
            log.error("Failed to get client IP: {}", e.getMessage());
        }
        return "Unknown";
    }
}
