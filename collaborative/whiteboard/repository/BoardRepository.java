package com.collaborative.whiteboard.repository;

import com.collaborative.whiteboard.domain.entity.Board;
import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {

    List<Board> findByOwner_IdOrderByUpdatedAtDesc(Long ownerId);

    List<Board> findByVisibilityOrderByUpdatedAtDesc(BoardVisibility visibility);

    Optional<Board> findByInviteToken(String inviteToken);

    long countByVisibility(BoardVisibility visibility);
}
