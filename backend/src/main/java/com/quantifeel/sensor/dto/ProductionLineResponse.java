package com.quantifeel.sensor.dto;

import com.quantifeel.sensor.ProductionLine;

/** API representation of a {@link ProductionLine}. */
public record ProductionLineResponse(Long id, String name, String facility) {

    public static ProductionLineResponse from(ProductionLine line) {
        return new ProductionLineResponse(line.getId(), line.getName(), line.getFacility());
    }
}
