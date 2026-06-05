package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresencePayload {

    /** JOINED or LEFT */
    private String event;
    private Long userId;
    private String username;
}
