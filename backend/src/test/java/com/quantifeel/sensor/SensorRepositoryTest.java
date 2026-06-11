package com.quantifeel.sensor;

import static org.assertj.core.api.Assertions.assertThat;

import com.quantifeel.RepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

@RepositoryTest
class SensorRepositoryTest {

    @Autowired
    private SensorRepository sensors;

    @Autowired
    private ProductionLineRepository lines;

    @Autowired
    private TestEntityManager em;

    @Test
    void persistsSensorWithLineAssociation() {
        ProductionLine line = lines.save(new ProductionLine("Line A", "Halifax"));

        Sensor saved = sensors.save(new Sensor("Shock-01", line, SensorStatus.ACTIVE));
        em.flush();
        em.clear();

        Sensor reloaded = sensors.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Shock-01");
        assertThat(reloaded.getStatus()).isEqualTo(SensorStatus.ACTIVE);
        assertThat(reloaded.getLine().getId()).isEqualTo(line.getId());
    }

    @Test
    void findByLineIdReturnsOnlySensorsOnThatLine() {
        ProductionLine lineA = lines.save(new ProductionLine("Line A", "Halifax"));
        ProductionLine lineB = lines.save(new ProductionLine("Line B", "Halifax"));
        sensors.save(new Sensor("A-1", lineA, SensorStatus.ACTIVE));
        sensors.save(new Sensor("A-2", lineA, SensorStatus.INACTIVE));
        sensors.save(new Sensor("B-1", lineB, SensorStatus.ACTIVE));

        assertThat(sensors.findByLineId(lineA.getId()))
                .extracting(Sensor::getName)
                .containsExactlyInAnyOrder("A-1", "A-2");
    }

    @Test
    void findByStatusFilters() {
        ProductionLine line = lines.save(new ProductionLine("Line A", "Halifax"));
        sensors.save(new Sensor("ok", line, SensorStatus.ACTIVE));
        sensors.save(new Sensor("broken", line, SensorStatus.FAULT));

        assertThat(sensors.findByStatus(SensorStatus.FAULT))
                .extracting(Sensor::getName)
                .containsExactly("broken");
    }
}
