package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.PricePrediction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricePredictionRepository extends JpaRepository<PricePrediction, Long> {
}