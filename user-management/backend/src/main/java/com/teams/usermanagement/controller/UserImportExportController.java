package com.teams.usermanagement.controller;

import com.teams.usermanagement.service.UserService;
import com.teams.usermanagement.util.ExcelUtil;
import com.teams.usermanagement.vo.Result;
import com.teams.usermanagement.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * User Import/Export Controller
 *
 * @author Teams
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "User Import/Export", description = "User Import/Export APIs")
public class UserImportExportController {

    private final UserService userService;

    @PostMapping("/import")
    @PreAuthorize("hasAuthority('user:import')")
    @Operation(summary = "Import users from Excel")
    public Result<Map<String, Object>> importUsers(@RequestParam("file") MultipartFile file) {
        try {
            // Parse Excel file
            List<Map<String, Object>> users = parseExcelFile(file);

            int successCount = 0;
            int failCount = 0;
            StringBuilder errorMsg = new StringBuilder();

            for (Map<String, Object> userMap : users) {
                try {
                    // Create user
                    Long userId = createUserFromMap(userMap);
                    if (userId != null) {
                        successCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                    errorMsg.append(e.getMessage()).append("; ");
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("total", users.size());
            result.put("success", successCount);
            result.put("fail", failCount);
            result.put("errorMsg", errorMsg.toString());

            return Result.success("Import completed", result);
        } catch (Exception e) {
            log.error("Import failed: {}", e.getMessage(), e);
            return Result.fail("Import failed: " + e.getMessage());
        }
    }

    @PostMapping("/export")
    @PreAuthorize("hasAuthority('user:export')")
    @Operation(summary = "Export users to Excel")
    public void exportUsers(@RequestBody(required = false) List<Long> userIds,
                            HttpServletResponse response) throws IOException {
        // Query users
        List<UserVO> users = getUsersToExport(userIds);

        // Generate Excel
        String[] headers = {"ID", "Username", "Real Name", "Email", "Phone", "Gender", "Department", "Position", "Status", "Created At"};
        String[] fieldNames = {"id", "username", "realName", "email", "phone", "gender", "departmentName", "position", "statusName", "createdAt"};

        byte[] excelBytes = ExcelUtil.exportExcel(users, headers, fieldNames);

        // Set response headers
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("users_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        try (OutputStream os = response.getOutputStream()) {
            os.write(excelBytes);
            os.flush();
        }
    }

    @GetMapping("/template")
    @Operation(summary = "Download user import template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        String[] headers = {"Username*", "Real Name*", "Password", "Email", "Phone", "Gender(M/F/O)", "Department", "Position"};

        byte[] excelBytes = ExcelUtil.exportExcel(Arrays.asList(), headers, headers);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("user_import_template.xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        try (OutputStream os = response.getOutputStream()) {
            os.write(excelBytes);
            os.flush();
        }
    }

    /**
     * Parse Excel file
     */
    private List<Map<String, Object>> parseExcelFile(MultipartFile file) throws Exception {
        // Implementation using ExcelUtil or custom parsing
        // This is a simplified version
        return List.of();
    }

    /**
     * Create user from map
     */
    private Long createUserFromMap(Map<String, Object> userMap) {
        // Implementation
        return null;
    }

    /**
     * Get users to export
     */
    private List<UserVO> getUsersToExport(List<Long> userIds) {
        // Implementation - query users by IDs or all users
        return List.of();
    }
}
