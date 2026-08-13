package com.portfolio.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TechnologyRequest {

    @NotBlank(message = "Technology name is required")
    private String name;

    @NotBlank(message = "Technology logo URL is required")
    private String logoUrl;

    @NotNull(message = "Display order is required")
    @Min(value = 0, message = "Display order must be positive")
    private Integer displayOrder;

    @NotNull(message = "Active status is required")
    private Boolean isActive;
}
