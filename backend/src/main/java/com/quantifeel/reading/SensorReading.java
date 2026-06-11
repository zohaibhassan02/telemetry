package com.quantifeel.reading;

import com.quantifeel.sensor.Sensor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A single telemetry sample from a {@link Sensor}. High-volume and
 * append-only; queried by sensor over a time window.
 */
@Entity
@Table(name = "sensor_readings")
@Getter
@Setter
@NoArgsConstructor
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;

    // `timestamp` is a SQL keyword; backticks tell Hibernate to quote the
    // identifier so it matches the quoted column in the Flyway migration.
    @Column(name = "`timestamp`", nullable = false)
    private Instant timestamp;

    @Column(name = "shock_g_force", nullable = false)
    private double shockGForce;

    @Column(name = "tilt_degrees", nullable = false)
    private double tiltDegrees;

    @Column(name = "temperature_c", nullable = false)
    private double temperatureC;

    @Column(name = "pressure_psi", nullable = false)
    private double pressurePsi;

    public SensorReading(Sensor sensor, Instant timestamp, double shockGForce,
                         double tiltDegrees, double temperatureC, double pressurePsi) {
        this.sensor = sensor;
        this.timestamp = timestamp;
        this.shockGForce = shockGForce;
        this.tiltDegrees = tiltDegrees;
        this.temperatureC = temperatureC;
        this.pressurePsi = pressurePsi;
    }
}
