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
        if (topicsRepo.findByTitle(dto.getTitle()).isPresent()) {
            throw new IllegalArgumentException("Topic title must be unique");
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

    public Optional<ForumTopics> getTopicBySlug(String slug) {
        return topicsRepo.findBySlug(slug);
    }

    public Page<ForumTopics> getAllTopics(Pageable pageable) {
        return topicsRepo.findAll(pageable);
    }

    @Transactional
    public ForumTopics updateTopic(Long id, ForumTopicsDTO dto) {
        ForumTopics existing = topicsRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        if (dto.getTitle() != null) {
            existing.setTitle(dto.getTitle());
            existing.setSlug(generateSlug(dto.getTitle()));
        }
        if (dto.getContent() != null) existing.setContent(dto.getContent());
        if (dto.getTags() != null) existing.setTags(dto.getTags());

        return topicsRepo.save(existing);
    }

    @Transactional
    public void deleteTopic(Long id) {
        topicsRepo.deleteById(id);
    }
}
