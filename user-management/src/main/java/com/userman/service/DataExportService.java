package com.userman.service;

import com.userman.dto.UserDTO;
import com.userman.entity.User;
import com.userman.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataExportService {

    private final UserRepository userRepository;
    private final UserService userService;

    public byte[] exportUsersToExcel() throws IOException {
        List<User> users = userRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Users");

            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Username", "Email", "First Name", "Last Name",
                               "Status", "Phone", "Department", "Position", "Created At"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create data rows
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int rowNum = 1;

            for (User user : users) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(user.getId());
                row.createCell(1).setCellValue(user.getUsername());
                row.createCell(2).setCellValue(user.getEmail());
                row.createCell(3).setCellValue(user.getFirstName() != null ? user.getFirstName() : "");
                row.createCell(4).setCellValue(user.getLastName() != null ? user.getLastName() : "");
                row.createCell(5).setCellValue(user.getStatus().toString());
                row.createCell(6).setCellValue(user.getPhone() != null ? user.getPhone() : "");
                row.createCell(7).setCellValue(user.getDepartment() != null ? user.getDepartment() : "");
                row.createCell(8).setCellValue(user.getPosition() != null ? user.getPosition() : "");
                row.createCell(9).setCellValue(user.getCreatedAt() != null ?
                        user.getCreatedAt().format(formatter) : "");
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to output stream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);

            log.info("Exported {} users to Excel", users.size());
            return outputStream.toByteArray();
        }
    }
}
