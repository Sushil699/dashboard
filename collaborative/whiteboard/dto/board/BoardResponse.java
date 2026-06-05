package com.collaborative.whiteboard.dto.board;

import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import com.collaborative.whiteboard.dto.auth.UserSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardResponse {

    private Long id;
    private String title;
    private String description;
    private BoardVisibility visibility;
    private UserSummaryDto owner;
    private String elementsJson;
    private Long version;
    private String inviteToken;
    private Instant createdAt;
    private Instant updatedAt;
    /** Full invite URL for private boards (owner only in API responses). */
    private String inviteUrl;
}
