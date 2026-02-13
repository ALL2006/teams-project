package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teams.usermanagement.entity.Role;
import com.teams.usermanagement.query.RoleQuery;
import com.teams.usermanagement.vo.RoleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Role Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * Query role page with details
     *
     * @param page  pagination object
     * @param query query condition
     * @return role page
     */
    IPage<RoleVO> selectRolePage(Page<RoleVO> page, @Param("query") RoleQuery query);

    /**
     * Query role details by ID
     *
     * @param roleId role ID
     * @return role details
     */
    RoleVO selectRoleDetailById(@Param("roleId") Long roleId);

    /**
     * Query all roles by user ID
     *
     * @param userId user ID
     * @return role list
     */
    List<Role> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * Query role codes by user ID
     *
     * @param userId user ID
     * @return role code list
     */
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * Query role IDs by user ID
     *
     * @param userId user ID
     * @return role ID list
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
