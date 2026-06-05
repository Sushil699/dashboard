package com.collaborative.whiteboard.controller;

import com.collaborative.whiteboard.dto.admin.AdminStatsResponse;
import com.collaborative.whiteboard.dto.admin.AdminUserRowDto;
import com.collaborative.whiteboard.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.stats();
    }

    @GetMapping("/users")
    public Page<AdminUserRowDto> users(@PageableDefault(size = 20) Pageable pageable) {
        return adminService.listUsers(pageable);
    }
}
