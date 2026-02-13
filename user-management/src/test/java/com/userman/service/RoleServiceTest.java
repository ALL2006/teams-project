package com.userman.service;

import com.userman.entity.Permission;
import com.userman.entity.Role;
import com.userman.entity.User;
import com.userman.exception.DuplicateResourceException;
import com.userman.exception.ResourceNotFoundException;
import com.userman.repository.PermissionRepository;
import com.userman.repository.RoleRepository;
import com.userman.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService Unit Tests")
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoleService roleService;

    private Role testRole;
    private User testUser;
    private Permission testPermission;

    @BeforeEach
    void setUp() {
        testPermission = Permission.builder()
                .id(1L)
                .resource("user")
                .action("read")
                .build();

        testRole = Role.builder()
                .id(1L)
                .name("ADMIN")
                .description("Administrator role")
                .permissions(Set.of(testPermission))
                .enabled(true)
                .build();

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .roles(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Should get all roles")
    void shouldGetAllRoles() {
        // Given
        when(roleRepository.findAll()).thenReturn(List.of(testRole));

        // When
        List<Role> roles = roleService.getAllRoles();

        // Then
        assertThat(roles).isNotNull();
        assertThat(roles).hasSize(1);
        assertThat(roles.get(0).getName()).isEqualTo("ADMIN");

        verify(roleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get role by ID")
    void shouldGetRoleById() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(testRole));

        // When
        Role role = roleService.getRoleById(1L);

        // Then
        assertThat(role).isNotNull();
        assertThat(role.getId()).isEqualTo(1L);
        assertThat(role.getName()).isEqualTo("ADMIN");

        verify(roleRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when role not found")
    void shouldThrowExceptionWhenRoleNotFound() {
        // Given
        when(roleRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.getRoleById(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(roleRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create role successfully")
    void shouldCreateRoleSuccessfully() {
        // Given
        when(roleRepository.existsByName("USER")).thenReturn(false);
        when(permissionRepository.existsByResourceAndAction("user", "read")).thenReturn(true);
        when(roleRepository.save(any(Role.class))).thenReturn(testRole);

        // When
        Role role = roleService.createRole("USER", "Standard user", Set.of("user:read"));

        // Then
        assertThat(role).isNotNull();
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate role")
    void shouldThrowExceptionWhenCreatingDuplicateRole() {
        // Given
        when(roleRepository.existsByName("ADMIN")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> roleService.createRole("ADMIN", "Admin role", new HashSet<>()))
                .isInstanceOf(DuplicateResourceException.class);

        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Should update role successfully")
    void shouldUpdateRoleSuccessfully() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(testRole));
        when(permissionRepository.existsByResourceAndAction("user", "write")).thenReturn(true);
        when(roleRepository.save(any(Role.class))).thenReturn(testRole);

        // When
        Role role = roleService.updateRole(1L, "Updated description", Set.of("user:write"));

        // Then
        assertThat(role).isNotNull();
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent role")
    void shouldThrowExceptionWhenUpdatingNonExistentRole() {
        // Given
        when(roleRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.updateRole(999L, "description", new HashSet<>()))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Should delete role successfully")
    void shouldDeleteRoleSuccessfully() {
        // Given
        when(roleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(roleRepository).deleteById(1L);

        // When
        roleService.deleteRole(1L);

        // Then
        verify(roleRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent role")
    void shouldThrowExceptionWhenDeletingNonExistentRole() {
        // Given
        when(roleRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> roleService.deleteRole(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(roleRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should assign role to user successfully")
    void shouldAssignRoleToUserSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(testRole));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        roleService.assignRoleToUser(1L, 1L);

        // Then
        assertThat(testUser.getRoles()).contains(testRole);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when assigning role to non-existent user")
    void shouldThrowExceptionWhenAssigningRoleToNonExistentUser() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.assignRoleToUser(999L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should remove role from user successfully")
    void shouldRemoveRoleFromUserSuccessfully() {
        // Given
        testUser.getRoles().add(testRole);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(testRole));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        roleService.removeRoleFromUser(1L, 1L);

        // Then
        assertThat(testUser.getRoles()).doesNotContain(testRole);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should get user permissions")
    void shouldGetUserPermissions() {
        // Given
        testUser.setRoles(Set.of(testRole));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        Set<String> permissions = roleService.getUserPermissions(1L);

        // Then
        assertThat(permissions).isNotNull();
        assertThat(permissions).contains("user:read");
    }

    @Test
    @DisplayName("Should throw exception when getting permissions for non-existent user")
    void shouldThrowExceptionWhenGettingPermissionsForNonExistentUser() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.getUserPermissions(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
