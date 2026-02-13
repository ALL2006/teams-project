package com.teams.usermanagement.annotation;

import java.lang.annotation.*;

/**
 * Audit Log Annotation
 *
 * @author Teams
 * @since 1.0.0
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    /**
     * Module name
     */
    String module() default "";

    /**
     * Operation type
     */
    String operation() default "";

    /**
     * Business type
     */
    String businessType() default "";
}
