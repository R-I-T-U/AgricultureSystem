package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.MarketDataAverage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketDataAverageRepo extends JpaRepository<MarketDataAverage, Long> {
}