package org.agro.agriculturesystem.repository;


import org.agro.agriculturesystem.model.WeatherImpact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeatherImpactRepository extends JpaRepository<WeatherImpact, Long> {
    List<WeatherImpact> findByOrderByCropNameAsc();
    boolean existsByCropName(String cropName);
    boolean existsByCropNameAndIdNot(String cropName, Long id);
}