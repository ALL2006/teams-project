package com.userman.service;

import com.userman.dto.UserCreateRequest;
import com.userman.dto.UserDTO;
import com.userman.entity.User;
import com.userman.exception.DuplicateResourceException;
import com.userman.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataImportService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;

    @Transactional
    public List<UserDTO> importUsersFromExcel(MultipartFile file) throws IOException {
        List<UserDTO> importedUsers = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    String username = getCellValueAsString(row.getCell(0));
                    String email = getCellValueAsString(row.getCell(1));
                    String password = getCellValueAsString(row.getCell(2));
                    String firstName = getCellValueAsString(row.getCell(3));
                    String lastName = getCellValueAsString(row.getCell(4));
                    String phone = getCellValueAsString(row.getCell(5));
                    String department = getCellValueAsString(row.getCell(6));
                    String position = getCellValueAsString(row.getCell(7));

                    // Validate required fields
                    if (username == null || username.isEmpty() || email == null || email.isEmpty()) {
                        errors.add("Row " + (i + 1) + ": Missing required fields");
                        continue;
                    }

                    // Check if user already exists
                    if (userRepository.existsByUsername(username)) {
                        errors.add("Row " + (i + 1) + ": User already exists");
                        continue;
                    }

                    if (userRepository.existsByEmail(email)) {
                        errors.add("Row " + (i + 1) + ": Email already exists");
                        continue;
                    }

                    // Create user
                    UserCreateRequest request = UserCreateRequest.builder()
                            .username(username)
                            .email(email)
                            .password(password != null && !password.isEmpty() ?
                                    password : "DefaultPassword123")
                            .firstName(firstName)
                            .lastName(lastName)
                            .phone(phone)
                            .department(department)
                            .position(position)
                            .build();

                    // Create user directly to bypass duplicate check (already checked above)
                    User user = User.builder()
                            .username(request.getUsername())
                            .email(request.getEmail())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .firstName(request.getFirstName())
                            .lastName(request.getLastName())
                            .phone(request.getPhone())
                            .department(request.getDepartment())
                            .position(request.getPosition())
                            .enabled(true)
                            .build();

                    User savedUser = userRepository.save(user);
                    importedUsers.add(mapToDTO(savedUser));

                    log.info("Imported user: {}", username);

                } catch (Exception e) {
                    errors.add("Row " + (i + 1) + ": " + e.getMessage());
                    log.error("Error importing row {}", i, e);
                }
            }
        }

        log.info("Imported {} users, {} errors", importedUsers.size(), errors.size());
        return importedUsers;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .status(user.getStatus())
                .phone(user.getPhone())
                .department(user.getDepartment())
                .position(user.getPosition())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .enabled(user.getEnabled())
                .build();
    }
}
