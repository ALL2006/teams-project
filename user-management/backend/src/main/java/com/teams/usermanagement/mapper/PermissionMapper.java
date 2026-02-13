package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teams.usermanagement.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Permission Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    /**
     * Query all permissions by user ID
     *
     * @param userId user ID
     * @return permission list
     */
    List<Permission> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * Query permission codes by user ID
     *
     * @param userId user ID
     * @return permission code list
     */
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);

    /**
     * Query all permissions by role ID
     *
     * @param roleId role ID
     * @return permission list
     */
    List<Permission> selectPermissionsByRoleId(@Param("roleId") Long roleId);

    /**
     * Query permission IDs by role ID
     *
     * @param roleId role ID
     * @return permission ID list
     */
    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * Query all permissions (tree structure)
     *
     * @param status status filter (null for all)
     * @return permission list
     */
    List<Permission> selectPermissionTree(@Param("status") Integer status);

    /**
     * Query permissions by type
     *
     * @param type   permission type (menu, button, API)
     * @param status status filter
     * @return permission list
     */
    List<Permission> selectPermissionsByType(@Param("type") String type, @Param("status") Integer status);

    /**
     * Query menu permissions for user
     *
     * @param userId user ID
     * @return menu permission list
     */
    List<Permission> selectMenuPermissionsByUserId(@Param("userId") Long userId);
}
