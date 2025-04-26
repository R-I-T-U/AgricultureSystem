package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.dto.ForumCatDTO;
import org.agro.agriculturesystem.model.ForumCategory;
import org.agro.agriculturesystem.repository.ForumCatRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ForumCatService {

    @Autowired
    private ForumCatRepo forumCatRepo;

    // CREATE operation
    @Transactional
    public ForumCategory addForumCat(ForumCatDTO forumCatDTO) {
        if(forumCatRepo.findByName(forumCatDTO.getName()).isPresent()) {
            throw new RuntimeException("Forum Category already exists");
        }

        ForumCategory forumCat = new ForumCategory();
        forumCat.setName(forumCatDTO.getName());
        forumCat.setDescription(forumCatDTO.getDescription());
        forumCat.setTopicsCount(0);
        forumCat.setPostsCount(0);
        forumCat.setStatus(Objects.equals(forumCatDTO.getStatus(), "on") ? "on" : "off");
        forumCat.setCreatedAt(LocalDateTime.now());
        forumCat.setUpdatedAt(LocalDateTime.now());

        return forumCatRepo.save(forumCat);
    }

    // READ operations
    public List<ForumCategory> getAllCategories() {
        return forumCatRepo.findAll();
    }

    public ForumCategory getCategoryById(int id) {
        return forumCatRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Forum category not found with id: " + id));
    }

    // UPDATE operation
    @Transactional
    public ForumCategory updateForumCategory(int id, ForumCatDTO forumCatDTO) {
        ForumCategory existingCat = getCategoryById(id);

        existingCat.setName(forumCatDTO.getName());
        existingCat.setDescription(forumCatDTO.getDescription());
        existingCat.setStatus(Objects.equals(forumCatDTO.getStatus(), "on") ? "on" : "off");
        existingCat.setUpdatedAt(LocalDateTime.now());

        return forumCatRepo.save(existingCat);
    }

    // DELETE operation
    @Transactional
    public void deleteForumCategory(int id) {
        ForumCategory category = getCategoryById(id);

        // Business rule: Can't delete if it has content
        if (category.getTopicsCount() > 0 || category.getPostsCount() > 0) {
            throw new RuntimeException(
                    "Cannot delete category with existing content. Remove topics/posts first.");
        }

        forumCatRepo.delete(category);
    }

    // Custom exception classes
    public static class ForumOperationException extends RuntimeException {
        public ForumOperationException(String message) {
            super(message);
        }
    }
}