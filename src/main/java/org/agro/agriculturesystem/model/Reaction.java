package org.agro.agriculturesystem.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@Table(name = "reactions",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "topic_id", "reaction_type"}),
                @UniqueConstraint(columnNames = {"user_id", "reply_id", "reaction_type"})
        })

public class Reaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reaction_type", nullable = false)
    private String reactionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id")
    private ForumTopics topic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_id")
    private ForumReply reply;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();


    @Column(name = "toggle_count", nullable = false)
    private Integer toggleCount = 0;

    @Column(name = "last_toggle_time")
    private LocalDateTime lastToggleTime;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
