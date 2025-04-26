package org.agro.agriculturesystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ForumCatDTO {
    private String name;
    private String description;
    private int topicsCount;
    private int postsCount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
