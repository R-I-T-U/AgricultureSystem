package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.dto.ReactionDTO;
import org.agro.agriculturesystem.model.ForumReply;
import org.agro.agriculturesystem.model.ForumTopics;
import org.agro.agriculturesystem.model.Reaction;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.ForumReplyRepo;
import org.agro.agriculturesystem.repository.ForumTopicsRepo;
import org.agro.agriculturesystem.repository.ReactionRepo;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
    public ReactionDTO addReaction(ReactionDTO reactionDTO) {

        User user = userRepo.findById(reactionDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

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
        return convertToDTO(savedReaction);

    }

    private ReactionDTO convertToDTO(Reaction reaction) {
        ReactionDTO reactionDTO = new ReactionDTO();
        reactionDTO.setId(reaction.getId());
        reactionDTO.setTopicId(reaction.getTopic().getId());
        reactionDTO.setReactionType(reaction.getReactionType());
        reactionDTO.setUserId(reaction.getUser().getId());
        reactionDTO.setReplyId(reaction.getReply().getId());
        reactionDTO.setCreatedAt(reaction.getCreatedAt());
        return reactionDTO;
    }
}
