package com.collaborative.whiteboard.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UndoRedoPayload {

    /** UNDO or REDO */
    private String direction;
    /** Optional client op id or snapshot id for CRDT-style merges. */
    private String operationId;
    /** Optional serialized inverse operation or element patch. */
    private Object patch;
}
