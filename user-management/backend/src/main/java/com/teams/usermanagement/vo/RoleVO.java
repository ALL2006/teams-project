package com.teams.usermanagement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Role View Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class RoleVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String roleName;

    private String roleCode;

    private Integer dataScope;

    private String dataScopeName;

    private Integer status;

    private String statusName;

    private Integer sortOrder;

    private Integer isSystem;

    private String description;

    private List<Long> permissionIds;

    private List<Long> dataScopeDeptIds;

    private List<PermissionVO> permissions;

    private Integer userCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private String createdByName;

    private String updatedByName;
}
