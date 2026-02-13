package com.teams.usermanagement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Permission View Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class PermissionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    private String permissionName;

    private String permissionCode;

    private String permissionType;

    private String permissionTypeName;

    private String menuPath;

    private String componentPath;

    private String apiPath;

    private String apiMethod;

    private String icon;

    private Integer sortOrder;

    private Integer visible;

    private String visibleName;

    private Integer status;

    private String statusName;

    private Integer isSystem;

    private String description;

    private List<PermissionVO> children;

    private Integer hasChildren;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private String createdByName;

    private String updatedByName;
}
