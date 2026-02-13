package com.userman.service;

import com.userman.dto.*;
import com.userman.entity.Role;
import com.userman.entity.User;
import com.userman.entity.UserStatus;
import com.userman.exception.DuplicateResourceException;
import com.userman.exception.ResourceNotFoundException;
import com.userman.repository.RoleRepository;
import com.userman.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private Role testRole;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .id(1L)
                .name("USER")
                .description("Standard user role")
                .permissions(new HashSet<>())
                .enabled(true)
                .build();

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("Test")
                .lastName("User")
                .status(UserStatus.ACTIVE)
                .phone("+1234567890")
                .department("IT")
                .position("Developer")
                .roles(Set.of(testRole))
                .enabled(true)
                .build();

        pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
    }

    @Test
    @DisplayName("Should get all users with pagination")
    void shouldGetAllUsersWithPagination() {
        // Given
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageable, 1);
        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);

        // When
        PageResponse<UserDTO> response = userService.getAllUsers(0, 10, "id", "asc");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getUsername()).isEqualTo("testuser");
        assertThat(response.getTotalElements()).isEqualTo(1);

        verify(userRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should search users by keyword")
    void shouldSearchUsersByKeyword() {
        // Given
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageable, 1);
        when(userRepository.searchUsers(eq("test"), any(Pageable.class))).thenReturn(userPage);

        // When
        PageResponse<UserDTO> response = userService.searchUsers("test", 0, 10);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getUsername()).isEqualTo("testuser");

        verify(userRepository, times(1)).searchUsers(eq("test"), any(Pageable.class));
    }

    @Test
    @DisplayName("Should get user by ID")
    void shouldGetUserById() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        UserDTO userDTO = userService.getUserById(1L);

        // Then
        assertThat(userDTO).isNotNull();
        assertThat(userDTO.getId()).isEqualTo(1L);
        assertThat(userDTO.getUsername()).isEqualTo("testuser");
        assertThat(userDTO.getEmail()).isEqualTo("test@example.com");

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when user not found by ID")
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.getUserById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");

        verify(userRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get user by username")
    void shouldGetUserByUsername() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When
        UserDTO userDTO = userService.getUserByUsername("testuser");

        // Then
        assertThat(userDTO).isNotNull();
        assertThat(userDTO.getUsername()).isEqualTo("testuser");

        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("Should create new user successfully")
    void shouldCreateNewUserSuccessfully() {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("newuser")
                .email("newuser@example.com")
                .password("password123")
                .firstName("New")
                .lastName("User")
                .phone("+1234567890")
                .department("IT")
                .position("Developer")
                .roles(Set.of("USER"))
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(testRole));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        UserDTO userDTO = userService.createUser(request);

        // Then
        assertThat(userDTO).isNotNull();
        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordEncoder, times(1)).encode("password123");
    }

    @Test
    @DisplayName("Should throw exception when creating user with duplicate username")
    void shouldThrowExceptionWhenCreatingUserWithDuplicateUsername() {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("testuser")
                .email("newuser@example.com")
                .password("password123")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when creating user with duplicate email")
    void shouldThrowExceptionWhenCreatingUserWithDuplicateEmail() {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("newuser")
                .email("test@example.com")
                .password("password123")
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() {
        // Given
        UserUpdateRequest request = UserUpdateRequest.builder()
                .email("updated@example.com")
                .firstName("Updated")
                .lastName("Name")
                .department("HR")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("updated@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        UserDTO userDTO = userService.updateUser(1L, request);

        // Then
        assertThat(userDTO).isNotNull();
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent user")
    void shouldThrowExceptionWhenUpdatingNonExistentUser() {
        // Given
        UserUpdateRequest request = UserUpdateRequest.builder()
                .email("updated@example.com")
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.updateUser(999L, request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should delete user successfully")
    void shouldDeleteUserSuccessfully() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(1L);

        // When
        userService.deleteUser(1L);

        // Then
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent user")
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        // Given
        when(userRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> userService.deleteUser(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should update user status successfully")
    void shouldUpdateUserStatusSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        UserDTO userDTO = userService.updateUserStatus(1L, UserStatus.INACTIVE);

        // Then
        assertThat(userDTO).isNotNull();
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should get users by status")
    void shouldGetUsersByStatus() {
        // Given
        when(userRepository.findByStatus(UserStatus.ACTIVE))
                .thenReturn(Arrays.asList(testUser));

        // When
        List<UserDTO> users = userService.getUsersByStatus(UserStatus.ACTIVE);

        // Then
        assertThat(users).isNotNull();
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getStatus()).isEqualTo(UserStatus.ACTIVE);

        verify(userRepository, times(1)).findByStatus(UserStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should get users by department")
    void shouldGetUsersByDepartment() {
        // Given
        when(userRepository.findByDepartment("IT")).thenReturn(Arrays.asList(testUser));

        // When
        List<UserDTO> users = userService.getUsersByDepartment("IT");

        // Then
        assertThat(users).isNotNull();
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getDepartment()).isEqualTo("IT");

        verify(userRepository, times(1)).findByDepartment("IT");
    }

    @Test
    @DisplayName("Should get user count")
    void shouldGetUserCount() {
        // Given
        when(userRepository.count()).thenReturn(10L);

        // When
        long count = userService.getUserCount();

        // Then
        assertThat(count).isEqualTo(10L);
        verify(userRepository, times(1)).count();
    }

    @Test
    @DisplayName("Should update user last login time")
    void shouldUpdateUserLastLoginTime() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.updateUserLastLogin(1L);

        // Then
        verify(userRepository, times(1)).save(any(User.class));
    }
}
