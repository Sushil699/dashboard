package com.collaborative.whiteboard.dto.board;

import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** List view without heavy { elementsJson}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardSummaryResponse {

    private Long id;
    private String title;
    private BoardVisibility visibility;
    private Long ownerId;
    private String ownerUsername;
    private Long version;
    private Instant updatedAt;
}
