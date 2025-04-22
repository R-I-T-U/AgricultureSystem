package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.model.GuideCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FarmGuideRepo extends JpaRepository<FarmGuide, Integer> {
    Optional<FarmGuide> findByTitle(String title);
    List<FarmGuide> findByFeaturedTrue();
    Optional<FarmGuide> findBySlug(String slug);
}
