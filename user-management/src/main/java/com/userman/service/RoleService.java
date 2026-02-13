package com.userman.service;

import com.userman.dto.UserDTO;
import com.userman.entity.Permission;
import com.userman.entity.Role;
import com.userman.entity.User;
import com.userman.exception.DuplicateResourceException;
import com.userman.exception.ResourceNotFoundException;
import com.userman.repository.PermissionRepository;
import com.userman.repository.RoleRepository;
import com.userman.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
    }

    @Transactional
    public Role createRole(String name, String description, Set<String> permissionNames) {
        if (roleRepository.existsByName(name)) {
            throw new DuplicateResourceException("Role", "name", name);
        }

        Set<Permission> permissions = new HashSet<>();
        if (permissionNames != null && !permissionNames.isEmpty()) {
            permissions = permissionNames.stream()
                    .map(this::parsePermission)
                    .filter(permissionRepository::existsByResourceAndAction)
                    .collect(Collectors.toSet());
        }

        Role role = Role.builder()
                .name(name)
                .description(description)
                .permissions(permissions)
                .enabled(true)
                .build();

        Role savedRole = roleRepository.save(role);
        log.info("Created new role: {}", name);
        return savedRole;
    }

    @Transactional
    public Role updateRole(Long id, String description, Set<String> permissionNames) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        if (description != null) {
            role.setDescription(description);
        }

        if (permissionNames != null) {
            Set<Permission> permissions = permissionNames.stream()
                    .map(this::parsePermission)
                    .filter(permissionRepository::existsByResourceAndAction)
                    .collect(Collectors.toSet());
            role.setPermissions(permissions);
        }

        Role updatedRole = roleRepository.save(role);
        log.info("Updated role with id: {}", id);
        return updatedRole;
    }

    @Transactional
    public void deleteRole(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Role", "id", id);
        }
        roleRepository.deleteById(id);
        log.info("Deleted role with id: {}", id);
    }

    @Transactional
    public void assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", roleId));

        user.getRoles().add(role);
        userRepository.save(user);
        log.info("Assigned role {} to user {}", roleId, userId);
    }

    @Transactional
    public void removeRoleFromUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", roleId));

        user.getRoles().remove(role);
        userRepository.save(user);
        log.info("Removed role {} from user {}", roleId, userId);
    }

    public Set<String> getUserPermissions(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getFullName)
                .collect(Collectors.toSet());
    }

    private Permission parsePermission(String permissionString) {
        String[] parts = permissionString.split(":");
        return Permission.builder()
                .resource(parts[0])
                .action(parts[1])
                .build();
    }
}
