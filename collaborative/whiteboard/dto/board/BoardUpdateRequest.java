package com.collaborative.whiteboard.dto.board;

import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Partial update for board metadata (not canvas JSON — use { BoardSaveRequest} for elements). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardUpdateRequest {

    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    private BoardVisibility visibility;
}
