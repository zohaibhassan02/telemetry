package com.quantifeel.sensor.dto;

import com.quantifeel.sensor.Sensor;
import com.quantifeel.sensor.SensorStatus;

/**
 * API representation of a {@link Sensor}. Carries the owning line's id and name
 * so the dashboard can render the line without a second fetch.
 */
public record SensorResponse(
        Long id,
        String name,
        Long lineId,
        String lineName,
        SensorStatus status) {

    public static SensorResponse from(Sensor sensor) {
        return new SensorResponse(
                sensor.getId(),
                sensor.getName(),
                sensor.getLine().getId(),
                sensor.getLine().getName(),
                sensor.getStatus());
    }
}
