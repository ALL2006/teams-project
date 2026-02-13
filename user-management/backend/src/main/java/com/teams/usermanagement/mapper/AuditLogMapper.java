package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teams.usermanagement.entity.AuditLog;
import com.teams.usermanagement.query.LogQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Audit Log Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {

    /**
     * Query audit log page
     *
     * @param page  pagination object
     * @param query query condition
     * @return audit log page
     */
    IPage<AuditLog> selectAuditLogPage(Page<AuditLog> page, @Param("query") LogQuery query);

    /**
     * Delete audit logs before date
     *
     * @param days retention days
     * @return affected rows
     */
    int deleteOldLogs(@Param("days") Integer days);
}
