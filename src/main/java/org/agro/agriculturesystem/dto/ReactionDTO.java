package org.agro.agriculturesystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReactionDTO {
    private Long id;
    private String reactionType;
    private int userId;
    private Long topicId;
    private Long replyId;
    private LocalDateTime createdAt;
}
