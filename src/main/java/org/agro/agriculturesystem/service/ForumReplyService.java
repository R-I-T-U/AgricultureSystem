package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.dto.ForumReplyDTO;
import org.agro.agriculturesystem.model.ForumReply;
import org.agro.agriculturesystem.model.ForumTopics;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.ForumReplyRepo;
import org.agro.agriculturesystem.repository.ForumTopicsRepo;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ForumReplyService {

    private final ForumReplyRepo forumReplyRepository;
    private final ForumTopicsRepo forumTopicRepository;
    private final UserRepository userRepository;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ForumReplyService(ForumReplyRepo forumReplyRepository, ForumTopicsRepo forumTopicRepository, UserRepository userRepository) {
        this.forumReplyRepository = forumReplyRepository;
        this.forumTopicRepository = forumTopicRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ForumReplyDTO createReply(ForumReplyDTO replyDTO) {
        ForumTopics topic = forumTopicRepository.findById(replyDTO.getTopicId())
                .orElseThrow(() -> new RuntimeException("Topic not found with id: " + replyDTO.getTopicId()));

        User user = userRepository.findById(replyDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + replyDTO.getUserId()));

        ForumReply reply = new ForumReply();
        reply.setContent(replyDTO.getContent());
        reply.setNotifyReplies(replyDTO.getNotifyReplies() != null ? replyDTO.getNotifyReplies() : true);
        reply.setTopic(topic);
        reply.setUser(user);

        ForumReply savedReply = forumReplyRepository.save(reply);
        return convertToDTO(savedReply);
    }

//    public ForumReplyDTO getReplyById(int id) {
//        ForumReply reply = forumReplyRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Reply not found with id: " + id));
//        return convertToDTO(reply);
//    }
//
//    public List<ForumReplyDTO> getRepliesByTopicId(Long topicId) {
//        List<ForumReply> replies = forumReplyRepository.findByTopicId(topicId);
//        return replies.stream()
//                .map(this::convertToDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Transactional
//    public ForumReplyDTO updateReply(int id, ForumReplyDTO replyDTO) {
//        ForumReply existingReply = forumReplyRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Reply not found with id: " + id));
//
//        existingReply.setContent(replyDTO.getContent());
//        if (replyDTO.getNotifyReplies() != null) {
//            existingReply.setNotifyReplies(replyDTO.getNotifyReplies());
//        }
//        existingReply.setUpdatedAt(LocalDateTime.now());
//
//        ForumReply updatedReply = forumReplyRepository.save(existingReply);
//        return convertToDTO(updatedReply);
//    }
//
//    @Transactional
//    public void deleteReply(int id) {
//        ForumReply reply = forumReplyRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Reply not found with id: " + id));
//        forumReplyRepository.delete(reply);
//    }

    private ForumReplyDTO convertToDTO(ForumReply reply) {
        ForumReplyDTO dto = new ForumReplyDTO();
        dto.setId(reply.getId());
        dto.setContent(reply.getContent());
        dto.setNotifyReplies(reply.getNotifyReplies());
        dto.setTopicId(reply.getTopic().getId());
        dto.setUserId(reply.getUser().getId());
        dto.setCreatedAt(reply.getCreatedAt().format(formatter));
        dto.setUpdatedAt(reply.getUpdatedAt().format(formatter));
        return dto;
    }
}