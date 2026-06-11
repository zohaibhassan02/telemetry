package com.quantifeel.sensor;

import com.quantifeel.common.ResourceNotFoundException;
import com.quantifeel.sensor.dto.SensorRequest;
import com.quantifeel.sensor.dto.SensorResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD for sensors. Resolves the owning line and maps entity &lt;-&gt; DTO in this layer. */
@Service
@Transactional
public class SensorService {

    private final SensorRepository sensors;
    private final ProductionLineRepository lines;

    public SensorService(SensorRepository sensors, ProductionLineRepository lines) {
        this.sensors = sensors;
        this.lines = lines;
    }

    @Transactional(readOnly = true)
    public List<SensorResponse> findAll() {
        return sensors.findAllWithLine().stream().map(SensorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SensorResponse findById(Long id) {
        return SensorResponse.from(getOrThrow(id));
    }

    public SensorResponse create(SensorRequest request) {
        Sensor sensor = new Sensor(request.name(), resolveLine(request.lineId()), request.status());
        return SensorResponse.from(sensors.save(sensor));
    }

    public SensorResponse update(Long id, SensorRequest request) {
        Sensor sensor = getOrThrow(id);
        sensor.setName(request.name());
        sensor.setLine(resolveLine(request.lineId()));
        sensor.setStatus(request.status());
        return SensorResponse.from(sensor);
    }

    public void delete(Long id) {
        sensors.delete(getOrThrow(id));
    }

    private Sensor getOrThrow(Long id) {
        return sensors.findByIdWithLine(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Sensor", id));
    }

    private ProductionLine resolveLine(Long lineId) {
        return lines.findById(lineId)
                .orElseThrow(() -> ResourceNotFoundException.of("ProductionLine", lineId));
    }
}
