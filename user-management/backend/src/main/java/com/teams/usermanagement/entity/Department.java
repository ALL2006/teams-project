package com.teams.usermanagement.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Department Entity
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_department")
public class Department implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Parent department ID (0: root)
     */
    private Long parentId;

    /**
     * Department name
     */
    private String departmentName;

    /**
     * Department code (unique)
     */
    private String departmentCode;

    /**
     * Department hierarchy path
     */
    private String departmentPath;

    /**
     * Department level
     */
    private Integer level;

    /**
     * Sort order
     */
    private Integer sortOrder;

    /**
     * Department leader user ID
     */
    private Long leaderId;

    /**
     * Contact phone
     */
    private String phone;

    /**
     * Contact email
     */
    private String email;

    /**
     * Status (0: disabled, 1: enabled)
     */
    private Integer status;

    /**
     * Department description
     */
    private String description;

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
     * Logical delete flag
     */
    @TableLogic
    private Integer deleted;
}
