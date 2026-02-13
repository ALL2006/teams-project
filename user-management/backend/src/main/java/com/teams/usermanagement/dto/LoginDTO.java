package com.teams.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Login Data Transfer Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class LoginDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Username cannot be empty")
    private String username;

    @NotBlank(message = "Password cannot be empty")
    private String password;

    private String captchaId;

    private String captchaCode;

    private String loginType = "web";
}
