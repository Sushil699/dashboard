package com.collaborative.whiteboard.controller;

import com.collaborative.whiteboard.dto.chat.ChatMessageRequest;
import com.collaborative.whiteboard.dto.chat.ChatMessageResponse;
import com.collaborative.whiteboard.security.SecurityUtils;
import com.collaborative.whiteboard.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boards/{boardId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public Page<ChatMessageResponse> list(
            @PathVariable Long boardId,
            @PageableDefault(size = 50) Pageable pageable
    ) {
        return chatService.list(boardId, SecurityUtils.requireCurrentUser().getId(), pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessageResponse post(
            @PathVariable Long boardId,
            @Valid @RequestBody ChatMessageRequest request
    ) {
        return chatService.post(boardId, SecurityUtils.requireCurrentUser().getId(), request);
    }
}
