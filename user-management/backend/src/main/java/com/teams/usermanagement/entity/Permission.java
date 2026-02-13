package com.teams.usermanagement.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Permission Entity
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_permission")
public class Permission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Parent permission ID (0: root)
     */
    private Long parentId;

    /**
     * Permission name
     */
    private String permissionName;

    /**
     * Permission code (unique)
     */
    private String permissionCode;

    /**
     * Permission type (menu, button, API)
     */
    private String permissionType;

    /**
     * Frontend routing path
     */
    private String menuPath;

    /**
     * Frontend component path
     */
    private String componentPath;

    /**
     * Backend API path
     */
    private String apiPath;

    /**
     * HTTP method (GET, POST, PUT, DELETE)
     */
    private String apiMethod;

    /**
     * Menu icon
     */
    private String icon;

    /**
     * Sort order
     */
    private Integer sortOrder;

    /**
     * Is visible (0: hidden, 1: visible)
     */
    private Integer visible;

    /**
     * Status (0: disabled, 1: enabled)
     */
    private Integer status;

    /**
     * Is system permission (0: no, 1: yes)
     */
    private Integer isSystem;

    /**
     * Permission description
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
