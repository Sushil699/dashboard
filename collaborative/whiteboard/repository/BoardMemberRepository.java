package com.collaborative.whiteboard.repository;

import com.collaborative.whiteboard.domain.entity.BoardMember;
import com.collaborative.whiteboard.domain.entity.BoardMemberId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoardMemberRepository extends JpaRepository<BoardMember, BoardMemberId> {

    boolean existsByBoard_IdAndUser_Id(Long boardId, Long userId);

    Optional<BoardMember> findByBoard_IdAndUser_Id(Long boardId, Long userId);

    List<BoardMember> findByBoard_Id(Long boardId);

    void deleteByBoard_Id(Long boardId);
}
