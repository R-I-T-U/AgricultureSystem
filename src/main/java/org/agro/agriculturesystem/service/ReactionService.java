package org.agro.agriculturesystem.service;

import jakarta.persistence.EntityNotFoundException;
import org.agro.agriculturesystem.dto.ReactionDTO;
import org.agro.agriculturesystem.model.*;
import org.agro.agriculturesystem.repository.ForumReplyRepo;
import org.agro.agriculturesystem.repository.ForumTopicsRepo;
import org.agro.agriculturesystem.repository.ReactionRepo;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ReactionService {

    private final ReactionRepo reactionRepo;
    private final ForumTopicsRepo forumTopicsRepo;
    private final UserRepository userRepo;
    private final ForumReplyRepo forumReplyRepo;

    public ReactionService(ReactionRepo reactionRepo, ForumTopicsRepo forumTopicsRepo,
                           UserRepository userRepo, ForumReplyRepo forumReplyRepo) {
        this.reactionRepo = reactionRepo;
        this.forumTopicsRepo = forumTopicsRepo;
        this.userRepo = userRepo;
        this.forumReplyRepo = forumReplyRepo;
    }

    private ReactionDTO convertToDTO(Reaction reaction) {
        ReactionDTO reactionDTO = new ReactionDTO();
        reactionDTO.setId(reaction.getId());
        reactionDTO.setReactionType(reaction.getReactionType());
        reactionDTO.setUserId(reaction.getUser().getId());
        reactionDTO.setCreatedAt(reaction.getCreatedAt());

        if (reaction.getTopic() != null) {
            reactionDTO.setTopicId(reaction.getTopic().getId());
        }

        if (reaction.getReply() != null) {
            reactionDTO.setReplyId(reaction.getReply().getId());
        }

        return reactionDTO;
    }

    public Map<String, Long> getReactionTypeCountsForTopic(Long topicId) {
        List<Object[]> results = reactionRepo.countReactionsByTypeForTopic(topicId);
        Map<String, Long> reactionMap = new HashMap<>();
        for (Object[] row : results) {
            reactionMap.put((String) row[0], (Long) row[1]);
        }
        return reactionMap;
    }

    public Map<String, Long> getReactionTypeCountsForReply(Long replyId) {
        List<Object[]> results = reactionRepo.countReactionsByTypeForReply(replyId);
        Map<String, Long> reactionMap = new HashMap<>();
        for (Object[] row : results) {
            reactionMap.put((String) row[0], (Long) row[1]);
        }
        return reactionMap;
    }

    @Transactional
    public void deleteReaction(Long reactionId) {
        if (reactionRepo.existsById(reactionId)) {
            reactionRepo.deleteById(reactionId);
        } else {
            throw new EntityNotFoundException("Reaction not found with id: " + reactionId);
        }
    }

    @Transactional
    public Map<String, Object> addReaction(ReactionDTO reactionDTO) {
        User user = userRepo.findById(reactionDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Optional<Reaction> existingReaction;
        if (reactionDTO.getTopicId() != null) {
            existingReaction = reactionRepo.findByUserAndTopic((long) user.getId(), reactionDTO.getTopicId());
        } else if (reactionDTO.getReplyId() != null) {
            existingReaction = reactionRepo.findByUserAndReply((long) user.getId(), reactionDTO.getReplyId());
        } else {
            throw new IllegalArgumentException("Either topicId or replyId must be provided");
        }

        // Handle existing reaction
        if (existingReaction.isPresent()) {
            Reaction reaction = existingReaction.get();

            // Check if this is a toggle operation (same reaction type)
            if (reaction.getReactionType().equals(reactionDTO.getReactionType())) {
                // Check toggle count limit
                if (reaction.getToggleCount() >= 2) {
                    // Check if 15 minutes have passed since last toggle
                    if (reaction.getLastToggleTime().plusMinutes(15).isAfter(LocalDateTime.now())) {
                        throw new IllegalStateException("You have reached the maximum number of toggles. Please wait 15 minutes before trying again.");
                    } else {
                        // Reset toggle count after 15 minutes
                        reaction.setToggleCount(0);
                    }
                }

                // Toggle the reaction
                reaction.setIsActive(!reaction.getIsActive());
                reaction.setToggleCount(reaction.getToggleCount() + 1);
                reaction.setLastToggleTime(LocalDateTime.now());
                reactionRepo.save(reaction);

                return Map.of(
                        "status", "success",
                        "action", reaction.getIsActive() ? "added" : "removed",
                        "message", reaction.getIsActive() ? "Reaction added successfully" : "Reaction removed successfully"
                );
            } else {
                // Different reaction type - update the existing one
                reaction.setReactionType(reactionDTO.getReactionType());
                reaction.setIsActive(true);
                reaction.setToggleCount(0);
                reaction.setLastToggleTime(LocalDateTime.now());
                reactionRepo.save(reaction);
                return Map.of(
                        "status", "success",
                        "action", "updated",
                        "message", "Reaction updated successfully"
                );
            }
        }

        // Create new reaction
        ForumTopics topic = reactionDTO.getTopicId() != null ?
                forumTopicsRepo.findById(reactionDTO.getTopicId()).orElse(null) : null;
        ForumReply reply = reactionDTO.getReplyId() != null ?
                forumReplyRepo.findById(reactionDTO.getReplyId()).orElse(null) : null;

        try {
            Reaction newReaction = Reaction.builder()
                    .reactionType(reactionDTO.getReactionType())
                    .topic(topic)
                    .user(user)
                    .reply(reply)
                    .createdAt(LocalDateTime.now())
                    .toggleCount(0)
                    .lastToggleTime(LocalDateTime.now())
                    .isActive(true)
                    .build();

            reactionRepo.save(newReaction);
            return Map.of(
                    "status", "success",
                    "action", "added",
                    "message", "Reaction added successfully"
            );
        } catch (Exception e) {
            throw new IllegalStateException("Could not add reaction: " + e.getMessage());
        }
    }
}
