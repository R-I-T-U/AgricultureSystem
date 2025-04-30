package org.agro.agriculturesystem.service;

import jakarta.persistence.EntityNotFoundException;
import org.agro.agriculturesystem.dto.FarmGuideDTO;
import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.repository.FarmGuideRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
            if (farmGuideDTO.getStatus() != null && !isValidStatus(farmGuideDTO.getStatus())) {
                throw new IllegalArgumentException("Invalid status. Allowed values: draft, published, pending_review");
            }

            FarmGuide farmGuide = new FarmGuide();
            farmGuide.setTitle(farmGuideDTO.getTitle());
            farmGuide.setSlug(generateSlug(farmGuideDTO.getTitle()));
            farmGuide.setExcerpt(farmGuideDTO.getExcerpt());
            farmGuide.setContent(farmGuideDTO.getContent());
            farmGuide.setCategory(farmGuideDTO.getCategory());
            farmGuide.setSubcategory(farmGuideDTO.getSubcategory());
            farmGuide.setAuthorId(farmGuideDTO.getAuthorId());
            farmGuide.setMetaTitle(farmGuideDTO.getMetaTitle());
            farmGuide.setMetaDescription(farmGuideDTO.getMetaDescription());
            farmGuide.setKeywords(farmGuideDTO.getKeywords());
            farmGuide.setFeaturedPosition(1);

            Boolean isFeatured = farmGuideDTO.getFeatured() != null ? farmGuideDTO.getFeatured() : false;
            farmGuide.setFeatured(isFeatured);

            farmGuide.setStatus(FarmGuide.GuideStatus.valueOf(farmGuideDTO.getStatus()));
            farmGuide.setViewCount(0);
            farmGuide.setCreatedAt(LocalDateTime.now());
            farmGuide.setUpdatedAt(LocalDateTime.now());

            String storedFileName = saveImage(farmGuideDTO.getFeaturedImage());
            farmGuide.setFeaturedImage(storedFileName);

            FarmGuide savedGuide = farmGuideRepo.save(farmGuide);
            return savedGuide;

        } catch (Exception e) {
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

        if (dto.getFeaturedImage() != null && !dto.getFeaturedImage().isEmpty()) {
            String newImageFileName = saveImage(dto.getFeaturedImage());
            guide.setFeaturedImage(newImageFileName);
        }

        guide.setTitle(dto.getTitle());
        guide.setSlug(generateSlug(dto.getTitle()));
        guide.setExcerpt(dto.getExcerpt());
        guide.setContent(dto.getContent());
        guide.setCategory(dto.getCategory());
        guide.setSubcategory(dto.getSubcategory());
        guide.setAuthorId(dto.getAuthorId());// session bata
        guide.setViewCount(dto.getViewCount());
        guide.setMetaTitle(dto.getMetaTitle());
        guide.setMetaDescription(dto.getMetaDescription());
        guide.setUpdatedAt(LocalDateTime.now());

        if (dto.getFeatured() != null) {
            guide.setFeatured(dto.getFeatured());
        } else {
            guide.setFeatured(false);
        }

        guide.setFeaturedPosition(dto.getFeaturedPosition());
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


    public String saveImage(MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        try {
            String uploadDir = "uploads/farmguides/";

            // Create the directory if it doesn't exist
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Generate a unique filename (optional but good practice)
            String originalFilename = imageFile.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + originalFilename;

            // Full path to save the file
            Path filePath = Paths.get(uploadDir, fileName);

            // Save the file
            Files.write(filePath, imageFile.getBytes());

            return fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Page<FarmGuide> getPaginatedFarmGuides(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return farmGuideRepo.findAll(pageable);
    }

}