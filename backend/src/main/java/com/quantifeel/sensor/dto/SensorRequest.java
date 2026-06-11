package com.quantifeel.sensor.dto;

import com.quantifeel.sensor.SensorStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Create/update payload for a sensor. {@code lineId} must reference an existing production line. */
public record SensorRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull Long lineId,
        @NotNull SensorStatus status) {
}
