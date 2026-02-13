package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teams.usermanagement.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Department Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

    /**
     * Query department tree
     *
     * @param status status filter (null for all)
     * @return department list
     */
    List<Department> selectDepartmentTree(@Param("status") Integer status);

    /**
     * Query children departments by parent ID
     *
     * @param parentId parent department ID
     * @param status   status filter
     * @return department list
     */
    List<Department> selectChildrenByParentId(@Param("parentId") Long parentId, @Param("status") Integer status);

    /**
     * Query department path
     *
     * @param departmentId department ID
     * @return department path
     */
    String selectDepartmentPath(@Param("departmentId") Long departmentId);

    /**
     * Count departments by parent ID
     *
     * @param parentId parent department ID
     * @return department count
     */
    Long countByParentId(@Param("parentId") Long parentId);

    /**
     * Check if department has users
     *
     * @param departmentId department ID
     * @return user count
     */
    Long countUsersByDepartmentId(@Param("departmentId") Long departmentId);
}
