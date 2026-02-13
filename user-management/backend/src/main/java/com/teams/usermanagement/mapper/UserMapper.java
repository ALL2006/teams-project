package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teams.usermanagement.entity.User;
import com.teams.usermanagement.query.UserQuery;
import com.teams.usermanagement.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * User Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * Query user page with details
     *
     * @param page  pagination object
     * @param query query condition
     * @return user page
     */
    IPage<UserVO> selectUserPage(Page<UserVO> page, @Param("query") UserQuery query);

    /**
     * Query user details by ID
     *
     * @param userId user ID
     * @return user details
     */
    UserVO selectUserDetailById(@Param("userId") Long userId);

    /**
     * Query user IDs by role ID
     *
     * @param roleId role ID
     * @return user ID list
     */
    List<Long> selectUserIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * Count users by department ID
     *
     * @param departmentId department ID
     * @return user count
     */
    Long countByDepartmentId(@Param("departmentId") Long departmentId);

    /**
     * Update user last login info
     *
     * @param userId user ID
     * @param ip     login IP
     * @return affected rows
     */
    int updateLastLogin(@Param("userId") Long userId, @Param("ip") String ip);

    /**
     * Reset user password
     *
     * @param userId   user ID
     * @param password new password
     * @return affected rows
     */
    int resetPassword(@Param("userId") Long userId, @Param("password") String password);
}
