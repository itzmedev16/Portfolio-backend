package com.portfolio.controller;

import com.portfolio.dto.TechnologyRequest;
import com.portfolio.dto.TechnologyResponse;
import com.portfolio.service.FileUploadService;
import com.portfolio.service.TechnologyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TechnologyController {

    private final TechnologyService technologyService;
    private final FileUploadService fileUploadService;

    public TechnologyController(TechnologyService technologyService, FileUploadService fileUploadService) {
        this.technologyService = technologyService;
        this.fileUploadService = fileUploadService;
    }

    // ==========================================
    // Public Endpoints
    // ==========================================

    @GetMapping("/technologies")
    public ResponseEntity<List<TechnologyResponse>> getPublicTechnologies() {
        return ResponseEntity.ok(technologyService.getPublicTechnologies());
    }

    // ==========================================
    // Admin Endpoints
    // ==========================================

    @GetMapping("/admin/technologies")
    public ResponseEntity<List<TechnologyResponse>> getAllTechnologies() {
        return ResponseEntity.ok(technologyService.getAllTechnologies());
    }

    @PostMapping("/admin/technologies")
    public ResponseEntity<TechnologyResponse> createTechnology(@Valid @RequestBody TechnologyRequest request) {
        TechnologyResponse response = technologyService.createTechnology(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/admin/technologies/{id}")
    public ResponseEntity<TechnologyResponse> updateTechnology(@PathVariable Long id, @Valid @RequestBody TechnologyRequest request) {
        return ResponseEntity.ok(technologyService.updateTechnology(id, request));
    }

    @DeleteMapping("/admin/technologies/{id}")
    public ResponseEntity<Void> deleteTechnology(@PathVariable Long id) {
        technologyService.deleteTechnology(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/technologies/{id}/status")
    public ResponseEntity<TechnologyResponse> toggleStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        return ResponseEntity.ok(technologyService.toggleStatus(id, isActive));
    }

    @PostMapping("/admin/technologies/upload")
    public ResponseEntity<Map<String, String>> uploadTechnologyLogo(@RequestParam("file") MultipartFile file) {
        String fileUrl = fileUploadService.uploadTechnologyLogo(file);
        Map<String, String> response = new HashMap<>();
        response.put("fileUrl", fileUrl);
        return ResponseEntity.ok(response);
    }
}
