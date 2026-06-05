package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Example shape for DRAW messages. Clients can extend fields (stroke, fill, points[], src for images).
 * action: UPSERT | DELETE | BATCH
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DrawOperationPayload {

    private String action;
    /** Client-generated element id for idempotent updates. */
    private String elementId;
    /** Element type: RECTANGLE, CIRCLE, LINE, ARROW, TEXT, FREEHAND, STICKY, IMAGE, ... */
    private String elementType;
    /** Arbitrary geometry/style JSON as a string or map from client. */
    private Object data;
}
