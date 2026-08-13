package com.portfolio.service;

import com.portfolio.dto.TechnologyRequest;
import com.portfolio.dto.TechnologyResponse;
import com.portfolio.entity.Technology;
import com.portfolio.exception.BadRequestException;
import com.portfolio.exception.ResourceNotFoundException;
import com.portfolio.repository.TechnologyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TechnologyService {

    private final TechnologyRepository technologyRepository;
    private final FileUploadService fileUploadService;

    public TechnologyService(TechnologyRepository technologyRepository, FileUploadService fileUploadService) {
        this.technologyRepository = technologyRepository;
        this.fileUploadService = fileUploadService;
    }

    @Transactional(readOnly = true)
    public List<TechnologyResponse> getPublicTechnologies() {
        return technologyRepository.findAllByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TechnologyResponse> getAllTechnologies() {
        return technologyRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TechnologyResponse createTechnology(TechnologyRequest request) {
        if (technologyRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException("Technology with name '" + request.getName() + "' already exists");
        }

        Technology technology = Technology.builder()
                .name(request.getName().trim())
                .logoUrl(request.getLogoUrl().trim())
                .displayOrder(request.getDisplayOrder())
                .isActive(request.getIsActive())
                .build();

        Technology saved = technologyRepository.save(technology);
        return mapToResponse(saved);
    }

    @Transactional
    public TechnologyResponse updateTechnology(Long id, TechnologyRequest request) {
        Technology technology = technologyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technology not found with ID: " + id));

        if (technologyRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw new BadRequestException("Technology with name '" + request.getName() + "' already exists");
        }

        // Delete old logo if it changed
        String oldLogo = technology.getLogoUrl();
        if (!oldLogo.equalsIgnoreCase(request.getLogoUrl())) {
            fileUploadService.deleteFileByUrl(oldLogo);
        }

        technology.setName(request.getName().trim());
        technology.setLogoUrl(request.getLogoUrl().trim());
        technology.setDisplayOrder(request.getDisplayOrder());
        technology.setIsActive(request.getIsActive());

        Technology updated = technologyRepository.save(technology);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteTechnology(Long id) {
        Technology technology = technologyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technology not found with ID: " + id));

        // Delete logo file
        fileUploadService.deleteFileByUrl(technology.getLogoUrl());

        technologyRepository.delete(technology);
    }

    @Transactional
    public TechnologyResponse toggleStatus(Long id, Boolean isActive) {
        Technology technology = technologyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technology not found with ID: " + id));

        technology.setIsActive(isActive);
        Technology updated = technologyRepository.save(technology);
        return mapToResponse(updated);
    }

    private TechnologyResponse mapToResponse(Technology tech) {
        return TechnologyResponse.builder()
                .id(tech.getId())
                .name(tech.getName())
                .logoUrl(tech.getLogoUrl())
                .displayOrder(tech.getDisplayOrder())
                .isActive(tech.getIsActive())
                .createdAt(tech.getCreatedAt())
                .updatedAt(tech.getUpdatedAt())
                .build();
    }
}
