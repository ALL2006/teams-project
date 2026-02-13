package com.teams.usermanagement.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teams.usermanagement.dto.PermissionDTO;
import com.teams.usermanagement.entity.Permission;
import com.teams.usermanagement.exception.BusinessException;
import com.teams.usermanagement.mapper.PermissionMapper;
import com.teams.usermanagement.mapper.RolePermissionMapper;
import com.teams.usermanagement.service.PermissionService;
import com.teams.usermanagement.vo.PermissionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Permission Service Implementation
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public List<PermissionVO> selectPermissionTree(Integer status) {
        List<Permission> permissions = baseMapper.selectPermissionTree(status);
        return buildPermissionTree(permissions, 0L);
    }

    @Override
    public List<PermissionVO> selectPermissionsByType(String type, Integer status) {
        List<Permission> permissions = baseMapper.selectPermissionsByType(type, status);
        return permissions.stream()
                .map(p -> BeanUtil.copyProperties(p, PermissionVO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<PermissionVO> selectMenuPermissionsByUserId(Long userId) {
        List<Permission> permissions = baseMapper.selectMenuPermissionsByUserId(userId);
        return buildPermissionTree(permissions, 0L);
    }

    @Override
    public PermissionVO selectPermissionDetailById(Long permissionId) {
        Permission permission = baseMapper.selectById(permissionId);
        return BeanUtil.copyProperties(permission, PermissionVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(PermissionDTO permissionDTO) {
        // Check if permission code exists
        if (checkPermissionCodeExists(permissionDTO.getPermissionCode(), null)) {
            throw new BusinessException("Permission code already exists");
        }

        Permission permission = BeanUtil.copyProperties(permissionDTO, Permission.class);
        permission.setParentId(permissionDTO.getParentId() != null ? permissionDTO.getParentId() : 0L);
        permission.setStatus(permissionDTO.getStatus() != null ? permissionDTO.getStatus() : 1);
        permission.setIsSystem(permissionDTO.getIsSystem() != null ? permissionDTO.getIsSystem() : 0);
        permission.setVisible(permissionDTO.getVisible() != null ? permissionDTO.getVisible() : 1);

        baseMapper.insert(permission);

        log.info("Permission created successfully: {}", permission.getPermissionName());
        return permission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer updatePermission(Long permissionId, PermissionDTO permissionDTO) {
        Permission existPermission = baseMapper.selectById(permissionId);
        if (existPermission == null) {
            throw new BusinessException("Permission does not exist");
        }

        // Check if it's a system permission
        if (existPermission.getIsSystem() != null && existPermission.getIsSystem() == 1) {
            throw new BusinessException("Cannot modify system permission");
        }

        // Check if permission code exists
        if (checkPermissionCodeExists(permissionDTO.getPermissionCode(), permissionId)) {
            throw new BusinessException("Permission code already exists");
        }

        Permission permission = BeanUtil.copyProperties(permissionDTO, Permission.class);
        permission.setId(permissionId);

        return baseMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer deletePermission(Long permissionId) {
        Permission permission = baseMapper.selectById(permissionId);
        if (permission == null) {
            throw new BusinessException("Permission does not exist");
        }

        // Check if it's a system permission
        if (permission.getIsSystem() != null && permission.getIsSystem() == 1) {
            throw new BusinessException("Cannot delete system permission");
        }

        // Check if permission has children
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getParentId, permissionId);
        Long childCount = baseMapper.selectCount(wrapper);
        if (childCount > 0) {
            throw new BusinessException("Permission has child permissions, cannot delete");
        }

        // Delete role permission relations
        rolePermissionMapper.deleteByPermissionId(permissionId);

        return baseMapper.deleteById(permissionId);
    }

    @Override
    public List<String> getPermissionCodesByUserId(Long userId) {
        return baseMapper.selectPermissionCodesByUserId(userId);
    }

    @Override
    public Boolean checkPermissionCodeExists(String permissionCode, Long permissionId) {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getPermissionCode, permissionCode);
        if (permissionId != null) {
            wrapper.ne(Permission::getId, permissionId);
        }
        return baseMapper.selectCount(wrapper) > 0;
    }

    /**
     * Build permission tree
     */
    private List<PermissionVO> buildPermissionTree(List<Permission> permissions, Long parentId) {
        List<PermissionVO> tree = new ArrayList<>();

        for (Permission permission : permissions) {
            if (permission.getParentId().equals(parentId)) {
                PermissionVO vo = BeanUtil.copyProperties(permission, PermissionVO.class);

                // Find children
                List<PermissionVO> children = buildPermissionTree(permissions, permission.getId());
                if (CollUtil.isNotEmpty(children)) {
                    vo.setChildren(children);
                    vo.setHasChildren(1);
                } else {
                    vo.setHasChildren(0);
                }

                tree.add(vo);
            }
        }

        return tree;
    }
}
