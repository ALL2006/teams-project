package com.userman.controller;

import com.userman.dto.*;
import com.userman.entity.Role;
import com.userman.entity.User;
import com.userman.entity.UserStatus;
import com.userman.repository.RoleRepository;
import com.userman.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("UserController Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private Role testRole;

    @BeforeEach
    void setUp() {
        // Create test role
        testRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name("USER")
                        .description("Standard user role")
                        .permissions(new HashSet<>())
                        .enabled(true)
                        .build()));

        // Create test user
        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password(passwordEncoder.encode("password123"))
                .firstName("Test")
                .lastName("User")
                .status(UserStatus.ACTIVE)
                .roles(Set.of(testRole))
                .enabled(true)
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    @Order(1)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should get all users with pagination")
    void shouldGetAllUsersWithPagination() throws Exception {
        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
                        .param("sortDirection", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    @Order(2)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should search users by keyword")
    void shouldSearchUsersByKeyword() throws Exception {
        mockMvc.perform(get("/api/users/search")
                        .param("keyword", "test")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].username").value("testuser"));
    }

    @Test
    @Order(3)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should get user by ID")
    void shouldGetUserById() throws Exception {
        mockMvc.perform(get("/api/users/{id}", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(testUser.getId()))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));
    }

    @Test
    @Order(4)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should get user by username")
    void shouldGetUserByUsername() throws Exception {
        mockMvc.perform(get("/api/users/username/{username}", "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @Order(5)
    @WithMockUser(authorities = "user:create")
    @DisplayName("Should create new user")
    void shouldCreateNewUser() throws Exception {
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

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User created successfully"))
                .andExpect(jsonPath("$.data.username").value("newuser"))
                .andExpect(jsonPath("$.data.email").value("newuser@example.com"));
    }

    @Test
    @Order(6)
    @WithMockUser(authorities = "user:create")
    @DisplayName("Should reject duplicate username")
    void shouldRejectDuplicateUsername() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("testuser")
                .email("another@example.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_RESOURCE"));
    }

    @Test
    @Order(7)
    @WithMockUser(authorities = "user:create")
    @DisplayName("Should validate required fields")
    void shouldValidateRequiredFields() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("") // Invalid
                .email("invalid-email") // Invalid
                .password("123") // Too short
                .build();

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(8)
    @WithMockUser(authorities = "user:update")
    @DisplayName("Should update user")
    void shouldUpdateUser() throws Exception {
        UserUpdateRequest request = UserUpdateRequest.builder()
                .email("updated@example.com")
                .firstName("Updated")
                .lastName("Name")
                .department("HR")
                .build();

        mockMvc.perform(put("/api/users/{id}", testUser.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User updated successfully"));
    }

    @Test
    @Order(9)
    @WithMockUser(authorities = "user:delete")
    @DisplayName("Should delete user")
    void shouldDeleteUser() throws Exception {
        // Create a user to delete
        User userToDelete = User.builder()
                .username("deleteuser")
                .email("delete@example.com")
                .password(passwordEncoder.encode("password123"))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(testRole))
                .enabled(true)
                .build();
        userToDelete = userRepository.save(userToDelete);

        mockMvc.perform(delete("/api/users/{id}", userToDelete.getId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User deleted successfully"));

        // Verify user is deleted
        assertFalse(userRepository.existsById(userToDelete.getId()));
    }

    @Test
    @Order(10)
    @WithMockUser(authorities = "user:update")
    @DisplayName("Should update user status")
    void shouldUpdateUserStatus() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/status", testUser.getId())
                        .with(csrf())
                        .param("status", "INACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User status updated successfully"));

        // Verify status is updated
        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals(UserStatus.INACTIVE, updatedUser.getStatus());
    }

    @Test
    @Order(11)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should get users by status")
    void shouldGetUsersByStatus() throws Exception {
        mockMvc.perform(get("/api/users/status/{status}", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(12)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should get users by department")
    void shouldGetUsersByDepartment() throws Exception {
        mockMvc.perform(get("/api/users/department/{department}", "IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(13)
    @WithMockUser(authorities = "user:read")
    @DisplayName("Should get user count")
    void shouldGetUserCount() throws Exception {
        mockMvc.perform(get("/api/users/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(greaterThanOrEqualTo(1)));
    }

    @Test
    @Order(14)
    @DisplayName("Should deny access without authentication")
    void shouldDenyAccessWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(15)
    @WithMockUser(authorities = "invalid:permission")
    @DisplayName("Should deny access without proper permission")
    void shouldDenyAccessWithoutProperPermission() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }

    @AfterEach
    void cleanUp() {
        // Clean up test data
        //userRepository.deleteAll();
        //roleRepository.deleteAll();
    }
}
