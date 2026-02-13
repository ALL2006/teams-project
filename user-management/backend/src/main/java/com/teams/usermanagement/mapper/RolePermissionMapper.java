package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teams.usermanagement.entity.RolePermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Role Permission Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {

    /**
     * Delete role permissions by role ID
     *
     * @param roleId role ID
     * @return affected rows
     */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * Delete role permissions by permission ID
     *
     * @param permissionId permission ID
     * @return affected rows
     */
    int deleteByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * Batch insert role permissions
     *
     * @param rolePermissions role permission list
     * @return affected rows
     */
    int batchInsert(@Param("rolePermissions") List<RolePermission> rolePermissions);
}
