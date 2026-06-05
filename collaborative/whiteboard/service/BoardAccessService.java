package com.collaborative.whiteboard.service;

import com.collaborative.whiteboard.domain.entity.Board;
import com.collaborative.whiteboard.domain.entity.enums.BoardMemberRole;
import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import com.collaborative.whiteboard.repository.BoardMemberRepository;
import com.collaborative.whiteboard.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shared rule: public boards are open to any authenticated user; private boards need owner or membership.
 */
@Service
@RequiredArgsConstructor
public class BoardAccessService {

    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;

    @Transactional(readOnly = true)
    public boolean canAccess(Long userId, Long boardId) {
        Board board = boardRepository.findById(boardId).orElse(null);
        if (board == null) {
            return false;
        }
        if (board.getVisibility() == BoardVisibility.PUBLIC) {
            return true;
        }
        if (board.getOwner().getId().equals(userId)) {
            return true;
        }
        return boardMemberRepository.existsByBoard_IdAndUser_Id(boardId, userId);
    }

    /**
     * Public boards allow read without membership; editing requires owner or member with EDITOR/OWNER.
     */
    @Transactional(readOnly = true)
    public boolean canEdit(Long userId, Long boardId) {
        Board board = boardRepository.findById(boardId).orElse(null);
        if (board == null) {
            return false;
        }
        if (board.getOwner().getId().equals(userId)) {
            return true;
        }
        return boardMemberRepository.findByBoard_IdAndUser_Id(boardId, userId)
                .map(m -> m.getRole() == BoardMemberRole.OWNER || m.getRole() == BoardMemberRole.EDITOR)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Board requireBoard(Long boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("Board not found: " + boardId));
    }
}
