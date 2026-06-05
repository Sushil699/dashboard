package com.collaborative.whiteboard.websocket;

import com.collaborative.whiteboard.dto.websocket.ClientWhiteboardMessage;
import com.collaborative.whiteboard.dto.websocket.WhiteboardWsMessage;
import com.collaborative.whiteboard.dto.websocket.WsMessageType;
import com.collaborative.whiteboard.security.AccountPrincipal;
import com.collaborative.whiteboard.service.BoardAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;

/**
 * Relays authenticated, board-authorized messages to all subscribers of { /topic/board.{boardId}}.
 * Chat persistence and export are handled via REST services; this path is real-time fan-out only.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WhiteboardStompController {

    private final SimpMessagingTemplate messagingTemplate;
    private final BoardAccessService boardAccessService;

    @MessageMapping("/board/{boardId}/action")
    public void handleBoardAction(
            @DestinationVariable Long boardId,
            @Payload ClientWhiteboardMessage body,
            Principal principal
    ) {
        if (body == null || body.getType() == null) {
            return;
        }
        AccountPrincipal user = unwrap(principal);
        if (!boardAccessService.canAccess(user.getId(), boardId)) {
            log.warn("Denied WS action user={} board={}", user.getId(), boardId);
            return;
        }
        if (requiresEdit(body.getType()) && !boardAccessService.canEdit(user.getId(), boardId)) {
            log.warn("Denied WS edit user={} board={} type={}", user.getId(), boardId, body.getType());
            return;
        }

        WhiteboardWsMessage outbound = WhiteboardWsMessage.builder()
                .type(body.getType())
                .boardId(boardId)
                .senderUserId(user.getId())
                .senderUsername(user.getDisplayUsername())
                .serverTimestamp(Instant.now().toString())
                .payload(body.getPayload())
                .build();

        messagingTemplate.convertAndSend("/topic/board." + boardId, outbound);

        // Optional: echo SYNC / heavy payloads only to sender via /user/queue/... if needed later.
    }

    /**
     * Clients subscribe to {@code /topic/board.{boardId}} after CONNECT (with JWT).
     * Send cursor updates via the same destination with {@code type: CURSOR}.
     */
    private static boolean requiresEdit(WsMessageType type) {
        return type == WsMessageType.DRAW || type == WsMessageType.UNDO_REDO || type == WsMessageType.SYNC;
    }

    private static AccountPrincipal unwrap(Principal principal) {
        if (principal instanceof AccountPrincipal ap) {
            return ap;
        }
        if (principal instanceof org.springframework.security.authentication.UsernamePasswordAuthenticationToken token
                && token.getPrincipal() instanceof AccountPrincipal ap) {
            return ap;
        }
        throw new IllegalStateException("Unexpected principal type: " + principal);
    }
}
