package com.teams.usermanagement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Department View Object
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class DepartmentVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    private String departmentName;

    private String departmentCode;

    private String departmentPath;

    private Integer level;

    private Integer sortOrder;

    private Long leaderId;

    private String leaderName;

    private String phone;

    private String email;

    private Integer status;

    private String statusName;

    private String description;

    private List<DepartmentVO> children;

    private Integer userCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private String createdByName;

    private String updatedByName;
}
