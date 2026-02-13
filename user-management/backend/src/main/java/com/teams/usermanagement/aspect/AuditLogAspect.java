package com.teams.usermanagement.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teams.usermanagement.entity.AuditLog;
import com.teams.usermanagement.mapper.AuditLogMapper;
import com.teams.usermanagement.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Audit Log Aspect
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;
    private final ObjectMapper objectMapper;

    @Pointcut("@annotation(com.teams.usermanagement.annotation.AuditLog)")
    public void auditLogPointcut() {
    }

    @Around("auditLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        AuditLog auditLog = new AuditLog();
        Integer status = 1;
        String errorMsg = null;

        try {
            // Get request information
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                auditLog.setRequestUrl(request.getRequestURI());
                auditLog.setRequestMethod(request.getMethod());
                auditLog.setOperatorIp(getClientIp(request));
            }

            // Get method information
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            com.teams.usermanagement.annotation.AuditLog auditLogAnnotation =
                    method.getAnnotation(com.teams.usermanagement.annotation.AuditLog.class);

            if (auditLogAnnotation != null) {
                auditLog.setModule(auditLogAnnotation.module());
                auditLog.setOperation(auditLogAnnotation.operation());
                auditLog.setBusinessType(auditLogAnnotation.businessType());
            }

            auditLog.setMethod(signature.getDeclaringType().getName() + "." + signature.getName());

            // Get operator information
            setOperatorInfo(auditLog);

            // Record request parameters
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                try {
                    auditLog.setRequestParams(objectMapper.writeValueAsString(args));
                } catch (Exception e) {
                    auditLog.setRequestParams(Arrays.toString(args));
                }
            }

            // Execute method
            Object result = joinPoint.proceed();

            // Record response
            try {
                auditLog.setResponseData(objectMapper.writeValueAsString(result));
            } catch (Exception e) {
                auditLog.setResponseData(result != null ? result.toString() : null);
            }

            return result;

        } catch (Exception e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long executeTime = System.currentTimeMillis() - startTime;
            auditLog.setStatus(status);
            auditLog.setErrorMsg(errorMsg);
            auditLog.setExecuteTime(executeTime);
            auditLog.setCreatedAt(LocalDateTime.now());

            // Async save log
            try {
                auditLogMapper.insert(auditLog);
            } catch (Exception e) {
                log.error("Failed to save audit log: {}", e.getMessage());
            }
        }
    }

    /**
     * Set operator information
     */
    private void setOperatorInfo(AuditLog auditLog) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();

                if (principal instanceof com.teams.usermanagement.security.CustomUserPrincipal customUserPrincipal) {
                    auditLog.setOperatorId(customUserPrincipal.getUserId());
                    auditLog.setOperatorName(customUserPrincipal.getRealName());

                    // Department info can be added if needed
                } else if (principal instanceof String) {
                    auditLog.setOperatorName(principal.toString());
                }
            }
        } catch (Exception e) {
            log.error("Failed to set operator info: {}", e.getMessage());
        }
    }

    /**
     * Get client IP address
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
