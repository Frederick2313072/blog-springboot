package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.CommentDTO;
import com.example.demo.dto.CommentDetailDTO;
import com.example.demo.dto.CommentPageDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.entity.Comment;
import com.example.demo.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "http://localhost:5173")
public class CommentController {
    
    private final CommentService commentService;
    
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }
    
    /**
     * 创建评论
     */
    @PostMapping
    public ApiResponse<Comment> createComment(@Valid @RequestBody CommentDTO dto) {
        Comment comment = commentService.createComment(dto);
        return ApiResponse.success(comment);
    }
    
    /**
     * 根据ID查询评论详情
     */
    @GetMapping("/{id}")
    public ApiResponse<CommentDetailDTO> getCommentById(@PathVariable Long id) {
        Optional<CommentDetailDTO> comment = commentService.findCommentDetailById(id);
        if (comment.isPresent()) {
            return ApiResponse.success(comment.get());
        } else {
            return ApiResponse.fail("评论不存在");
        }
    }
    
    /**
     * 分页查询评论
     */
    @GetMapping
    public ApiResponse<PageResponse<CommentDetailDTO>> getCommentsWithPage(@Valid CommentPageDTO pageDTO) {
        PageResponse<CommentDetailDTO> result = commentService.findCommentsWithPage(pageDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取文章的评论树形结构
     */
    @GetMapping("/article/{articleId}/tree")
    public ApiResponse<List<CommentDetailDTO>> getCommentTreeByArticleId(@PathVariable Long articleId) {
        List<CommentDetailDTO> commentTree = commentService.findCommentTreeByArticleId(articleId);
        return ApiResponse.success(commentTree);
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ApiResponse.success();
    }
    
    /**
     * 点赞评论
     */
    @PostMapping("/{id}/like")
    public ApiResponse<Void> likeComment(@PathVariable Long id) {
        commentService.likeComment(id);
        return ApiResponse.success();
    }
    
    /**
     * 更新评论状态（管理员功能）
     */
    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateCommentStatus(@PathVariable Long id, @RequestParam String status) {
        commentService.updateCommentStatus(id, status);
        return ApiResponse.success();
    }
}
