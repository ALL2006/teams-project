package com.teams.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Role Data Transfer Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class RoleDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "Role name cannot be empty")
    @Size(max = 100, message = "Role name cannot exceed 100 characters")
    private String roleName;

    @NotBlank(message = "Role code cannot be empty")
    @Size(max = 50, message = "Role code cannot exceed 50 characters")
    private String roleCode;

    @NotNull(message = "Data scope cannot be empty")
    private Integer dataScope;

    @NotNull(message = "Status cannot be empty")
    private Integer status;

    private Integer sortOrder;

    private Integer isSystem;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    private List<Long> permissionIds;

    private List<Long> dataScopeDeptIds;
}
