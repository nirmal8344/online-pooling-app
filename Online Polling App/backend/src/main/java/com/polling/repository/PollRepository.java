package com.polling.repository;

import com.polling.entity.Poll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PollRepository extends JpaRepository<Poll, Long> {
    
    List<Poll> findByIsActiveTrueOrderByCreatedAtDesc();
    
    List<Poll> findByOwnerOrderByCreatedAtDesc(String owner);
    
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND p.closesAt > :now ORDER BY p.createdAt DESC")
    List<Poll> findActivePollsNotClosed(@Param("now") LocalDateTime now);
    
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND p.closesAt <= :now ORDER BY p.createdAt DESC")
    List<Poll> findActivePollsClosed(@Param("now") LocalDateTime now);
}
