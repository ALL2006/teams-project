package com.teams.usermanagement.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel Import/Export Utility
 *
 * @author Teams
 * @since 1.0.0
 */
public class ExcelUtil {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * Import data from Excel file
     *
     * @param file          Excel file
     * @param clazz         target class
     * @param headerRow     header row number (0-based)
     * @param dataStartRow  data start row number (0-based)
     * @param <T>           entity type
     * @return entity list
     */
    public static <T> List<T> importExcel(MultipartFile file, Class<T> clazz, int headerRow, int dataStartRow) throws IOException {
        List<T> list = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Get field names from header row
            Row header = sheet.getRow(headerRow);
            List<String> fieldNames = new ArrayList<>();
            if (header != null) {
                for (Cell cell : header) {
                    fieldNames.add(cell.getStringCellValue().trim());
                }
            }

            // Read data rows
            for (int i = dataStartRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                try {
                    T instance = clazz.getDeclaredConstructor().newInstance();

                    for (int j = 0; j < fieldNames.size() && j < row.getLastCellNum(); j++) {
                        Cell cell = row.getCell(j);
                        if (cell == null) {
                            continue;
                        }

                        String fieldName = camelCase(fieldNames.get(j));
                        Object value = getCellValue(cell);

                        setFieldValue(instance, fieldName, value);
                    }

                    list.add(instance);
                } catch (Exception e) {
                    // Skip invalid rows
                    continue;
                }
            }
        }

        return list;
    }

    /**
     * Export data to Excel file
     *
     * @param data       data list
     * @param headers    column headers
     * @param fieldNames field names corresponding to headers
     * @param <T>        entity type
     * @return Excel file bytes
     */
    public static <T> byte[] exportExcel(List<T> data, String[] headers, String[] fieldNames) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Sheet1");

            // Create header row
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(workbook);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create data rows
            if (data != null && !data.isEmpty()) {
                for (int i = 0; i < data.size(); i++) {
                    Row row = sheet.createRow(i + 1);
                    T item = data.get(i);

                    for (int j = 0; j < fieldNames.length; j++) {
                        Object value = getFieldValue(item, fieldNames[j]);
                        Cell cell = row.createCell(j);
                        setCellValue(cell, value);
                    }
                }
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(bos);
            return bos.toByteArray();
        }
    }

    /**
     * Get cell value
     */
    private static Object getCellValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue();
                }
                yield cell.getNumericCellValue();
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }

    /**
     * Set cell value
     */
    private static void setCellValue(Cell cell, Object value) {
        if (value == null) {
            return;
        }

        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else if (value instanceof Date) {
            cell.setCellValue(DATE_FORMAT.format((Date) value));
        } else {
            cell.setCellValue(value.toString());
        }
    }

    /**
     * Set field value by reflection
     */
    private static void setFieldValue(Object obj, String fieldName, Object value) {
        try {
            Field field = findField(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);

                if (value == null) {
                    return;
                }

                Class<?> type = field.getType();

                if (type == String.class) {
                    field.set(obj, value.toString());
                } else if (type == Integer.class || type == int.class) {
                    if (value instanceof Number) {
                        field.set(obj, ((Number) value).intValue());
                    } else {
                        field.set(obj, Integer.parseInt(value.toString()));
                    }
                } else if (type == Long.class || type == long.class) {
                    if (value instanceof Number) {
                        field.set(obj, ((Number) value).longValue());
                    } else {
                        field.set(obj, Long.parseLong(value.toString()));
                    }
                } else if (type == Boolean.class || type == boolean.class) {
                    if (value instanceof Boolean) {
                        field.set(obj, value);
                    } else {
                        field.set(obj, Boolean.parseBoolean(value.toString()));
                    }
                }
            }
        } catch (Exception e) {
            // Ignore
        }
    }

    /**
     * Get field value by reflection
     */
    private static Object getFieldValue(Object obj, String fieldName) {
        try {
            Field field = findField(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                return field.get(obj);
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    /**
     * Find field in class hierarchy
     */
    private static Field findField(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Convert string to camelCase
     */
    private static String camelCase(String str) {
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = false;

        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '_' || c == ' ' || c == '-') {
                capitalizeNext = true;
            } else {
                if (capitalizeNext) {
                    result.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    result.append(Character.toLowerCase(c));
                }
            }
        }

        return result.toString();
    }

    /**
     * Create header cell style
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();

        // Font
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        // Alignment
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        // Border
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        // Background
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        return style;
    }
}
