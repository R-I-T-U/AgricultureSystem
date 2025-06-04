package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.Reaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReactionRepo extends JpaRepository<Reaction, Long> {
    @Query("SELECT r.reactionType, COUNT(r) FROM Reaction r WHERE r.topic.id = :topicId GROUP BY r.reactionType")
    List<Object[]> countReactionsByTypeForTopic(@Param("topicId") Long topicId);

    @Query("SELECT r.reactionType, COUNT(r) FROM Reaction r WHERE r.reply.id = :replyId GROUP BY r.reactionType")
    List<Object[]> countReactionsByTypeForReply(@Param("replyId") Long replyId);

}
