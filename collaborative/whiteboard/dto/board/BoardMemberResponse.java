package com.collaborative.whiteboard.dto.board;

import com.collaborative.whiteboard.domain.entity.enums.BoardMemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardMemberResponse {

    private Long userId;
    private String username;
    private BoardMemberRole role;
    private Instant joinedAt;
}
