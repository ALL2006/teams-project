package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teams.usermanagement.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * User Role Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {

    /**
     * Delete user roles by user ID
     *
     * @param userId user ID
     * @return affected rows
     */
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * Delete user roles by role ID
     *
     * @param roleId role ID
     * @return affected rows
     */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * Batch insert user roles
     *
     * @param userRoles user role list
     * @return affected rows
     */
    int batchInsert(@Param("userRoles") List<UserRole> userRoles);

    /**
     * Count users by role ID
     *
     * @param roleId role ID
     * @return user count
     */
    Long countUsersByRoleId(@Param("roleId") Long roleId);
}
