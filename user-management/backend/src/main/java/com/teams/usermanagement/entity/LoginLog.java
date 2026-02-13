package com.teams.usermanagement.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Login Log Entity
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@TableName("sys_login_log")
public class LoginLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Username
     */
    private String username;

    /**
     * Login type (web, app, api)
     */
    private String loginType;

    /**
     * User ID
     */
    private Long operatorId;

    /**
     * User name
     */
    private String operatorName;

    /**
     * Department name
     */
    private String deptName;

    /**
     * Login IP
     */
    private String loginIp;

    /**
     * Login location
     */
    private String loginLocation;

    /**
     * Browser
     */
    private String browser;

    /**
     * Operating system
     */
    private String os;

    /**
     * Login status (0: failed, 1: success)
     */
    private Integer status;

    /**
     * Message
     */
    private String msg;

    /**
     * Login time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime loginTime;
}
