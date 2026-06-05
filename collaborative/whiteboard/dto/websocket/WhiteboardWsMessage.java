package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic envelope broadcast on {/topic/board.{boardId}}.
 * { boardId} is echoed for clients subscribed to multiple rooms.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhiteboardWsMessage {

    private WsMessageType type;
    private Long boardId;
    private Long senderUserId;
    private String senderUsername;
    /** ISO-8601 timestamp from server when the message is relayed. */
    private String serverTimestamp;
    /** Type-specific JSON (element patch, cursor coords, chat text, etc.). */
    private Object payload;
}
