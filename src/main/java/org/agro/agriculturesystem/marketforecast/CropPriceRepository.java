package org.agro.agriculturesystem.marketforecast;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CropPriceRepository extends JpaRepository<CropPriceData, Long> {

    List<CropPriceData> findByCropAndMarketOrderByDateAsc(String crop, String market);

    @Query("SELECT c FROM CropPriceData c WHERE c.crop = ?1 AND c.market = ?2 AND c.date BETWEEN ?3 AND ?4 ORDER BY c.date ASC")
    List<CropPriceData> findByCropAndMarketAndDateRange(String crop, String market, LocalDate startDate, LocalDate endDate);

    @Query("SELECT DISTINCT c.market FROM CropPriceData c WHERE c.crop = ?1")
    List<String> findDistinctMarketsByCrop(String crop);

    @Query("SELECT DISTINCT c.crop FROM CropPriceData c")
    List<String> findDistinctCrops();
}