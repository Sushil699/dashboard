package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatWsPayload {

    private String content;
    /** Set by server when persisting; optional on send. */
    private Long messageId;
}
