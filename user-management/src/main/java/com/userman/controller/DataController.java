package com.userman.controller;

import com.userman.dto.UserDTO;
import com.userman.service.DataExportService;
import com.userman.service.DataImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/data")
@RequiredArgsConstructor
public class DataController {

    private final DataExportService dataExportService;
    private final DataImportService dataImportService;

    @GetMapping("/export/users")
    @PreAuthorize("hasAuthority('data:export')")
    public ResponseEntity<byte[]> exportUsers() throws IOException {
        byte[] data = dataExportService.exportUsersToExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "users.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @PostMapping("/import/users")
    @PreAuthorize("hasAuthority('data:import')")
    public ResponseEntity<List<UserDTO>> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
        List<UserDTO> importedUsers = dataImportService.importUsersFromExcel(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(importedUsers);
    }
}
