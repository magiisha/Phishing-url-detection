package com.phishgaurd.phishgaurd_backend.controller;

import com.phishgaurd.phishgaurd_backend.service.ScanHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/history")
@CrossOrigin(origins = "*")
public class ScanHistoryController {

    private final ScanHistoryService scanHistoryService;

    public ScanHistoryController(
            ScanHistoryService scanHistoryService) {
        this.scanHistoryService = scanHistoryService;
    }

    @GetMapping
    public List<ScanHistoryService.ScanRecord> getScanHistory() {
        return scanHistoryService.getHistory();
    }
}