package com.quantifeel.sensor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A production line within a facility; groups the sensors mounted on it. */
@Entity
@Table(name = "production_lines")
@Getter
@Setter
@NoArgsConstructor
public class ProductionLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String facility;

    public ProductionLine(String name, String facility) {
        this.name = name;
        this.facility = facility;
    }
}
