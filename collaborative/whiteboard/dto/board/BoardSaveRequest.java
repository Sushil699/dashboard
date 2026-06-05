package com.collaborative.whiteboard.dto.board;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Persists the full whiteboard document. {expectedVersion} enables optimistic locking:
 * if the board's version in DB differs, the service returns 409 so the client can merge/reload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardSaveRequest {

    /** JSON array of canvas elements (shapes, text, paths, images, stickies). */
    @NotNull
    private String elementsJson;

    /** Last known {@link com.collaborative.whiteboard.domain.entity.Board#getVersion()} from the client. */
    @NotNull
    private Long expectedVersion;
}
