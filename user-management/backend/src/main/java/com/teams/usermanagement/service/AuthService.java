package com.teams.usermanagement.service;

import com.teams.usermanagement.dto.LoginDTO;
import com.teams.usermanagement.vo.LoginVO;

/**
 * Authentication Service Interface
 *
 * @author Teams
 * @since 1.0.0
 */
public interface AuthService {

    /**
     * User login
     *
     * @param loginDTO login data
     * @return login result with token
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * User logout
     */
    void logout();

    /**
     * Refresh token
     *
     * @param refreshToken refresh token
     * @return new access token
     */
    String refreshToken(String refreshToken);

    /**
     * Get current user info
     *
     * @return user info
     */
    LoginVO.UserInfo getCurrentUserInfo();
}
