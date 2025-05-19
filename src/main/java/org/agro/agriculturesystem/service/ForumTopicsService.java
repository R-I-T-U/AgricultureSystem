package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.dto.ForumTopicsDTO;
import org.agro.agriculturesystem.model.ForumCategory;
import org.agro.agriculturesystem.model.ForumTopics;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.ForumCatRepo;
import org.agro.agriculturesystem.repository.ForumTopicsRepo;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ForumTopicsService {

    private final ForumTopicsRepo topicsRepo;
    private final ForumCatRepo catRepo;
    private final UserRepository userRepo;

    @Autowired
    public ForumTopicsService(ForumTopicsRepo topicsRepo, ForumCatRepo catRepo, UserRepository userRepo) {
        this.topicsRepo = topicsRepo;
        this.catRepo = catRepo;
        this.userRepo = userRepo;
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    @Transactional
    public ForumTopics createForumTopic(ForumTopicsDTO dto) {
        String title = dto.getTitle();
        String content = dto.getContent();
        String tags = dto.getTags();

        if (topicsRepo.findByTitle(dto.getTitle()).isPresent()) {
            throw new IllegalArgumentException("Topic title must be unique");
        }

        if (title == null || title.trim().length() < 5 || !title.matches("^[A-Za-z0-9 ,.\\-!?']{5,100}$")) {
            throw new IllegalArgumentException("Invalid title. It must be 5–100 characters long and can include letters, numbers, basic punctuation, and spaces.");
        }

        if (content == null || content.trim().length() < 10) {
            throw new IllegalArgumentException("Content must be at least 10 characters long.");
        }

        if (tags != null && !tags.matches("^[a-zA-Z0-9,\\- ]{0,100}$")) {
            throw new IllegalArgumentException("Tags can only contain letters, numbers, commas, hyphens, and spaces.");
        }

        ForumCategory category = catRepo.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid category ID"));
        User author = userRepo.findById(dto.getAuthorId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return topicsRepo.save(
                ForumTopics.builder()
                        .title(dto.getTitle())
                        .content(dto.getContent())
                        .slug(generateSlug(dto.getTitle()))
                        .status("active")
                        .viewCount(0)
                        .replyCount(0)
                        .tags(dto.getTags())
                        .category(category)
                        .author(author)
                        .build()
        );
    }

    public Optional<ForumTopics> getTopicById(Long id) {
        return topicsRepo.findById(id);
    }

    public ForumTopics getTopicBySlug(String slug) {
        return topicsRepo.findBySlug(slug);
    }

    public Page<ForumTopics> getAllTopics(Pageable pageable) {
        return topicsRepo.findAll(pageable);
    }
//
//    @Transactional
//    public ForumTopics updateTopic(Long id, ForumTopicsDTO dto) {
//        ForumTopics existing = topicsRepo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Topic not found"));
//
//        if (dto.getTitle() != null) {
//            String title = dto.getTitle().trim();
//            if (title.length() < 5 || !title.matches("^[A-Za-z0-9 ,.\\-!?']{5,100}$")) {
//                throw new IllegalArgumentException("Invalid title. Must be 5–100 characters and contain only letters, numbers, punctuation, and spaces.");
//            }
//
//            if (!title.equalsIgnoreCase(existing.getTitle()) &&
//                    topicsRepo.findByTitle(title).isPresent()) {
//                throw new IllegalArgumentException("Another topic with this title already exists.");
//            }
//
//            existing.setTitle(title);
//            existing.setSlug(generateSlug(title));
//        }
//        if (dto.getContent() != null) {
//            String content = dto.getContent().trim();
//            if (content.length() < 10) {
//                throw new IllegalArgumentException("Content must be at least 10 characters long.");
//            }
//            existing.setContent(content);
//        }
////        if (dto.getTags() != null) existing.setTags(dto.getTags());
////
////        if (dto.getTags() != null) {
////            String tags = dto.getTags().trim();
////            if (!tags.matches("^[a-zA-Z0-9,\\- ]{0,100}$")) {
////                throw new IllegalArgumentException("Tags can only contain letters, numbers, commas, hyphens, and spaces.");
////            }
////            existing.setTags(tags);
////        }
//        return topicsRepo.save(existing);
//    }
//
//    @Transactional
//    public void deleteTopic(Long id) {
//        topicsRepo.deleteById(id);
//    }
}
