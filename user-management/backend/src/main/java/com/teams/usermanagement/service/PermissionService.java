package com.teams.usermanagement.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teams.usermanagement.dto.PermissionDTO;
import com.teams.usermanagement.entity.Permission;
import com.teams.usermanagement.vo.PermissionVO;

import java.util.List;

/**
 * Permission Service Interface
 *
 * @author Teams
 * @since 1.0.0
 */
public interface PermissionService extends IService<Permission> {

    /**
     * Query all permissions (tree structure)
     *
     * @param status status filter
     * @return permission tree
     */
    List<PermissionVO> selectPermissionTree(Integer status);

    /**
     * Query permissions by type
     *
     * @param type   permission type
     * @param status status filter
     * @return permission list
     */
    List<PermissionVO> selectPermissionsByType(String type, Integer status);

    /**
     * Query menu permissions for user
     *
     * @param userId user ID
     * @return permission tree
     */
    List<PermissionVO> selectMenuPermissionsByUserId(Long userId);

    /**
     * Query permission detail by ID
     *
     * @param permissionId permission ID
     * @return permission detail
     */
    PermissionVO selectPermissionDetailById(Long permissionId);

    /**
     * Create permission
     *
     * @param permissionDTO permission data
     * @return created permission ID
     */
    Long createPermission(PermissionDTO permissionDTO);

    /**
     * Update permission
     *
     * @param permissionId   permission ID
     * @param permissionDTO permission data
     * @return affected rows
     */
    Integer updatePermission(Long permissionId, PermissionDTO permissionDTO);

    /**
     * Delete permission
     *
     * @param permissionId permission ID
     * @return affected rows
     */
    Integer deletePermission(Long permissionId);

    /**
     * Get permission codes by user ID
     *
     * @param userId user ID
     * @return permission code list
     */
    List<String> getPermissionCodesByUserId(Long userId);

    /**
     * Check if permission code exists
     *
     * @param permissionCode permission code
     * @param permissionId   permission ID (for update)
     * @return true if exists
     */
    Boolean checkPermissionCodeExists(String permissionCode, Long permissionId);
}
