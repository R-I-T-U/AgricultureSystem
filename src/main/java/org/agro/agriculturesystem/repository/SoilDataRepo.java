package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.SoilData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SoilDataRepo extends JpaRepository<SoilData, Long> {
    Optional<SoilData> findByGridKey(String gridKey);
}