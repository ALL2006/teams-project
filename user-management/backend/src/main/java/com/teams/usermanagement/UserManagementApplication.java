package com.teams.usermanagement;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * User Management System Application
 *
 * @author Teams
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.teams.usermanagement")
@EnableTransactionManagement
@EnableCaching
@EnableAsync
@MapperScan("com.teams.usermanagement.mapper")
public class UserManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserManagementApplication.class, args);
    }
}
