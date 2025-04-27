package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.agro.agriculturesystem.dto.ForumTopicsDTO;
import org.agro.agriculturesystem.model.ForumTopics;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.service.ForumTopicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/forum/topics")
public class ForumTopicsController {

    private final ForumTopicsService forumTopicsService;

    @Autowired
    public ForumTopicsController(ForumTopicsService forumTopicsService) {
        this.forumTopicsService = forumTopicsService;
    }

    @PostMapping
    public ResponseEntity<?> createTopic(@Valid @RequestBody ForumTopicsDTO dto, HttpSession session) {
        int current = (int) session.getAttribute("userId");
        if (current == 0) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", "error",
                    "message", "User not logged in"
            ));
        }
        dto.setAuthorId(current);

        try {
            ForumTopics created = forumTopicsService.createForumTopic(dto);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Topic created successfully",
                    "redirectUrl", "/forum"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ForumTopics> getTopicById(@PathVariable Long id) {
        return ResponseEntity.of(forumTopicsService.getTopicById(id));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ForumTopics> getTopicBySlug(@PathVariable String slug) {
        return ResponseEntity.of(forumTopicsService.getTopicBySlug(slug));
    }

    @GetMapping
    public ResponseEntity<Page<ForumTopics>> getAllTopics(Pageable pageable) {
        return ResponseEntity.ok(forumTopicsService.getAllTopics(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTopic(
            @PathVariable Long id,
            @RequestBody ForumTopicsDTO dto) {
        try {
            ForumTopics updated = forumTopicsService.updateTopic(id, dto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable Long id) {
        forumTopicsService.deleteTopic(id);
        return ResponseEntity.noContent().build();
    }
}