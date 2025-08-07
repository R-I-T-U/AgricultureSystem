package org.agro.agriculturesystem.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@Table(name = "weather_impact")
public class WeatherImpact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cropName;

    @Column(nullable = false)
    private Double minTemp;

    @Column(nullable = false)
    private Double maxTemp;

    @Column(nullable = false)
    private Double optimalMinTemp;

    @Column(nullable = false)
    private Double optimalMaxTemp;

    @Column(nullable = false)
    private Integer minHumidity;

    @Column(nullable = false)
    private Integer maxHumidity;

    @Column(nullable = false)
    private Integer optimalMinHumidity;

    @Column(nullable = false)
    private Integer optimalMaxHumidity;

    @Column(nullable = false)
    private Double minRainfall;

    @Column(nullable = false)
    private Double maxRainfall;

    @Column(nullable = false)
    private Double optimalRainfall;

    @Column(nullable = false, length = 1000)
    private String coldStressMsg;

    @Column(nullable = false, length = 1000)
    private String heatStressMsg;

    @Column(nullable = false, length = 1000)
    private String lowHumidityMsg;

    @Column(nullable = false, length = 1000)
    private String highHumidityMsg;

    @Column(nullable = false, length = 1000)
    private String droughtMsg;

    @Column(nullable = false, length = 1000)
    private String floodMsg;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

}