package com.userman.controller;

import com.userman.dto.LoginRequest;
import com.userman.dto.UserCreateRequest;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("AuthController Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerIT {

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
                .username("authuser")
                .email("auth@example.com")
                .password(passwordEncoder.encode("password123"))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(testRole))
                .enabled(true)
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    @Order(1)
    @DisplayName("Should login successfully with valid credentials")
    void shouldLoginSuccessfullyWithValidCredentials() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("authuser")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.token").isString())
                .andExpect(jsonPath("$.data.refreshToken").isString())
                .andExpect(jsonPath("$.data.user").isNotEmpty())
                .andExpect(jsonPath("$.data.expiresIn").value(3600L));
    }

    @Test
    @Order(2)
    @DisplayName("Should fail login with invalid username")
    void shouldFailLoginWithInvalidUsername() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("nonexistent")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("BAD_CREDENTIALS"));
    }

    @Test
    @Order(3)
    @DisplayName("Should fail login with invalid password")
    void shouldFailLoginWithInvalidPassword() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("authuser")
                .password("wrongpassword")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("BAD_CREDENTIALS"));
    }

    @Test
    @Order(4)
    @DisplayName("Should fail login with disabled account")
    void shouldFailLoginWithDisabledAccount() throws Exception {
        // Disable the test user
        testUser.setEnabled(false);
        userRepository.save(testUser);

        LoginRequest request = LoginRequest.builder()
                .username("authuser")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));

        // Re-enable for other tests
        testUser.setEnabled(true);
        userRepository.save(testUser);
    }

    @Test
    @Order(5)
    @DisplayName("Should fail login with locked account")
    void shouldFailLoginWithLockedAccount() throws Exception {
        // Lock the test user
        testUser.setStatus(UserStatus.LOCKED);
        userRepository.save(testUser);

        LoginRequest request = LoginRequest.builder()
                .username("authuser")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));

        // Reset status for other tests
        testUser.setStatus(UserStatus.ACTIVE);
        userRepository.save(testUser);
    }

    @Test
    @Order(6)
    @DisplayName("Should register new user successfully")
    void shouldRegisterNewUserSuccessfully() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("registeruser")
                .email("register@example.com")
                .password("password123")
                .firstName("Register")
                .lastName("User")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Registration successful"));

        // Verify user was created
        assertTrue(userRepository.existsByUsername("registeruser"));
    }

    @Test
    @Order(7)
    @DisplayName("Should fail registration with duplicate username")
    void shouldFailRegistrationWithDuplicateUsername() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("authuser")
                .email("different@example.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(8)
    @DisplayName("Should fail registration with duplicate email")
    void shouldFailRegistrationWithDuplicateEmail() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("differentuser")
                .email("auth@example.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(9)
    @DisplayName("Should validate required fields on login")
    void shouldValidateRequiredFieldsOnLogin() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("")
                .password("")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(10)
    @DisplayName("Should validate required fields on registration")
    void shouldValidateRequiredFieldsOnRegistration() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("")
                .email("")
                .password("")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(11)
    @DisplayName("Should validate email format on registration")
    void shouldValidateEmailFormatOnRegistration() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("testuser")
                .email("invalid-email")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(12)
    @DisplayName("Should validate password length on registration")
    void shouldValidatePasswordLengthOnRegistration() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("1234567") // Too short
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(13)
    @DisplayName("Should validate username format on registration")
    void shouldValidateUsernameFormatOnRegistration() throws Exception {
        UserCreateRequest request = UserCreateRequest.builder()
                .username("user@name") // Invalid characters
                .email("test@example.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
