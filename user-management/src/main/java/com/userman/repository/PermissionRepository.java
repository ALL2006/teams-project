package com.userman.repository;

import com.userman.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    @Query("SELECT p FROM Permission p WHERE p.resource = :resource AND p.action = :action")
    Optional<Permission> findByResourceAndAction(
        @org.springframework.data.repository.query.Param("resource") String resource,
        @org.springframework.data.repository.query.Param("action") String action
    );

    List<Permission> findByResource(String resource);

    @Query("SELECT DISTINCT p.resource FROM Permission p")
    List<String> findAllResources();
}
