package com.teams.usermanagement.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Role Entity
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_role")
public class Role implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Role name
     */
    private String roleName;

    /**
     * Role code (unique)
     */
    private String roleCode;

    /**
     * Data permission scope
     * 1: all data
     * 2: custom data
     * 3: department data
     * 4: department and below data
     * 5: self only data
     */
    private Integer dataScope;

    /**
     * Status (0: disabled, 1: enabled)
     */
    private Integer status;

    /**
     * Sort order
     */
    private Integer sortOrder;

    /**
     * Is system role (0: no, 1: yes)
     */
    private Integer isSystem;

    /**
     * Role description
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
