package org.agro.agriculturesystem.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "guide_categories")
public class GuideCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "category_name", unique = true, nullable = false)
    private String name;

    @Column
    private String description;

    @Column(name = "guides_count")
    private int guidesCount;

    @Column
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "icon_class")
    private String iconClass;

    @Column
    private String slug;
}
