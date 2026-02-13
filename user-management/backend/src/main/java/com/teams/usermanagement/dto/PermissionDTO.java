package com.teams.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Permission Data Transfer Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class PermissionDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    @NotBlank(message = "Permission name cannot be empty")
    @Size(max = 100, message = "Permission name cannot exceed 100 characters")
    private String permissionName;

    @NotBlank(message = "Permission code cannot be empty")
    @Size(max = 100, message = "Permission code cannot exceed 100 characters")
    private String permissionCode;

    @NotBlank(message = "Permission type cannot be empty")
    private String permissionType;

    private String menuPath;

    private String componentPath;

    private String apiPath;

    private String apiMethod;

    private String icon;

    @NotNull(message = "Sort order cannot be empty")
    private Integer sortOrder;

    private Integer visible;

    @NotNull(message = "Status cannot be empty")
    private Integer status;

    private Integer isSystem;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}
