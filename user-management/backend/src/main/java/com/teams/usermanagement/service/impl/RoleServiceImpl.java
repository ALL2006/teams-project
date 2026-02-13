package com.teams.usermanagement.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teams.usermanagement.dto.RoleDTO;
import com.teams.usermanagement.entity.Role;
import com.teams.usermanagement.entity.RolePermission;
import com.teams.usermanagement.exception.BusinessException;
import com.teams.usermanagement.mapper.PermissionMapper;
import com.teams.usermanagement.mapper.RoleMapper;
import com.teams.usermanagement.mapper.RolePermissionMapper;
import com.teams.usermanagement.mapper.UserRoleMapper;
import com.teams.usermanagement.query.RoleQuery;
import com.teams.usermanagement.service.RoleService;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.PermissionVO;
import com.teams.usermanagement.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Role Service Implementation
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RolePermissionMapper rolePermissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public PageResult<RoleVO> selectRolePage(RoleQuery query) {
        Page<RoleVO> page = new Page<>(query.getCurrent(), query.getSize());
        IPage<RoleVO> result = baseMapper.selectRolePage(page, query);
        return PageResult.of(result);
    }

    @Override
    public RoleVO selectRoleDetailById(Long roleId) {
        RoleVO roleVO = baseMapper.selectRoleDetailById(roleId);
        if (roleVO != null) {
            // Load permissions
            List<Long> permissionIds = permissionMapper.selectPermissionIdsByRoleId(roleId);
            roleVO.setPermissionIds(permissionIds);
        }
        return roleVO;
    }

    @Override
    public List<RoleVO> selectAllRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getStatus, 1)
                .orderByAsc(Role::getSortOrder);

        List<Role> roles = baseMapper.selectList(wrapper);
        return roles.stream()
                .map(role -> BeanUtil.copyProperties(role, RoleVO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(RoleDTO roleDTO) {
        // Check if role code exists
        if (checkRoleCodeExists(roleDTO.getRoleCode(), null)) {
            throw new BusinessException("Role code already exists");
        }

        Role role = BeanUtil.copyProperties(roleDTO, Role.class);
        role.setDataScope(roleDTO.getDataScope() != null ? roleDTO.getDataScope() : 1);
        role.setStatus(roleDTO.getStatus() != null ? roleDTO.getStatus() : 1);
        role.setIsSystem(roleDTO.getIsSystem() != null ? roleDTO.getIsSystem() : 0);
        role.setSortOrder(roleDTO.getSortOrder() != null ? roleDTO.getSortOrder() : 0);

        baseMapper.insert(role);

        // Assign permissions
        if (roleDTO.getPermissionIds() != null && roleDTO.getPermissionIds().size() > 0) {
            assignPermissions(role.getId(), roleDTO.getPermissionIds().toArray(new Long[0]));
        }

        log.info("Role created successfully: {}", role.getRoleName());
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer updateRole(Long roleId, RoleDTO roleDTO) {
        Role existRole = baseMapper.selectById(roleId);
        if (existRole == null) {
            throw new BusinessException("Role does not exist");
        }

        // Check if it's a system role
        if (existRole.getIsSystem() != null && existRole.getIsSystem() == 1) {
            throw new BusinessException("Cannot modify system role");
        }

        // Check if role code exists
        if (checkRoleCodeExists(roleDTO.getRoleCode(), roleId)) {
            throw new BusinessException("Role code already exists");
        }

        Role role = BeanUtil.copyProperties(roleDTO, Role.class);
        role.setId(roleId);

        int result = baseMapper.updateById(role);

        // Update permissions
        if (roleDTO.getPermissionIds() != null) {
            assignPermissions(roleId, roleDTO.getPermissionIds().toArray(new Long[0]));
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer deleteRole(Long roleId) {
        Role role = baseMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("Role does not exist");
        }

        // Check if it's a system role
        if (role.getIsSystem() != null && role.getIsSystem() == 1) {
            throw new BusinessException("Cannot delete system role");
        }

        // Check if role has users
        Long userCount = userRoleMapper.countUsersByRoleId(roleId);
        if (userCount > 0) {
            throw new BusinessException("Role has users, cannot delete");
        }

        // Delete role permission relations
        rolePermissionMapper.deleteByRoleId(roleId);

        return baseMapper.deleteById(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer assignPermissions(Long roleId, Long[] permissionIds) {
        Role role = baseMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("Role does not exist");
        }

        // Delete existing permission relations
        rolePermissionMapper.deleteByRoleId(roleId);

        // Insert new permission relations
        if (permissionIds != null && permissionIds.length > 0) {
            List<RolePermission> rolePermissions = new ArrayList<>();
            for (Long permissionId : permissionIds) {
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                rolePermissions.add(rolePermission);
            }
            rolePermissionMapper.batchInsert(rolePermissions);
        }

        return permissionIds != null ? permissionIds.length : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer assignDataScope(Long roleId, Long[] deptIds) {
        Role role = baseMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("Role does not exist");
        }

        // Implementation for data scope assignment
        // This would use sys_role_data_scope table
        // For now, return success
        return deptIds != null ? deptIds.length : 0;
    }

    @Override
    public List<RoleVO> getRolesByUserId(Long userId) {
        List<Role> roles = baseMapper.selectRolesByUserId(userId);
        return roles.stream()
                .map(role -> BeanUtil.copyProperties(role, RoleVO.class))
                .collect(Collectors.toList());
    }

    @Override
    public Boolean checkRoleCodeExists(String roleCode, Long roleId) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, roleCode);
        if (roleId != null) {
            wrapper.ne(Role::getId, roleId);
        }
        return baseMapper.selectCount(wrapper) > 0;
    }
}
