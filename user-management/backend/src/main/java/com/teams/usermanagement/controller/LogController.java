package com.teams.usermanagement.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teams.usermanagement.entity.AuditLog;
import com.teams.usermanagement.entity.LoginLog;
import com.teams.usermanagement.entity.OperationLog;
import com.teams.usermanagement.mapper.AuditLogMapper;
import com.teams.usermanagement.mapper.LoginLogMapper;
import com.teams.usermanagement.mapper.OperationLogMapper;
import com.teams.usermanagement.query.LogQuery;
import com.teams.usermanagement.vo.PageResult;
import com.teams.usermanagement.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Log Controller
 *
 * @author Teams
 * @since 1.0.0
 */
@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
@Tag(name = "Log Management", description = "Log Management APIs")
public class LogController {

    private final AuditLogMapper auditLogMapper;
    private final LoginLogMapper loginLogMapper;
    private final OperationLogMapper operationLogMapper;

    @GetMapping("/audit")
    @PreAuthorize("hasAuthority('log:audit')")
    @Operation(summary = "Query audit log page")
    public Result<PageResult<AuditLog>> getAuditLogPage(LogQuery query) {
        Page<AuditLog> page = new Page<>(query.getCurrent(), query.getSize());
        IPage<AuditLog> result = auditLogMapper.selectAuditLogPage(page, query);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/operation")
    @PreAuthorize("hasAuthority('log:operation')")
    @Operation(summary = "Query operation log page")
    public Result<PageResult<OperationLog>> getOperationLogPage(LogQuery query) {
        Page<OperationLog> page = new Page<>(query.getCurrent(), query.getSize());
        IPage<OperationLog> result = operationLogMapper.selectOperationLogPage(page, query);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/login")
    @PreAuthorize("hasAuthority('log:login')")
    @Operation(summary = "Query login log page")
    public Result<PageResult<LoginLog>> getLoginLogPage(LogQuery query) {
        Page<LoginLog> page = new Page<>(query.getCurrent(), query.getSize());
        IPage<LoginLog> result = loginLogMapper.selectLoginLogPage(page, query);
        return Result.success(PageResult.of(result));
    }

    @DeleteMapping("/audit/clean")
    @PreAuthorize("hasAuthority('log:audit')")
    @Operation(summary = "Clean old audit logs")
    public Result<Void> cleanOldAuditLogs(@RequestParam Integer days) {
        auditLogMapper.deleteOldLogs(days);
        return Result.success("Audit logs cleaned successfully");
    }

    @DeleteMapping("/operation/clean")
    @PreAuthorize("hasAuthority('log:operation')")
    @Operation(summary = "Clean old operation logs")
    public Result<Void> cleanOldOperationLogs(@RequestParam Integer days) {
        operationLogMapper.deleteOldLogs(days);
        return Result.success("Operation logs cleaned successfully");
    }

    @DeleteMapping("/login/clean")
    @PreAuthorize("hasAuthority('log:login')")
    @Operation(summary = "Clean old login logs")
    public Result<Void> cleanOldLoginLogs(@RequestParam Integer days) {
        loginLogMapper.deleteOldLogs(days);
        return Result.success("Login logs cleaned successfully");
    }
}
