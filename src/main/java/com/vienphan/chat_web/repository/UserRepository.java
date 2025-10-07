package com.vienphan.chat_web.repository;

import com.vienphan.chat_web.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE u.onlineStatus = true")
    List<User> findOnlineUsers();
    
    @Query("SELECT u FROM User u WHERE u.username != :username")
    List<User> findAllExceptUser(@Param("username") String username);
    
    @Query("SELECT u FROM User u WHERE u.username = 'ai-bot'")
    Optional<User> findAiBot();
}
