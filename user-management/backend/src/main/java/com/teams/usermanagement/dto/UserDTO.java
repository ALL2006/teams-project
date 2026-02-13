package com.teams.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * User Data Transfer Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class UserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "Username cannot be empty")
    @Size(min = 3, max = 50, message = "Username length must be between 3-50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    private String password;

    @NotBlank(message = "Real name cannot be empty")
    @Size(max = 100, message = "Real name cannot exceed 100 characters")
    private String realName;

    private String nickname;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "Invalid phone number format")
    private String phone;

    @Pattern(regexp = "^[MFO]$", message = "Gender must be M, F, or O")
    private String gender;

    private String avatar;

    private Long departmentId;

    private String position;

    private String employeeNo;

    private Integer status;

    private Integer type;

    private Integer isAdmin;

    private String remark;

    private Long createdBy;

    private Long updatedBy;
}
