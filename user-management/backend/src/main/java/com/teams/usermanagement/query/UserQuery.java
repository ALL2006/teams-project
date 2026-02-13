package com.teams.usermanagement.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * User Query Condition
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserQuery extends PageQuery {

    /**
     * Username (fuzzy query)
     */
    private String username;

    /**
     * Real name (fuzzy query)
     */
    private String realName;

    /**
     * Phone number (fuzzy query)
     */
    private String phone;

    /**
     * Email (fuzzy query)
     */
    private String email;

    /**
     * Department ID
     */
    private Long departmentId;

    /**
     * Status (exact match)
     */
    private Integer status;

    /**
     * User type (exact match)
     */
    private Integer type;

    /**
     * Employee number (fuzzy query)
     */
    private String employeeNo;

    /**
     * Keyword (search in username, real name, phone, email)
     */
    private String keyword;

    /**
     * Date range start (YYYY-MM-DD)
     */
    private String startDate;

    /**
     * Date range end (YYYY-MM-DD)
     */
    private String endDate;
}
