package org.agro.agriculturesystem.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MarketDataDTO {
    private Long id;
    private String commodity;
    private double currentPrice;
    private LocalDate lastUpdated;
}
