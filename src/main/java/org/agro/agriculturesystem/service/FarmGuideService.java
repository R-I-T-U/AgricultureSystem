package org.agro.agriculturesystem.service;

import jakarta.persistence.EntityNotFoundException;
import org.agro.agriculturesystem.dto.FarmGuideDTO;
import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.model.GuideCategory;
import org.agro.agriculturesystem.repository.FarmGuideRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FarmGuideService {

    //    logger instance for the GuideCategoryService class using the SLF4J (Simple Logging Facade for Java) logging framework.
//    Helps with debugging, auditing, and monitoring application behavior.
//    SLF4J's factory method to create a logger for the specified class (GuideCategoryService.class).
//    The logger will automatically identify the class name in log messages.

    private static final Logger log = LoggerFactory.getLogger(FarmGuideService.class);

    @Autowired
    private FarmGuideRepo farmGuideRepo;

    @Transactional
    public FarmGuide addFarmGuide(FarmGuideDTO farmGuideDTO) {
        try {
            log.info("Creating new farm guide with title: {}", farmGuideDTO.getTitle());

            if (farmGuideDTO.getStatus() != null && !isValidStatus(farmGuideDTO.getStatus())) {
                throw new IllegalArgumentException("Invalid status. Allowed values: draft, published, pending_review");
            }

            FarmGuide farmGuide = new FarmGuide();
            farmGuide.setTitle(farmGuideDTO.getTitle());
            farmGuide.setSlug(generateSlug(farmGuideDTO.getTitle()));
            farmGuide.setExcerpt(farmGuideDTO.getExcerpt());
            farmGuide.setContent(farmGuideDTO.getContent());
            farmGuide.setFeaturedImage(farmGuideDTO.getFeaturedImage());
            farmGuide.setCategory(farmGuideDTO.getCategory());
            farmGuide.setSubcategory(farmGuideDTO.getSubcategory());
            farmGuide.setAuthorId(farmGuideDTO.getAuthorId());
            farmGuide.setMetaTitle(farmGuideDTO.getMetaTitle());
            farmGuide.setMetaDescription(farmGuideDTO.getMetaDescription());
            farmGuide.setFeatured(farmGuideDTO.getFeatured() != null ? farmGuideDTO.getFeatured() : false);
            farmGuide.setStatus(FarmGuide.GuideStatus.valueOf(farmGuideDTO.getStatus()));
            farmGuide.setViewCount(0);
            farmGuide.setCreatedAt(LocalDateTime.now());
            farmGuide.setUpdatedAt(LocalDateTime.now());

            FarmGuide savedGuide = farmGuideRepo.save(farmGuide);
            log.debug("Successfully created guide with ID: {}", savedGuide.getId());
            return savedGuide;

        } catch (Exception e) {
            log.error("Failed to create farm guide: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create guide: " + e.getMessage(), e);
        }
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "") // Remove special chars
                .replaceAll("\\s+", "-")          // Replace spaces with hyphens
                .replaceAll("-+", "-");           // Collapse multiple hyphens
    }

    private boolean isValidStatus(String status) {
        return status.equals("draft") ||
                status.equals("published") ||
                status.equals("pending_review");
    }

    public List<FarmGuide> getAllFarmGuides() {
        return farmGuideRepo.findAll();
    }

   @Transactional
    public void deleteFarmGuide(int id) {
       FarmGuide f = farmGuideRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("FarmGuide not found with id: " + id));
       try{
           farmGuideRepo.delete(f);
           log.info("");
       }catch (Exception e) {
           log.error("Error deleting guide ID: {}", id, e);
       }
    }

    public FarmGuide getFarmGuideById(int id) {
        return farmGuideRepo.findById(id).orElseThrow(() -> new RuntimeException("Guide not found"));
    }

    @Transactional
    public void updateFarmGuide(FarmGuideDTO dto, int id) {
        FarmGuide guide = farmGuideRepo.findById(id).orElseThrow(() -> new RuntimeException("Guide not found"));
        guide.setTitle(dto.getTitle());
        guide.setSlug(generateSlug(dto.getTitle()));
        guide.setExcerpt(dto.getExcerpt());
        guide.setContent(dto.getContent());
        guide.setFeaturedImage(dto.getFeaturedImage());
        guide.setCategory(dto.getCategory());
        guide.setSubcategory(dto.getSubcategory());
        guide.setAuthorId(dto.getAuthorId());// session bata
        guide.setViewCount(dto.getViewCount());
        guide.setMetaTitle(dto.getMetaTitle());
        guide.setMetaDescription(dto.getMetaDescription());
        guide.setUpdatedAt(LocalDateTime.now());
        guide.setFeatured(dto.getFeatured() != null ? dto.getFeatured() : false);
        guide.setFeaturedPosition(dto.getFeaturedPosition() + 1);
        guide.setKeywords(dto.getKeywords());

// Suggested (add validation like in add method)
        if (dto.getStatus() != null && !isValidStatus(dto.getStatus())) {
            throw new IllegalArgumentException("Invalid status");
        }
        guide.setStatus(FarmGuide.GuideStatus.valueOf(dto.getStatus()));


        farmGuideRepo.save(guide);
    }

    // In FarmGuideService.java
    public FarmGuide getFarmGuideBySlug(String slug) {
        return farmGuideRepo.findBySlug(slug).orElseThrow(() -> new EntityNotFoundException("Guide not found"));
    }
}