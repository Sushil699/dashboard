package com.collaborative.whiteboard.dto.websocket;

/**
 * Discriminator for STOMP payloads so one destination can carry multiple real-time event kinds.
 * Client and server should agree on the JSON shape per type.
 */
public enum WsMessageType {
    /** Add/update/remove a single element or batch (payload: {link DrawOperationPayload}). */
    DRAW,
    /** Cursor position + username for presence (payload: {link CursorPayload}). */
    CURSOR,
    /** In-board chat line (payload: {@link ChatWsPayload}). */
    CHAT,
    /** Undo/redo broadcast; client applies local stack or reconciles (payload: {@link UndoRedoPayload}). */
    UNDO_REDO,
    /** Optional full or partial state sync (payload: {@link BoardSyncPayload}). */
    SYNC,
    /** User joined/left board room (payload: {@link PresencePayload}). */
    PRESENCE
}
