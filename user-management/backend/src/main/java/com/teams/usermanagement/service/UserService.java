package com.teams.usermanagement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.teams.usermanagement.dto.ChangePasswordDTO;
import com.teams.usermanagement.dto.UserDTO;
import com.teams.usermanagement.entity.User;
import com.teams.usermanagement.query.UserQuery;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.UserVO;

/**
 * User Service Interface
 *
 * @author Teams
 * @since 1.0.0
 */
public interface UserService extends IService<User> {

    /**
     * Query user page
     *
     * @param query query condition
     * @return page result
     */
    PageResult<UserVO> selectUserPage(UserQuery query);

    /**
     * Query user detail by ID
     *
     * @param userId user ID
     * @return user detail
     */
    UserVO selectUserDetailById(Long userId);

    /**
     * Create user
     *
     * @param userDTO user data
     * @return created user ID
     */
    Long createUser(UserDTO userDTO);

    /**
     * Update user
     *
     * @param userId  user ID
     * @param userDTO user data
     * @return affected rows
     */
    Integer updateUser(Long userId, UserDTO userDTO);

    /**
     * Delete user
     *
     * @param userId user ID
     * @return affected rows
     */
    Integer deleteUser(Long userId);

    /**
     * Batch delete users
     *
     * @param userIds user ID list
     * @return affected rows
     */
    Integer batchDeleteUsers(Long[] userIds);

    /**
     * Reset user password
     *
     * @param userId user ID
     * @return affected rows
     */
    Integer resetPassword(Long userId);

    /**
     * Change password
     *
     * @param dto change password DTO
     * @return affected rows
     */
    Integer changePassword(ChangePasswordDTO dto);

    /**
     * Enable/disable user
     *
     * @param userId user ID
     * @param status status (0: disabled, 1: enabled)
     * @return affected rows
     */
    Integer updateUserStatus(Long userId, Integer status);

    /**
     * Assign roles to user
     *
     * @param userId  user ID
     * @param roleIds role ID list
     * @return affected rows
     */
    Integer assignRoles(Long userId, Long[] roleIds);

    /**
     * Query user permissions
     *
     * @param userId user ID
     * @return permission code list
     */
    java.util.List<String> getUserPermissions(Long userId);

    /**
     * Query user roles
     *
     * @param userId user ID
     * @return role list
     */
    java.util.List<com.teams.usermanagement.vo.RoleVO> getUserRoles(Long userId);

    /**
     * Check if username exists
     *
     * @param username username
     * @param userId   user ID (for update)
     * @return true if exists
     */
    Boolean checkUsernameExists(String username, Long userId);

    /**
     * Check if email exists
     *
     * @param email email
     * @param userId user ID (for update)
     * @return true if exists
     */
    Boolean checkEmailExists(String email, Long userId);
}
