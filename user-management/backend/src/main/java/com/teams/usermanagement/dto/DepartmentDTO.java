package com.teams.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Department Data Transfer Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class DepartmentDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    @NotBlank(message = "Department name cannot be empty")
    @Size(max = 100, message = "Department name cannot exceed 100 characters")
    private String departmentName;

    @NotBlank(message = "Department code cannot be empty")
    @Size(max = 50, message = "Department code cannot exceed 50 characters")
    private String departmentCode;

    private Integer level;

    @NotNull(message = "Sort order cannot be empty")
    private Integer sortOrder;

    private Long leaderId;

    private String phone;

    private String email;

    @NotNull(message = "Status cannot be empty")
    private Integer status;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}
