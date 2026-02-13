package com.teams.usermanagement.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Audit Log Entity
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@TableName("sys_audit_log")
public class AuditLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Module name
     */
    private String module;

    /**
     * Operation type
     */
    private String operation;

    /**
     * Business type
     */
    private String businessType;

    /**
     * Java method name
     */
    private String method;

    /**
     * Request URL
     */
    private String requestUrl;

    /**
     * HTTP method
     */
    private String requestMethod;

    /**
     * Request parameters
     */
    private String requestParams;

    /**
     * Response data
     */
    private String responseData;

    /**
     * Operator ID
     */
    private Long operatorId;

    /**
     * Operator name
     */
    private String operatorName;

    /**
     * Operator department ID
     */
    private Long deptId;

    /**
     * Operator department name
     */
    private String deptName;

    /**
     * Operator IP address
     */
    private String operatorIp;

    /**
     * Operation status (0: failed, 1: success)
     */
    private Integer status;

    /**
     * Error message
     */
    private String errorMsg;

    /**
     * Execution time (milliseconds)
     */
    private Long executeTime;

    /**
     * Operation time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
