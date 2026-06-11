package com.quantifeel.sensor;

import com.quantifeel.common.ResourceNotFoundException;
import com.quantifeel.sensor.dto.ProductionLineRequest;
import com.quantifeel.sensor.dto.ProductionLineResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD for production lines. Maps entity &lt;-&gt; DTO so entities never cross the HTTP boundary. */
@Service
@Transactional
public class ProductionLineService {

    private final ProductionLineRepository lines;

    public ProductionLineService(ProductionLineRepository lines) {
        this.lines = lines;
    }

    @Transactional(readOnly = true)
    public List<ProductionLineResponse> findAll() {
        return lines.findAll().stream().map(ProductionLineResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductionLineResponse findById(Long id) {
        return ProductionLineResponse.from(getOrThrow(id));
    }

    public ProductionLineResponse create(ProductionLineRequest request) {
        ProductionLine saved = lines.save(new ProductionLine(request.name(), request.facility()));
        return ProductionLineResponse.from(saved);
    }

    public ProductionLineResponse update(Long id, ProductionLineRequest request) {
        ProductionLine line = getOrThrow(id);
        line.setName(request.name());
        line.setFacility(request.facility());
        return ProductionLineResponse.from(line);
    }

    public void delete(Long id) {
        lines.delete(getOrThrow(id));
    }

    private ProductionLine getOrThrow(Long id) {
        return lines.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("ProductionLine", id));
    }
}
