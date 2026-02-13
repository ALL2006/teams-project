package com.teams.usermanagement.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teams.usermanagement.dto.RoleDTO;
import com.teams.usermanagement.entity.Role;
import com.teams.usermanagement.query.RoleQuery;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.RoleVO;

import java.util.List;

/**
 * Role Service Interface
 *
 * @author Teams
 * @since 1.0.0
 */
public interface RoleService extends IService<Role> {

    /**
     * Query role page
     *
     * @param query query condition
     * @return page result
     */
    PageResult<RoleVO> selectRolePage(RoleQuery query);

    /**
     * Query role detail by ID
     *
     * @param roleId role ID
     * @return role detail
     */
    RoleVO selectRoleDetailById(Long roleId);

    /**
     * Query all roles
     *
     * @return role list
     */
    List<RoleVO> selectAllRoles();

    /**
     * Create role
     *
     * @param roleDTO role data
     * @return created role ID
     */
    Long createRole(RoleDTO roleDTO);

    /**
     * Update role
     *
     * @param roleId  role ID
     * @param roleDTO role data
     * @return affected rows
     */
    Integer updateRole(Long roleId, RoleDTO roleDTO);

    /**
     * Delete role
     *
     * @param roleId role ID
     * @return affected rows
     */
    Integer deleteRole(Long roleId);

    /**
     * Assign permissions to role
     *
     * @param roleId       role ID
     * @param permissionIds permission ID list
     * @return affected rows
     */
    Integer assignPermissions(Long roleId, Long[] permissionIds);

    /**
     * Assign data scope departments to role
     *
     * @param roleId  role ID
     * @param deptIds department ID list
     * @return affected rows
     */
    Integer assignDataScope(Long roleId, Long[] deptIds);

    /**
     * Query roles by user ID
     *
     * @param userId user ID
     * @return role list
     */
    List<RoleVO> getRolesByUserId(Long userId);

    /**
     * Check if role code exists
     *
     * @param roleCode role code
     * @param roleId   role ID (for update)
     * @return true if exists
     */
    Boolean checkRoleCodeExists(String roleCode, Long roleId);
}
