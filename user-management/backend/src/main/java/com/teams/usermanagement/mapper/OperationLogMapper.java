package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teams.usermanagement.entity.OperationLog;
import com.teams.usermanagement.query.LogQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Operation Log Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * Query operation log page
     *
     * @param page  pagination object
     * @param query query condition
     * @return operation log page
     */
    IPage<OperationLog> selectOperationLogPage(Page<OperationLog> page, @Param("query") LogQuery query);

    /**
     * Delete operation logs before date
     *
     * @param days retention days
     * @return affected rows
     */
    int deleteOldLogs(@Param("days") Integer days);
}
