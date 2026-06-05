package com.collaborative.whiteboard.service;

import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import com.collaborative.whiteboard.dto.admin.AdminStatsResponse;
import com.collaborative.whiteboard.dto.admin.AdminUserRowDto;
import com.collaborative.whiteboard.repository.BoardRepository;
import com.collaborative.whiteboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final BoardRepository boardRepository;

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        return AdminStatsResponse.builder()
                .totalUsers(userRepository.count())
                .totalBoards(boardRepository.count())
                .publicBoards(boardRepository.countByVisibility(BoardVisibility.PUBLIC))
                .privateBoards(boardRepository.countByVisibility(BoardVisibility.PRIVATE))
                .build();
    }

    @Transactional(readOnly = true)
    public Page<AdminUserRowDto> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(u -> AdminUserRowDto.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .username(u.getUsername())
                        .role(u.getRole())
                        .createdAt(u.getCreatedAt())
                        .build());
    }
}
