package com.collaborative.whiteboard.dto.board;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Join a private board: supply { inviteToken} from the invite link.
 * Public boards may ignore this field.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JoinBoardRequest {

    @Size(max = 64)
    private String inviteToken;
}
