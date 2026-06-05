package com.collaborative.whiteboard.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Returned after login/register. Client sends {accessToken} as { Authorization: Bearer} and
 * optionally as STOMP/WebSocket connect header or query param per server config.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private long expiresInMs;
    private UserSummaryDto user;
}
