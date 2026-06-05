package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Normalized canvas coordinates (0–1) recommended so different viewports stay consistent. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursorPayload {

    private double x;
    private double y;
    /** Optional viewport metadata for client-side projection. */
    private Double viewportWidth;
    private Double viewportHeight;
}
