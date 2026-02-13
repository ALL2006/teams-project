package com.teams.usermanagement.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Log Query Condition
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LogQuery extends PageQuery {

    /**
     * Module name
     */
    private String module;

    /**
     * Operation type
     */
    private String operation;

    /**
     * Log type (login, operation, exception)
     */
    private String logType;

    /**
     * Operator ID
     */
    private Long operatorId;

    /**
     * Operator name (fuzzy query)
     */
    private String operatorName;

    /**
     * Status (0: failed, 1: success)
     */
    private Integer status;

    /**
     * Date range start (YYYY-MM-DD)
     */
    private String startDate;

    /**
     * Date range end (YYYY-MM-DD)
     */
    private String endDate;

    /**
     * Keyword
     */
    private String keyword;
}
