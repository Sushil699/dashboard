package com.collaborative.whiteboard.domain.entity.enums;

/**
 * Application-wide role stored on {@link com.collaborative.whiteboard.domain.entity.User}.
 * ADMIN can access the admin dashboard; USER is a standard collaborator.
 */
public enum UserRole {
    USER,
    ADMIN
}
