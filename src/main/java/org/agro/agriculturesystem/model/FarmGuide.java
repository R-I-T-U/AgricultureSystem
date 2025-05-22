package org.agro.agriculturesystem.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "guides")
public class FarmGuide {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String title;

    @Column(unique = true ,nullable = false)
    private String slug;

    @Column
    private String excerpt;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name ="featured_image")
    private String featuredImage;

    @Column(nullable = true)
    private String category;

    @Column
    private String subcategory;

    private int authorId;

//    @Column(name = "view_count")
//    private int viewCount;

    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description")
    private String metaDescription;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_featured")
    private Boolean featured;

    @Column(name = "featured_position")
    private int featuredPosition;

    public enum GuideStatus { published, draft, pending_review }
    @Enumerated(EnumType.STRING)
    private GuideStatus status;

    @Column(name = "keywords")
    private String keywords;

    private String sourceUrl;
    private String sourceName;
}