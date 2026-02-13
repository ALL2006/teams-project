package com.userman.service;

import com.userman.entity.User;
import com.userman.entity.UserStatus;
import com.userman.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DataExportService Unit Tests")
class DataExportServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private DataExportService dataExportService;

    private User testUser1;
    private User testUser2;

    @BeforeEach
    void setUp() {
        testUser1 = User.builder()
                .id(1L)
                .username("user1")
                .email("user1@example.com")
                .firstName("John")
                .lastName("Doe")
                .status(UserStatus.ACTIVE)
                .phone("+1234567890")
                .department("IT")
                .position("Developer")
                .createdAt(LocalDateTime.now())
                .build();

        testUser2 = User.builder()
                .id(2L)
                .username("user2")
                .email("user2@example.com")
                .firstName("Jane")
                .lastName("Smith")
                .status(UserStatus.INACTIVE)
                .phone("+0987654321")
                .department("HR")
                .position("Manager")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should export users to Excel successfully")
    void shouldExportUsersToExcelSuccessfully() throws Exception {
        // Given
        List<User> users = Arrays.asList(testUser1, testUser2);
        when(userRepository.findAll()).thenReturn(users);

        // When
        byte[] result = dataExportService.exportUsersToExcel();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);

        // Verify Excel structure
        // The file should contain header row and data rows
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should export empty list to Excel")
    void shouldExportEmptyListToExcel() throws Exception {
        // Given
        when(userRepository.findAll()).thenReturn(Arrays.asList());

        // When
        byte[] result = dataExportService.exportUsersToExcel();

        // Then
        assertThat(result).isNotNull();
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should handle users with null fields")
    void shouldHandleUsersWithNullFields() throws Exception {
        // Given
        User userWithNulls = User.builder()
                .id(3L)
                .username("user3")
                .email("user3@example.com")
                .firstName(null)
                .lastName(null)
                .status(UserStatus.ACTIVE)
                .phone(null)
                .department(null)
                .position(null)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(userWithNulls));

        // When
        byte[] result = dataExportService.exportUsersToExcel();

        // Then
        assertThat(result).isNotNull();
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should export all user fields correctly")
    void shouldExportAllUserFieldsCorrectly() throws Exception {
        // Given
        List<User> users = Arrays.asList(testUser1);
        when(userRepository.findAll()).thenReturn(users);

        // When
        byte[] result = dataExportService.exportUsersToExcel();

        // Then
        assertThat(result).isNotNull();

        // Verify the result contains expected data
        String resultString = new String(result);
        assertThat(resultString).contains("user1");
        assertThat(resultString).contains("user1@example.com");
        assertThat(resultString).contains("John");
        assertThat(resultString).contains("Doe");

        verify(userRepository, times(1)).findAll();
    }
}
