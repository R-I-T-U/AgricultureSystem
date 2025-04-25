package org.agro.agriculturesystem.marketforecast;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CropPriceData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String crop;
    private String market;
    private LocalDate date;
    private Double price; // Price in NPR per kg
    private Double rainfall; // Monthly rainfall in mm
    private Double temperature; // Average temperature in Celsius
    private Double humidity; // Average humidity percentage
    private Integer month; // Month of the year (1-12)
    private Double productionVolume; // Production volume in metric tons
    private Double demandIndex; // Normalized demand index (0-1)
    private Double fuelPrice; // Diesel price in NPR per liter
    private Double previousMonthPrice; // Previous month's price
    private Double previousYearPrice; // Price from same month in previous year
}