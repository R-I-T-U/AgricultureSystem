package org.agro.agriculturesystem.dto;

import lombok.Data;

@Data
public class ForumReplyDTO {
    private Long id;
    private String content;
    private Boolean notifyReplies;
    private Long topicId;
    private int userId;
    private String createdAt;
    private String updatedAt;
}
