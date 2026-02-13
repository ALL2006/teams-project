package com.teams.usermanagement.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Role Query Condition
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleQuery extends PageQuery {

    /**
     * Role name (fuzzy query)
     */
    private String roleName;

    /**
     * Role code (fuzzy query)
     */
    private String roleCode;

    /**
     * Status (exact match)
     */
    private Integer status;

    /**
     * Is system role (exact match)
     */
    private Integer isSystem;

    /**
     * Keyword (search in role name and role code)
     */
    private String keyword;

    /**
     * Whether to include user count
     */
    private Boolean includeUserCount = false;
}
