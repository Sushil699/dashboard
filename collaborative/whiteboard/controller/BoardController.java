package com.collaborative.whiteboard.controller;

import com.collaborative.whiteboard.dto.board.AddMemberRequest;
import com.collaborative.whiteboard.dto.board.BoardCreateRequest;
import com.collaborative.whiteboard.dto.board.BoardMemberResponse;
import com.collaborative.whiteboard.dto.board.BoardResponse;
import com.collaborative.whiteboard.dto.board.BoardSummaryResponse;
import com.collaborative.whiteboard.dto.board.BoardUpdateRequest;
import com.collaborative.whiteboard.dto.board.InvitePreviewResponse;
import com.collaborative.whiteboard.dto.board.JoinBoardRequest;
import com.collaborative.whiteboard.security.SecurityUtils;
import com.collaborative.whiteboard.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    /** Public: landing page for invite links before login. */
    @GetMapping("/invite/{inviteToken}")
    public InvitePreviewResponse invitePreview(@PathVariable String inviteToken) {
        return boardService.previewInvite(inviteToken);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoardResponse create(@Valid @RequestBody BoardCreateRequest request) {
        return boardService.create(SecurityUtils.requireCurrentUser().getId(), request);
    }

    @GetMapping("/mine")
    public List<BoardSummaryResponse> myBoards() {
        return boardService.listMine(SecurityUtils.requireCurrentUser().getId());
    }

    /** Avoids conflict with { /{boardId}} where segment would be parsed as a Long. */
    @GetMapping("/feed/public")
    public List<BoardSummaryResponse> publicBoards() {
        return boardService.listPublic();
    }

    @GetMapping("/{boardId}")
    public BoardResponse get(@PathVariable Long boardId) {
        return boardService.getBoard(boardId, SecurityUtils.requireCurrentUser().getId());
    }

    @PatchMapping("/{boardId}")
    public BoardResponse patch(@PathVariable Long boardId, @RequestBody BoardUpdateRequest request) {
        return boardService.updateMetadata(boardId, SecurityUtils.requireCurrentUser().getId(), request);
    }

    @DeleteMapping("/{boardId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long boardId) {
        boardService.deleteBoard(boardId, SecurityUtils.requireCurrentUser().getId());
    }

    @PostMapping("/{boardId}/join")
    public BoardResponse join(@PathVariable Long boardId, @RequestBody(required = false) JoinBoardRequest request) {
        if (request == null) {
            request = new JoinBoardRequest();
        }
        return boardService.joinBoard(boardId, SecurityUtils.requireCurrentUser().getId(), request);
    }

    @GetMapping("/{boardId}/members")
    public List<BoardMemberResponse> members(@PathVariable Long boardId) {
        return boardService.listMembers(boardId, SecurityUtils.requireCurrentUser().getId());
    }

    @PostMapping("/{boardId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public BoardMemberResponse addMember(@PathVariable Long boardId, @Valid @RequestBody AddMemberRequest request) {
        return boardService.addMember(boardId, SecurityUtils.requireCurrentUser().getId(), request);
    }

    @PostMapping("/{boardId}/invite/rotate")
    public Map<String, String> rotateInvite(@PathVariable Long boardId) {
        String token = boardService.rotateInvite(boardId, SecurityUtils.requireCurrentUser().getId());
        return Map.of("inviteToken", token);
    }
}
