package org.agro.agriculturesystem.service;

import jakarta.transaction.Transactional;
import org.agro.agriculturesystem.dto.GuideCatDTO;
import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.model.GuideCategory;
import org.agro.agriculturesystem.repository.GuideCatRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class GuideCategoryService {
    private static final Logger log = LoggerFactory.getLogger(GuideCategoryService.class);
    @Autowired
    private GuideCatRepo guideCatRepo;

    @Transactional
    public GuideCategory saveGuideCat(GuideCatDTO guideDTO) {
        try{
            if(guideCatRepo.findByName(guideDTO.getName()).isPresent()){
                log.error("Category name is already in use: {}", guideDTO.getName());
                throw new RuntimeException("Category name already exists");
            }

            GuideCategory guideCategory = new GuideCategory();
            guideCategory.setName(guideDTO.getName());
            guideCategory.setDescription(guideDTO.getDescription());
            guideCategory.setGuidesCount(guideDTO.getGuidesCount());
            guideCategory.setStatus(Objects.equals(guideDTO.getStatus(), "on") ? guideDTO.getStatus() : "off");
            guideCategory.setIconClass(guideDTO.getIconClass());
            guideCategory.setCreatedAt(LocalDateTime.now());

            return guideCatRepo.save(guideCategory);
        }catch (Exception e){
            log.error("Error saving guide category: {}", e.getMessage());
            throw e;

        }
    }

    public List<GuideCategory> getAllCategories() {
        return guideCatRepo.findAll();
    }

    @Transactional
    public void deleteGuideCategory(int id) throws CategoryDeletionException {
        GuideCategory category = guideCatRepo.findById(id).orElseThrow(() -> new CategoryDeletionException("Category not found with id: " + id));

        // Business rule: Can't delete if it has guides
        if (category.getGuidesCount() > 0) {
            throw new CategoryDeletionException(
                    "Cannot delete category with existing guides. Move or delete guides first.");
        }

        try {
            guideCatRepo.delete(category);
//            log.info("Deleted category ID: {}, Name: {}", id, category.getName());
        } catch (Exception e) {
            log.error("Error deleting category ID: {}", id, e);
            throw new CategoryDeletionException("Database error while deleting category");
        }
    }

    public class CategoryDeletionException extends Exception {
        public CategoryDeletionException(String message) {
            super(message);
        }
    }

    //hjj
    public GuideCategory getCategoryById(int id) {
        return guideCatRepo.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @Transactional
    public void updateGuideCategory(int id, GuideCatDTO dto) {
        GuideCategory category = guideCatRepo.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setStatus(Objects.equals(dto.getStatus(), "on") ? dto.getStatus() : "off");
        category.setCreatedAt(LocalDateTime.now());
        category.setIconClass(dto.getIconClass());

        guideCatRepo.save(category);
    }

}
