package com.collaborative.whiteboard.controller;

import com.collaborative.whiteboard.domain.entity.Board;
import com.collaborative.whiteboard.dto.board.BoardResponse;
import com.collaborative.whiteboard.dto.board.BoardSaveRequest;
import com.collaborative.whiteboard.dto.board.ImageUploadResponse;
import com.collaborative.whiteboard.security.SecurityUtils;
import com.collaborative.whiteboard.service.ActiveUserService;
import com.collaborative.whiteboard.service.BoardExportService;
import com.collaborative.whiteboard.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Canvas persistence, uploads, exports, and presence — everything tied to live whiteboard sessions.
 */
@RestController
@RequestMapping("/api/whiteboard/boards/{boardId}")
@RequiredArgsConstructor
public class WhiteboardController {

    private final BoardService boardService;
    private final BoardExportService boardExportService;
    private final ActiveUserService activeUserService;

    @PutMapping("/canvas")
    public BoardResponse saveCanvas(
            @PathVariable Long boardId,
            @Valid @RequestBody BoardSaveRequest request
    ) {
        return boardService.saveCanvas(boardId, SecurityUtils.requireCurrentUser().getId(), request);
    }

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageUploadResponse uploadImage(
            @PathVariable Long boardId,
            @RequestPart("file") MultipartFile file
    ) throws IOException {
        return boardService.uploadImage(boardId, SecurityUtils.requireCurrentUser().getId(), file);
    }

    @GetMapping("/exports/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long boardId) throws IOException {
        Board board = boardService.requireExportable(boardId, SecurityUtils.requireCurrentUser().getId());
        byte[] bytes = boardExportService.exportPdf(board);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"board-" + boardId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/exports/png")
    public ResponseEntity<byte[]> exportPng(@PathVariable Long boardId) throws IOException {
        Board board = boardService.requireExportable(boardId, SecurityUtils.requireCurrentUser().getId());
        byte[] bytes = boardExportService.exportPng(board);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"board-" + boardId + ".png\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(bytes);
    }

    @PostMapping("/presence")
    public void heartbeat(@PathVariable Long boardId) {
        var u = SecurityUtils.requireCurrentUser();
        activeUserService.heartbeat(boardId, u.getId(), u.getDisplayUsername());
    }

    @GetMapping("/presence")
    public Map<String, String> presence(@PathVariable Long boardId) {
        boardService.requireExportable(boardId, SecurityUtils.requireCurrentUser().getId());
        return activeUserService.activeUsers(boardId);
    }
}
