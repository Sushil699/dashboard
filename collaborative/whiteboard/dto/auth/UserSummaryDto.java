package com.collaborative.whiteboard.dto.auth;

import com.collaborative.whiteboard.domain.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Safe user projection for JWT responses and WebSocket presence (no password). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {

    private Long id;
    private String email;
    private String username;
    private UserRole role;
}
