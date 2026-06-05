package com.collaborative.whiteboard.domain.entity.enums;

/**
 * PUBLIC boards are joinable by any authenticated user (optionally read-only for non-members).
 * PRIVATE boards require membership or a valid invite token.
 */
public enum BoardVisibility {
    PUBLIC,
    PRIVATE
}
