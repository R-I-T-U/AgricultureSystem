package org.agro.agriculturesystem.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class ForumTopicsDTO {
    private int id;
    private String title;
    private String slug;
    private String content;
    private String status;
    private Integer viewCount;
    private Integer replyCount;
    private int categoryId;
    private int authorId;
    private Set<String> tags;
    private LocalDateTime updatedAt;

}

