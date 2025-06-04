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

    @Transactional
    public void addReaction(ReactionDTO reactionDTO) {
        try {
            User user = userRepo.findById(reactionDTO.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("User  not found"));

            ForumTopics topic = forumTopicsRepo.findById(reactionDTO.getTopicId()).orElse(null);
            ForumReply reply = forumReplyRepo.findById(reactionDTO.getReplyId()).orElse(null);

            Reaction reaction = Reaction.builder()
                    .reactionType(reactionDTO.getReactionType())
                    .topic(topic)
                    .user(user)
                    .reply(reply)
                    .createdAt(LocalDateTime.now())
                    .build();

            Reaction savedReaction = reactionRepo.save(reaction);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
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

}
