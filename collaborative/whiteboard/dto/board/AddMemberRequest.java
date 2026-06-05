package com.collaborative.whiteboard.dto.board;

import com.collaborative.whiteboard.domain.entity.enums.BoardMemberRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Owner adds another user by id (e.g. after internal user search). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddMemberRequest {

    @NotNull
    private Long userId;

    @NotNull
    private BoardMemberRole role;
}
