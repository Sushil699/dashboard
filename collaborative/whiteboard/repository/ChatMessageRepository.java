package com.collaborative.whiteboard.repository;

import com.collaborative.whiteboard.domain.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findByBoard_IdOrderByCreatedAtAsc(Long boardId, Pageable pageable);

    void deleteByBoard_Id(Long boardId);
}
