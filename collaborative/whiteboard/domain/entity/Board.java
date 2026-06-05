package com.collaborative.whiteboard.domain.entity;

import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A collaborative canvas room. {link #elementsJson} holds the dynamic whiteboard document
 * (shapes, text, strokes, sticky notes, image refs) as a single JSON payload for simple load/save.
 * Optimistic concurrency uses {link #version} when updating from the API.
 */
@Entity
@Table(name = "boards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private BoardVisibility visibility = BoardVisibility.PRIVATE;

    /**
     * Opaque token for invite URLs (private boards). Regenerated when the owner rotates the link.
     */
    @Column(nullable = false, unique = true, length = 64)
    private String inviteToken;

    /**
     * Full board state as JSON (array of element objects). Large payload — LONGTEXT on MySQL.
     */
    @Lob
    @Column(name = "elements_json", columnDefinition = "LONGTEXT")
    @Builder.Default
    private String elementsJson = "[]";

    /** Increments on each successful persisted update (used for save conflicts). */
    @Column(nullable = false)
    @Builder.Default
    private Long version = 0L;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "board")
    @Builder.Default
    private List<BoardMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "board")
    @Builder.Default
    private List<ChatMessage> chatMessages = new ArrayList<>();

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (inviteToken == null || inviteToken.isBlank()) {
            inviteToken = UUID.randomUUID().toString().replace("-", "");
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
