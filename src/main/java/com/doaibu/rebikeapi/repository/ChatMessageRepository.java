package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {

    @Query("SELECT cm FROM ChatMessage cm WHERE " +
            "(cm.sender.id = :userA_id AND cm.recipient.id = :userB_id) OR " +
            "(cm.sender.id = :userB_id AND cm.recipient.id = :userA_id) " +
            "ORDER BY cm.timestamp ASC")
    List<ChatMessage> findConversationBetweenUsers(@Param("userA_id") String userA_id,
                                                   @Param("userB_id") String userB_id);
}