package com.collaborative.whiteboard.service;

import com.collaborative.whiteboard.config.AppProperties;
import com.collaborative.whiteboard.domain.entity.Board;
import com.collaborative.whiteboard.domain.entity.BoardMember;
import com.collaborative.whiteboard.domain.entity.BoardMemberId;
import com.collaborative.whiteboard.domain.entity.User;
import com.collaborative.whiteboard.domain.entity.enums.BoardMemberRole;
import com.collaborative.whiteboard.domain.entity.enums.BoardVisibility;
import com.collaborative.whiteboard.dto.auth.UserSummaryDto;
import com.collaborative.whiteboard.dto.board.AddMemberRequest;
import com.collaborative.whiteboard.dto.board.BoardCreateRequest;
import com.collaborative.whiteboard.dto.board.BoardMemberResponse;
import com.collaborative.whiteboard.dto.board.BoardResponse;
import com.collaborative.whiteboard.dto.board.BoardSaveRequest;
import com.collaborative.whiteboard.dto.board.BoardSummaryResponse;
import com.collaborative.whiteboard.dto.board.BoardUpdateRequest;
import com.collaborative.whiteboard.dto.board.ImageUploadResponse;
import com.collaborative.whiteboard.dto.board.InvitePreviewResponse;
import com.collaborative.whiteboard.dto.board.JoinBoardRequest;
import com.collaborative.whiteboard.exception.BadRequestException;
import com.collaborative.whiteboard.exception.ConflictException;
import com.collaborative.whiteboard.exception.ForbiddenException;
import com.collaborative.whiteboard.exception.NotFoundException;
import com.collaborative.whiteboard.repository.BoardMemberRepository;
import com.collaborative.whiteboard.repository.BoardRepository;
import com.collaborative.whiteboard.repository.ChatMessageRepository;
import com.collaborative.whiteboard.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final BoardAccessService boardAccessService;
    private final AppProperties appProperties;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public InvitePreviewResponse previewInvite(String inviteToken) {
        Board board = boardRepository.findByInviteToken(inviteToken)
                .orElseThrow(() -> new NotFoundException("Invalid invite"));
        return InvitePreviewResponse.builder()
                .boardId(board.getId())
                .title(board.getTitle())
                .build();
    }

    @Transactional
    public BoardResponse create(Long ownerId, BoardCreateRequest request) {
        User owner = userRepository.findById(ownerId).orElseThrow(() -> new NotFoundException("User not found"));
        Board board = Board.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription() == null ? null : request.getDescription().trim())
                .visibility(request.getVisibility())
                .owner(owner)
                .build();
        board = boardRepository.save(board);
        BoardMember ownerRow = BoardMember.builder()
                .id(new BoardMemberId(board.getId(), owner.getId()))
                .board(board)
                .user(owner)
                .role(BoardMemberRole.OWNER)
                .build();
        boardMemberRepository.save(ownerRow);
        return toBoardResponse(board, ownerId);
    }

    @Transactional(readOnly = true)
    public BoardResponse getBoard(Long boardId, Long viewerId) {
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        if (!boardAccessService.canAccess(viewerId, boardId)) {
            throw new ForbiddenException("No access to this board");
        }
        return toBoardResponse(board, viewerId);
    }

    @Transactional(readOnly = true)
    public List<BoardSummaryResponse> listMine(Long userId) {
        return boardRepository.findByOwner_IdOrderByUpdatedAtDesc(userId).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BoardSummaryResponse> listPublic() {
        return boardRepository.findByVisibilityOrderByUpdatedAtDesc(BoardVisibility.PUBLIC).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional
    public BoardResponse updateMetadata(Long boardId, Long userId, BoardUpdateRequest request) {
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        if (!board.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Only the owner can update board settings");
        }
        if (request.getTitle() != null) {
            board.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            board.setDescription(request.getDescription().trim());
        }
        if (request.getVisibility() != null) {
            board.setVisibility(request.getVisibility());
        }
        return toBoardResponse(boardRepository.save(board), userId);
    }

    @Transactional
    public BoardResponse saveCanvas(Long boardId, Long userId, BoardSaveRequest request) {
        if (!boardAccessService.canEdit(userId, boardId)) {
            throw new ForbiddenException("You cannot edit this board");
        }
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        validateElementsJson(request.getElementsJson());
        if (!board.getVersion().equals(request.getExpectedVersion())) {
            throw new ConflictException("Board was modified by someone else; reload and try again");
        }
        board.setElementsJson(request.getElementsJson());
        board.setVersion(board.getVersion() + 1);
        return toBoardResponse(boardRepository.save(board), userId);
    }

    @Transactional
    public void deleteBoard(Long boardId, Long userId) {
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        if (!board.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Only the owner can delete the board");
        }
        chatMessageRepository.deleteByBoard_Id(boardId);
        boardMemberRepository.deleteByBoard_Id(boardId);
        boardRepository.delete(board);
    }

    @Transactional
    public BoardResponse joinBoard(Long boardId, Long userId, JoinBoardRequest request) {
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        if (board.getVisibility() == BoardVisibility.PRIVATE) {
            if (request.getInviteToken() == null
                    || !request.getInviteToken().equals(board.getInviteToken())) {
                throw new ForbiddenException("Valid invite token required for this private board");
            }
        }

        if (board.getOwner().getId().equals(userId)) {
            return toBoardResponse(board, userId);
        }

        if (boardMemberRepository.existsByBoard_IdAndUser_Id(boardId, userId)) {
            return toBoardResponse(board, userId);
        }

        BoardMember m = BoardMember.builder()
                .id(new BoardMemberId(board.getId(), user.getId()))
                .board(board)
                .user(user)
                .role(BoardMemberRole.EDITOR)
                .build();
        boardMemberRepository.save(m);
        return toBoardResponse(board, userId);
    }

    @Transactional
    public String rotateInvite(Long boardId, Long userId) {
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        if (!board.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Only the owner can rotate the invite link");
        }
        board.setInviteToken(UUID.randomUUID().toString().replace("-", ""));
        boardRepository.save(board);
        return board.getInviteToken();
    }

    @Transactional(readOnly = true)
    public List<BoardMemberResponse> listMembers(Long boardId, Long viewerId) {
        if (!boardAccessService.canAccess(viewerId, boardId)) {
            throw new ForbiddenException("No access to this board");
        }
        return boardMemberRepository.findByBoard_Id(boardId).stream()
                .map(m -> BoardMemberResponse.builder()
                        .userId(m.getUser().getId())
                        .username(m.getUser().getUsername())
                        .role(m.getRole())
                        .joinedAt(m.getJoinedAt())
                        .build())
                .toList();
    }

    @Transactional
    public BoardMemberResponse addMember(Long boardId, Long ownerId, AddMemberRequest request) {
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
        if (!board.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Only the owner can add members");
        }
        User target = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (boardMemberRepository.existsByBoard_IdAndUser_Id(boardId, target.getId())) {
            throw new BadRequestException("User is already a member");
        }
        BoardMember m = BoardMember.builder()
                .id(new BoardMemberId(board.getId(), target.getId()))
                .board(board)
                .user(target)
                .role(request.getRole())
                .build();
        boardMemberRepository.save(m);
        return BoardMemberResponse.builder()
                .userId(target.getId())
                .username(target.getUsername())
                .role(m.getRole())
                .joinedAt(m.getJoinedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public Board requireExportable(Long boardId, Long userId) {
        if (!boardAccessService.canAccess(userId, boardId)) {
            throw new ForbiddenException("No access to this board");
        }
        return boardRepository.findById(boardId).orElseThrow(() -> new NotFoundException("Board not found"));
    }

    public ImageUploadResponse uploadImage(Long boardId, Long userId, MultipartFile file) throws IOException {
        if (!boardAccessService.canEdit(userId, boardId)) {
            throw new ForbiddenException("You cannot upload to this board");
        }
        if (!boardRepository.existsById(boardId)) {
            throw new NotFoundException("Board not found");
        }
        String stored = fileStorageService.storeImage(file);
        String url = "/api/files/" + stored;
        return ImageUploadResponse.builder()
                .url(url)
                .originalFilename(file.getOriginalFilename())
                .sizeBytes(file.getSize())
                .build();
    }

    private void validateElementsJson(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            if (!node.isArray()) {
                throw new BadRequestException("elementsJson must be a JSON array");
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Invalid JSON for elementsJson");
        }
    }

    private BoardSummaryResponse toSummary(Board b) {
        return BoardSummaryResponse.builder()
                .id(b.getId())
                .title(b.getTitle())
                .visibility(b.getVisibility())
                .ownerId(b.getOwner().getId())
                .ownerUsername(b.getOwner().getUsername())
                .version(b.getVersion())
                .updatedAt(b.getUpdatedAt())
                .build();
    }

    private BoardResponse toBoardResponse(Board b, Long viewerId) {
        User owner = b.getOwner();
        UserSummaryDto ownerDto = UserSummaryDto.builder()
                .id(owner.getId())
                .email(owner.getEmail())
                .username(owner.getUsername())
                .role(owner.getRole())
                .build();

        String inviteUrl = null;
        if (b.getVisibility() == BoardVisibility.PRIVATE && viewerId.equals(owner.getId())) {
            String base = appProperties.getInviteBaseUrl().replaceAll("/$", "");
            inviteUrl = base + "/" + b.getInviteToken();
        }

        return BoardResponse.builder()
                .id(b.getId())
                .title(b.getTitle())
                .description(b.getDescription())
                .visibility(b.getVisibility())
                .owner(ownerDto)
                .elementsJson(b.getElementsJson())
                .version(b.getVersion())
                .inviteToken(viewerId.equals(owner.getId()) ? b.getInviteToken() : null)
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .inviteUrl(inviteUrl)
                .build();
    }
}
