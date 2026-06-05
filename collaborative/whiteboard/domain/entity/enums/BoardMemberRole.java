package com.collaborative.whiteboard.domain.entity.enums;

/**
 * Role of a user on a specific board. OWNER matches the board owner (also stored on {@code Board.owner});
 * editors can draw; viewers may be restricted by the client (server still validates membership for private boards).
 */
public enum BoardMemberRole {
    OWNER,
    EDITOR,
    VIEWER
}
