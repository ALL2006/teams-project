package com.teams.usermanagement.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * User Entity
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Username
     */
    private String username;

    /**
     * Password (BCrypt encrypted)
     */
    @JsonIgnore
    private String password;

    /**
     * Real name
     */
    private String realName;

    /**
     * Nickname
     */
    private String nickname;

    /**
     * Email
     */
    private String email;

    /**
     * Phone number
     */
    private String phone;

    /**
     * Gender (M: male, F: female, O: other)
     */
    private String gender;

    /**
     * Avatar URL
     */
    private String avatar;

    /**
     * Department ID
     */
    private Long departmentId;

    /**
     * Position/Job title
     */
    private String position;

    /**
     * Employee number
     */
    private String employeeNo;

    /**
     * Status (0: disabled, 1: enabled, 2: locked)
     */
    private Integer status;

    /**
     * User type (1: system user, 2: external user)
     */
    private Integer type;

    /**
     * Is administrator (0: no, 1: yes)
     */
    private Integer isAdmin;

    /**
     * Last login time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginAt;

    /**
     * Last login IP
     */
    private String lastLoginIp;

    /**
     * Last password update time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime passwordUpdatedAt;

    /**
     * Account expiration time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireAt;

    /**
     * Remark
     */
    private String remark;

    /**
     * Creator ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * Updater ID
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    /**
     * Creation time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * Logical delete flag (0: not deleted, 1: deleted)
     */
    @TableLogic
    private Integer deleted;
}
