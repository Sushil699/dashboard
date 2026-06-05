package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Full document or version bump after save. Use sparingly on large boards; prefer DRAW deltas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardSyncPayload {

    private String elementsJson;
    private Long version;
    private String reason;
}
