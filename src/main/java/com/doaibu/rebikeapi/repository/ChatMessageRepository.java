package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {

    @Query("SELECT c FROM ChatMessage c WHERE (c.sender.id = :user1 AND c.recipient.id = :user2) OR (c.sender.id = :user2 AND c.recipient.id = :user1)")
    List<ChatMessage> findChatBetweenUsers(@Param("user1") String user1, @Param("user2") String user2);

    @Query("SELECT m FROM ChatMessage m WHERE m.sender.id = :userId OR m.recipient.id = :userId")
    List<ChatMessage> findAllMessagesByUser(@Param("userId") String userId);
}