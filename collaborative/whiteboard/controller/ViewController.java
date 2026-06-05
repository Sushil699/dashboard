package com.collaborative.whiteboard.controller;

import com.collaborative.whiteboard.dto.board.InvitePreviewResponse;
import com.collaborative.whiteboard.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Serves Thymeleaf templates (the app uses REST + WebSocket for data).
 * All auth happens client-side via JWT stored in localStorage.
 */
@Controller
@RequiredArgsConstructor
public class ViewController {

    private final BoardService boardService;

    @GetMapping({"/", "/login"})
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/whiteboard")
    public String whiteboard() {
        return "whiteboard";
    }

    /**
     * Invite links are public. We resolve token -> boardId using the existing service method
     * (same as GET /api/boards/invite/{inviteToken}), then redirect into the whiteboard page.
     */
    @GetMapping("/invite/{inviteToken}")
    public String invite(@PathVariable String inviteToken) {
        InvitePreviewResponse preview = boardService.previewInvite(inviteToken);
        Long boardId = preview.getBoardId();
        String token = URLEncoder.encode(inviteToken, StandardCharsets.UTF_8);
        return "redirect:/whiteboard?boardId=" + boardId + "&invite=" + token;
    }
}

