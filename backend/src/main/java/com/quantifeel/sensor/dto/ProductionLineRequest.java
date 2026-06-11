package com.quantifeel.sensor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Create/update payload for a production line. */
public record ProductionLineRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String facility) {
}
