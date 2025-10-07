package com.vienphan.chat_web.repository;

import com.vienphan.chat_web.entity.Message;
import com.vienphan.chat_web.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    @Query("SELECT m FROM Message m WHERE " +
           "(m.sender = :user1 AND m.receiver = :user2) OR " +
           "(m.sender = :user2 AND m.receiver = :user1) " +
           "ORDER BY m.createdAt ASC")
    List<Message> findConversationBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    @Query("SELECT m FROM Message m WHERE " +
           "(m.sender = :sender AND m.receiver = :receiver) OR " +
           "(m.sender = :receiver AND m.receiver = :sender) " +
           "ORDER BY m.createdAt DESC")
    List<Message> findRecentMessagesBetweenUsers(@Param("sender") User sender, @Param("receiver") User receiver);
    
    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver = :receiver AND m.isRead = false")
    Long countUnreadMessages(@Param("receiver") User receiver);
    
    @Query("SELECT m FROM Message m WHERE m.receiver = :receiver AND m.isRead = false")
    List<Message> findUnreadMessages(@Param("receiver") User receiver);
}
