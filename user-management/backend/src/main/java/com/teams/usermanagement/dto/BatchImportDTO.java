package com.teams.usermanagement.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Batch Import Data Transfer Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class BatchImportDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Update existing users (true) or skip them (false)
     */
    private Boolean updateExisting = false;

    /**
     * Default department ID for users without department
     */
    private Long defaultDepartmentId;

    /**
     * Default role IDs to assign to imported users
     */
    private String defaultRoleIds;
}
