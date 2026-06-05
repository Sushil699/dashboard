package com.collaborative.whiteboard.domain.entity;

import com.collaborative.whiteboard.domain.entity.enums.BoardMemberRole;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Links a {link User} to a {link Board} with a role. The board owner should always have
 * a row with {link BoardMemberRole#OWNER} (created when the board is created).
 */
@Entity
@Table(
        name = "board_members",
        indexes = @Index(name = "idx_board_member_user", columnList = "user_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardMember {

    @EmbeddedId
    private BoardMemberId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("boardId")
    @JoinColumn(name = "board_id")
    private Board board;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BoardMemberRole role;

    @Column(nullable = false, updatable = false)
    private Instant joinedAt;

    @PrePersist
    void onCreate() {
        joinedAt = Instant.now();
        // Composite id requires persisted Board and User PKs — save Board first, then add members.
        if (id == null && board != null && user != null
                && board.getId() != null && user.getId() != null) {
            id = new BoardMemberId(board.getId(), user.getId());
        }
    }
}
