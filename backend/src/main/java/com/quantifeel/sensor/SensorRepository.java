package com.quantifeel.sensor;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    List<Sensor> findByLineId(Long lineId);

    List<Sensor> findByStatus(SensorStatus status);

    /**
     * Join-fetch the owning line so the response can include the line name
     * without a per-row lazy load (open-in-view is disabled).
     */
    @Query("select s from Sensor s join fetch s.line order by s.id")
    List<Sensor> findAllWithLine();

    @Query("select s from Sensor s join fetch s.line where s.id = :id")
    Optional<Sensor> findByIdWithLine(Long id);
}
