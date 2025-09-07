package com.leif.controller;

import com.leif.dto.CommentDTO;
import com.leif.entity.Comment;
import com.leif.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/comments")
@Tag(name = "评论", description = "评论管理相关接口")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {
    private final CommentService commentService;

    @Autowired
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // GET /api/v1/comments - 获取所有评论
    @GetMapping
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取评论列表", description = "获取所有评论信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取评论列表",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentDTO[].class))}),
            @ApiResponse(responseCode = "401", description = "未认证")
    })
    public ResponseEntity<List<CommentDTO>> getAllComments() {
        List<CommentDTO> comments = commentService.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(comments);
    }

    // GET /api/v1/comments/{id} - 根据ID获取评论
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取评论详情", description = "根据评论ID获取评论详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取评论信息",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentDTO.class))}),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "评论不存在")
    })
    public ResponseEntity<CommentDTO> getCommentById(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        Comment comment = commentService.findById(id);
        return ResponseEntity.ok(convertToDTO(comment));
    }

    // GET /api/v1/comments/post/{postId} - 获取指定文章的所有评论
    @GetMapping("/post/{postId}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取指定文章的评论列表", description = "根据文章ID获取该文章的所有评论")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取评论列表",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentDTO[].class))}),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "文章不存在")
    })
    public ResponseEntity<List<CommentDTO>> getCommentsByPostId(
            @Parameter(description = "文章ID") @PathVariable Long postId) {
        List<CommentDTO> comments = commentService.findByPostId(postId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(comments);
    }

    // GET /api/v1/comments/user/{userId} - 获取指定用户的所有评论
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取指定用户的评论列表", description = "根据用户ID获取该用户的所有评论")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取评论列表",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentDTO[].class))}),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<List<CommentDTO>> getCommentsByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<CommentDTO> comments = commentService.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(comments);
    }

    // POST /api/v1/comments?postId={postId}&userId={userId} - 创建新评论
    @PostMapping
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能创建评论
    @Operation(summary = "创建评论", description = "创建新评论")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "评论创建成功",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentDTO.class))}),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "未认证")
    })
    public ResponseEntity<CommentDTO> createComment(@Valid @RequestBody CommentDTO commentDTO,
                                                   @Parameter(description = "文章ID") @RequestParam Long postId,
                                                   @Parameter(description = "用户ID") @RequestParam Long userId) {
        Comment comment = convertToEntity(commentDTO);
        Comment savedComment = commentService.save(comment, postId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedComment));
    }

    // PUT /api/v1/comments/{id} - 更新评论
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能更新评论
    @Operation(summary = "更新评论信息", description = "根据评论ID更新评论信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "评论更新成功",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentDTO.class))}),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "评论不存在")
    })
    public ResponseEntity<CommentDTO> updateComment(
            @Parameter(description = "评论ID") @PathVariable Long id,
            @Valid @RequestBody CommentDTO commentDTO) {
        Comment comment = convertToEntity(commentDTO);
        Comment updatedComment = commentService.update(id, comment);
        return ResponseEntity.ok(convertToDTO(updatedComment));
    }

    // DELETE /api/v1/comments/{id} - 删除评论
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能删除评论
    @Operation(summary = "删除评论", description = "根据评论ID删除评论")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "评论删除成功"),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "评论不存在")
    })
    public ResponseEntity<Void> deleteComment(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private CommentDTO convertToDTO(Comment comment) {
        CommentDTO commentDTO = new CommentDTO();
        commentDTO.setId(comment.getId());
        commentDTO.setContent(comment.getContent());
        commentDTO.setCreatedAt(comment.getCreatedAt());
        
        if (comment.getPost() != null) {
            commentDTO.setPostId(comment.getPost().getId());
        }
        
        if (comment.getUser() != null) {
            commentDTO.setUserId(comment.getUser().getId());
            commentDTO.setUsername(comment.getUser().getUsername());
        }
        
        return commentDTO;
    }

    private Comment convertToEntity(CommentDTO commentDTO) {
        Comment comment = new Comment();
        comment.setId(commentDTO.getId());
        comment.setContent(commentDTO.getContent());
        return comment;
    }
}