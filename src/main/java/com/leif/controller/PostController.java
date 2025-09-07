package com.leif.controller;

import com.leif.dto.PostDTO;
import com.leif.entity.Post;
import com.leif.service.PostService;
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
@RequestMapping("/api/v1/posts")
@Tag(name = "文章", description = "文章管理相关接口")
@SecurityRequirement(name = "bearerAuth")
public class PostController {
    private final PostService postService;

    @Autowired
    public PostController(PostService postService) {
        this.postService = postService;
    }

    // GET /api/v1/posts - 获取所有文章
    @GetMapping
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取文章列表", description = "获取所有文章信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章列表",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PostDTO[].class))}),
            @ApiResponse(responseCode = "401", description = "未认证")
    })
    public ResponseEntity<List<PostDTO>> getAllPosts() {
        List<PostDTO> posts = postService.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(posts);
    }

    // GET /api/v1/posts/{id} - 根据ID获取文章
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取文章详情", description = "根据文章ID获取文章详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章信息",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PostDTO.class))}),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "文章不存在")
    })
    public ResponseEntity<PostDTO> getPostById(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        Post post = postService.findByIdWithComments(id);
        return ResponseEntity.ok(convertToDTO(post));
    }

    // GET /api/v1/posts/user/{userId} - 获取指定用户的所有文章
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "获取指定用户的文章列表", description = "根据用户ID获取该用户的所有文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章列表",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PostDTO[].class))}),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<List<PostDTO>> getPostsByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<PostDTO> posts = postService.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(posts);
    }

    // GET /api/v1/posts/search?title={title} - 根据标题搜索文章
    @GetMapping("/search")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能访问
    @Operation(summary = "搜索文章", description = "根据标题关键字搜索文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功搜索到文章",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PostDTO[].class))}),
            @ApiResponse(responseCode = "401", description = "未认证")
    })
    public ResponseEntity<List<PostDTO>> searchPosts(
            @Parameter(description = "文章标题关键字") @RequestParam String title) {
        List<PostDTO> posts = postService.findByTitleContaining(title).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(posts);
    }

    // POST /api/v1/posts?userId={userId} - 创建新文章
    @PostMapping
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能创建文章
    @Operation(summary = "创建文章", description = "创建新文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "文章创建成功",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PostDTO.class))}),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "未认证")
    })
    public ResponseEntity<PostDTO> createPost(@Valid @RequestBody PostDTO postDTO,
                                             @Parameter(description = "用户ID") @RequestParam Long userId) {
        Post post = convertToEntity(postDTO);
        Post savedPost = postService.save(post, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedPost));
    }

    // PUT /api/v1/posts/{id} - 更新文章
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能更新文章
    @Operation(summary = "更新文章信息", description = "根据文章ID更新文章信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "文章更新成功",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PostDTO.class))}),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "文章不存在")
    })
    public ResponseEntity<PostDTO> updatePost(
            @Parameter(description = "文章ID") @PathVariable Long id,
            @Valid @RequestBody PostDTO postDTO) {
        Post post = convertToEntity(postDTO);
        Post updatedPost = postService.update(id, post);
        return ResponseEntity.ok(convertToDTO(updatedPost));
    }

    // DELETE /api/v1/posts/{id} - 删除文章
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')") // 需要USER角色才能删除文章
    @Operation(summary = "删除文章", description = "根据文章ID删除文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "文章删除成功"),
            @ApiResponse(responseCode = "401", description = "未认证"),
            @ApiResponse(responseCode = "404", description = "文章不存在")
    })
    public ResponseEntity<Void> deletePost(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        postService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private PostDTO convertToDTO(Post post) {
        PostDTO postDTO = new PostDTO();
        postDTO.setId(post.getId());
        postDTO.setTitle(post.getTitle());
        postDTO.setContent(post.getContent());
        postDTO.setCreatedAt(post.getCreatedAt());
        postDTO.setUpdatedAt(post.getUpdatedAt());
        
        if (post.getUser() != null) {
            postDTO.setUserId(post.getUser().getId());
            postDTO.setUsername(post.getUser().getUsername());
        }
        
        return postDTO;
    }

    private Post convertToEntity(PostDTO postDTO) {
        Post post = new Post();
        post.setId(postDTO.getId());
        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());
        return post;
    }
}