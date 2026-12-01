package com.phishgaurd.phishgaurd_backend.controller;

import com.phishgaurd.phishgaurd_backend.dto.ScanRequest;
import com.phishgaurd.phishgaurd_backend.dto.ScanResponse;
import com.phishgaurd.phishgaurd_backend.service.ScanService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class ScanController {

    private final ScanService scanService;

    public ScanController(ScanService scanService) {
        this.scanService = scanService;
    }

    @PostMapping("/scan")
    public ResponseEntity<ScanResponse> scanUrl(
            @Valid @RequestBody ScanRequest request) {

        ScanResponse response = scanService.collectUrl(request);

        return ResponseEntity.ok(response);
    }
}
