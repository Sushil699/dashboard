package com.collaborative.whiteboard.service;

import com.collaborative.whiteboard.domain.entity.Board;
import com.collaborative.whiteboard.domain.entity.ChatMessage;
import com.collaborative.whiteboard.domain.entity.User;
import com.collaborative.whiteboard.dto.chat.ChatMessageRequest;
import com.collaborative.whiteboard.dto.chat.ChatMessageResponse;
import com.collaborative.whiteboard.dto.websocket.ChatWsPayload;
import com.collaborative.whiteboard.dto.websocket.WhiteboardWsMessage;
import com.collaborative.whiteboard.dto.websocket.WsMessageType;
import com.collaborative.whiteboard.exception.ForbiddenException;
import com.collaborative.whiteboard.exception.NotFoundException;
import com.collaborative.whiteboard.repository.BoardRepository;
import com.collaborative.whiteboard.repository.ChatMessageRepository;
import com.collaborative.whiteboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final BoardAccessService boardAccessService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> list(Long boardId, Long viewerId, Pageable pageable) {
        if (!boardAccessService.canAccess(viewerId, boardId)) {
            throw new ForbiddenException("No access to this board");
        }
        return chatMessageRepository.findByBoard_IdOrderByCreatedAtAsc(boardId, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public ChatMessageResponse post(Long boardId, Long authorId, ChatMessageRequest request) {
        if (!boardAccessService.canAccess(authorId, boardId)) {
            throw new ForbiddenException("No access to this board");
        }
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        User author = userRepository.findById(authorId).orElseThrow(() -> new NotFoundException("User not found"));
        ChatMessage msg = ChatMessage.builder()
                .board(board)
                .author(author)
                .content(request.getContent().trim())
                .build();
        msg = chatMessageRepository.save(msg);

        ChatMessageResponse dto = toResponse(msg);
        WhiteboardWsMessage ws = WhiteboardWsMessage.builder()
                .type(WsMessageType.CHAT)
                .boardId(boardId)
                .senderUserId(authorId)
                .senderUsername(author.getUsername())
                .serverTimestamp(Instant.now().toString())
                .payload(ChatWsPayload.builder()
                        .content(dto.getContent())
                        .messageId(dto.getId())
                        .build())
                .build();
        messagingTemplate.convertAndSend("/topic/board." + boardId, ws);
        return dto;
    }

    private ChatMessageResponse toResponse(ChatMessage m) {
        return ChatMessageResponse.builder()
                .id(m.getId())
                .boardId(m.getBoard().getId())
                .authorId(m.getAuthor().getId())
                .authorUsername(m.getAuthor().getUsername())
                .content(m.getContent())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
