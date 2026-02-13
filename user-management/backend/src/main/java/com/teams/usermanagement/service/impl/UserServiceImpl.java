package com.teams.usermanagement.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teams.usermanagement.dto.ChangePasswordDTO;
import com.teams.usermanagement.dto.UserDTO;
import com.teams.usermanagement.entity.User;
import com.teams.usermanagement.entity.UserRole;
import com.teams.usermanagement.exception.BusinessException;
import com.teams.usermanagement.mapper.UserMapper;
import com.teams.usermanagement.mapper.UserRoleMapper;
import com.teams.usermanagement.query.UserQuery;
import com.teams.usermanagement.service.PermissionService;
import com.teams.usermanagement.service.RoleService;
import com.teams.usermanagement.service.UserService;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.RoleVO;
import com.teams.usermanagement.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * User Service Implementation
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserRoleMapper userRoleMapper;
    private final RoleService roleService;
    private final PermissionService permissionService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<UserVO> selectUserPage(UserQuery query) {
        Page<UserVO> page = new Page<>(query.getCurrent(), query.getSize());
        IPage<UserVO> result = baseMapper.selectUserPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public UserVO selectUserDetailById(Long userId) {
        UserVO userVO = baseMapper.selectUserDetailById(userId);
        if (userVO != null) {
            // Load user roles
            List<RoleVO> roles = getUserRoles(userId);
            userVO.setRoles(roles);
        }
        return userVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserDTO userDTO) {
        // Check if username exists
        if (checkUsernameExists(userDTO.getUsername(), null)) {
            throw new BusinessException("Username already exists");
        }

        // Check if email exists
        if (StrUtil.isNotBlank(userDTO.getEmail()) && checkEmailExists(userDTO.getEmail(), null)) {
            throw new BusinessException("Email already exists");
        }

        User user = BeanUtil.copyProperties(userDTO, User.class);

        // Encode password if provided
        if (StrUtil.isNotBlank(userDTO.getPassword())) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        } else {
            // Set default password
            user.setPassword(passwordEncoder.encode("123456"));
        }

        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : 1);
        user.setType(userDTO.getType() != null ? userDTO.getType() : 1);
        user.setIsAdmin(userDTO.getIsAdmin() != null ? userDTO.getIsAdmin() : 0);

        baseMapper.insert(user);

        log.info("User created successfully: {}", user.getUsername());
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer updateUser(Long userId, UserDTO userDTO) {
        User existUser = baseMapper.selectById(userId);
        if (existUser == null) {
            throw new BusinessException("User does not exist");
        }

        // Check if username exists
        if (checkUsernameExists(userDTO.getUsername(), userId)) {
            throw new BusinessException("Username already exists");
        }

        // Check if email exists
        if (StrUtil.isNotBlank(userDTO.getEmail()) && checkEmailExists(userDTO.getEmail(), userId)) {
            throw new BusinessException("Email already exists");
        }

        User user = BeanUtil.copyProperties(userDTO, User.class);
        user.setId(userId);

        // Don't update password through this method
        user.setPassword(null);

        return baseMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer deleteUser(Long userId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }

        // Check if user is admin
        if (user.getIsAdmin() != null && user.getIsAdmin() == 1) {
            throw new BusinessException("Cannot delete administrator account");
        }

        // Delete user role relations
        userRoleMapper.deleteByUserId(userId);

        return baseMapper.deleteById(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer batchDeleteUsers(Long[] userIds) {
        for (Long userId : userIds) {
            deleteUser(userId);
        }
        return userIds.length;
    }

    @Override
    public Integer resetPassword(Long userId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }

        String defaultPassword = "123456";
        String encodedPassword = passwordEncoder.encode(defaultPassword);

        return baseMapper.resetPassword(userId, encodedPassword);
    }

    @Override
    public Integer changePassword(ChangePasswordDTO dto) {
        // Get current user ID from security context
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("Unable to get current user information");
        }

        // Verify old password
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("Old password is incorrect");
        }

        // Verify new password and confirm password match
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("New password and confirm password do not match");
        }

        // Encode new password
        String encodedPassword = passwordEncoder.encode(dto.getNewPassword());

        return baseMapper.resetPassword(userId, encodedPassword);
    }

    @Override
    public Integer updateUserStatus(Long userId, Integer status) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }

        user.setStatus(status);
        return baseMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer assignRoles(Long userId, Long[] roleIds) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }

        // Delete existing role relations
        userRoleMapper.deleteByUserId(userId);

        // Insert new role relations
        if (roleIds != null && roleIds.length > 0) {
            List<UserRole> userRoles = new ArrayList<>();
            for (Long roleId : roleIds) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoles.add(userRole);
            }
            userRoleMapper.batchInsert(userRoles);
        }

        return roleIds != null ? roleIds.length : 0;
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        return permissionService.getPermissionCodesByUserId(userId);
    }

    @Override
    public List<RoleVO> getUserRoles(Long userId) {
        return roleService.getRolesByUserId(userId);
    }

    @Override
    public Boolean checkUsernameExists(String username, Long userId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (userId != null) {
            wrapper.ne(User::getId, userId);
        }
        return baseMapper.selectCount(wrapper) > 0;
    }

    @Override
    public Boolean checkEmailExists(String email, Long userId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        if (userId != null) {
            wrapper.ne(User::getId, userId);
        }
        return baseMapper.selectCount(wrapper) > 0;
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
                if (principal instanceof com.teams.usermanagement.security.CustomUserPrincipal) {
                    return ((com.teams.usermanagement.security.CustomUserPrincipal) principal).getUserId();
                }
            }
        } catch (Exception e) {
            log.error("Failed to get current user ID: {}", e.getMessage());
        }
        return null;
    }
}
