package com.collaborative.whiteboard.dto.board;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Public (unauthenticated) preview so invite links can show a title before login. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvitePreviewResponse {

    private Long boardId;
    private String title;
}
