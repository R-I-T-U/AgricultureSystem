package org.agro.agriculturesystem.dto;

import lombok.Data;
import org.agro.agriculturesystem.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Data
public class FarmGuideDTO {
    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private MultipartFile featuredImage;
    private String category;
    private String subcategory;
    private int authorId;
//    private Integer viewCount = 0;
    private String metaTitle;
    private String metaDescription;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean featured;
    private int featuredPosition = 1;
    private String status;
    private String keywords;
    private String sourceUrl;
    private String sourceName;
}
