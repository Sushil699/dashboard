package com.collaborative.whiteboard.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {

    private Long id;
    private Long boardId;
    private Long authorId;
    private String authorUsername;
    private String content;
    private Instant createdAt;
}
