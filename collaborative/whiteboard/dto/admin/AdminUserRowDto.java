package com.collaborative.whiteboard.dto.admin;

import com.collaborative.whiteboard.domain.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserRowDto {

    private Long id;
    private String email;
    private String username;
    private UserRole role;
    private Instant createdAt;
}
