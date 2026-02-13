package com.teams.usermanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teams.usermanagement.entity.LoginLog;
import com.teams.usermanagement.query.LogQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Login Log Mapper Interface
 *
 * @author Teams
 * @since 1.0.0
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {

    /**
     * Query login log page
     *
     * @param page  pagination object
     * @param query query condition
     * @return login log page
     */
    IPage<LoginLog> selectLoginLogPage(Page<LoginLog> page, @Param("query") LogQuery query);

    /**
     * Delete login logs before date
     *
     * @param days retention days
     * @return affected rows
     */
    int deleteOldLogs(@Param("days") Integer days);

    /**
     * Count recent failed login attempts
     *
     * @param username username
     * @param minutes  time range (minutes)
     * @return failed count
     */
    Long countRecentFailedLogins(@Param("username") String username, @Param("minutes") Integer minutes);
}
