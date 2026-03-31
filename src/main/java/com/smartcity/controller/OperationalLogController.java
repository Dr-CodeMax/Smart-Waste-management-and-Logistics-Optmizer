package com.smartcity.controller;

import com.smartcity.service.OperationalLogService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.File;
import java.io.FileInputStream;

@RestController
@RequestMapping("/api/logs")
public class OperationalLogController {

    private final OperationalLogService operationalLogService;

    public OperationalLogController(OperationalLogService operationalLogService) {
        this.operationalLogService = operationalLogService;
    }

    // ================= CSV DOWNLOAD =================
    @GetMapping("/today")
    public ResponseEntity<InputStreamResource> downloadTodayLog() throws Exception {

        String filePath = operationalLogService.getTodayLogFilePath();
        File file = new File(filePath);

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + file.getName())
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(file.length())
                .body(resource);
    }

    // ================= PDF DOWNLOAD =================
    @GetMapping("/today/pdf")
    public ResponseEntity<InputStreamResource> downloadTodayPDF() throws Exception {

        String csvPath = operationalLogService.getTodayLogFilePath();
        File csvFile = new File(csvPath);

        if (!csvFile.exists()) return ResponseEntity.notFound().build();

        // Convert CSV to PDF
        File pdfFile = operationalLogService.convertCsvToPdf(csvFile);

        InputStreamResource resource = new InputStreamResource(new FileInputStream(pdfFile));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + pdfFile.getName())
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfFile.length())
                .body(resource);
    }

    // ================= DEBUG ENDPOINT =================
    @GetMapping("/today/debug")
    public String debugFile() {
        String path = operationalLogService.getTodayLogFilePath();
        File f = new File(path);
        return f.exists() ? "File exists: " + f.getAbsolutePath()
                          : "File NOT found: " + f.getAbsolutePath();
    }
}