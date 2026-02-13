package com.teams.usermanagement.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Login View Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class LoginVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Access token
     */
    private String accessToken;

    /**
     * Refresh token
     */
    private String refreshToken;

    /**
     * Token type (Bearer)
     */
    private String tokenType = "Bearer";

    /**
     * Expires in (seconds)
     */
    private Long expiresIn;

    /**
     * User information
     */
    private UserInfo userInfo;

    @Data
    public static class UserInfo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long id;
        private String username;
        private String realName;
        private String nickname;
        private String email;
        private String phone;
        private String avatar;
        private Long departmentId;
        private String departmentName;
        private Integer isAdmin;
        private Integer type;
    }
}
