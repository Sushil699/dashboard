package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Inbound STOMP body from clients to { /app/board/{boardId}/...}.
 * Same discriminant as { WhiteboardWsMessage} without server-filled sender fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientWhiteboardMessage {

    private WsMessageType type;
    private Object payload;
}
