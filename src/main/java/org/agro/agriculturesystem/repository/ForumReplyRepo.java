package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.ForumReply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ForumReplyRepo extends JpaRepository<ForumReply, Integer> {
    List<ForumReply> findByTopicId(Long topicId);
}
