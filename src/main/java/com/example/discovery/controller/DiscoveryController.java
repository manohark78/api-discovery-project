package com.example.discovery.controller;

import com.example.discovery.dto.DiscoveryScanRequest;
import com.example.discovery.dto.DiscoveryScanResponse;
import com.example.discovery.service.DiscoveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/discovery")
@Validated
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    public DiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @PostMapping("/scan")
    public ResponseEntity<DiscoveryScanResponse> scan(@Valid @RequestBody DiscoveryScanRequest request) {
        return ResponseEntity.ok(discoveryService.scan(request));
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<DiscoveryScanResponse> report(@PathVariable String jobId) {
        return ResponseEntity.ok(discoveryService.getReport(jobId));
    }
}
