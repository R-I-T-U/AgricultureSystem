package org.agro.agriculturesystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ForumReplyDTO {
    private Long id;
    private String content;
    private Boolean notifyReplies;
    private Long topicId;
    private int userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
