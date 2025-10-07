package com.vienphan.chat_web.repository;

import com.vienphan.chat_web.entity.ChatRoom;
import com.vienphan.chat_web.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    
    @Query("SELECT cr FROM ChatRoom cr JOIN cr.participants p WHERE p = :user")
    List<ChatRoom> findByParticipant(@Param("user") User user);
    
    @Query("SELECT cr FROM ChatRoom cr WHERE cr.roomType = 'PRIVATE' AND " +
           "EXISTS (SELECT 1 FROM cr.participants p1 WHERE p1 = :user1) AND " +
           "EXISTS (SELECT 1 FROM cr.participants p2 WHERE p2 = :user2) AND " +
           "SIZE(cr.participants) = 2")
    Optional<ChatRoom> findPrivateChatRoomBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    @Query("SELECT cr FROM ChatRoom cr WHERE cr.roomType = 'AI_CHAT' AND " +
           "EXISTS (SELECT 1 FROM cr.participants p WHERE p = :user)")
    Optional<ChatRoom> findAiChatRoomForUser(@Param("user") User user);
}
