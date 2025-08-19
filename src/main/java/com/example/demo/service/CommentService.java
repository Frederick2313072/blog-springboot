package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.Mapper.CommentMapper;
import com.example.demo.Mapper.UserMapper;
import com.example.demo.dto.CommentDTO;
import com.example.demo.dto.CommentDetailDTO;
import com.example.demo.dto.CommentPageDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.entity.Comment;
import com.example.demo.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CommentService {
    
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    
    public CommentService(CommentMapper commentMapper, UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
    }
    
    /**
     * 创建评论
     */
    @Transactional
    public Comment createComment(CommentDTO dto) {
        // 验证父评论是否存在（如果是回复）
        if (dto.getParentId() != null) {
            Comment parentComment = commentMapper.selectById(dto.getParentId());
            if (parentComment == null) {
                throw new RuntimeException("父评论不存在");
            }
            if (!parentComment.getArticleId().equals(dto.getArticleId())) {
                throw new RuntimeException("回复评论必须在同一篇文章下");
            }
        }
        
        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setUserId(dto.getUserId());
        comment.setParentId(dto.getParentId());
        comment.setContent(dto.getContent());
        comment.setStatus(dto.getStatus());
        comment.setLikeCount(0);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        
        commentMapper.insert(comment);
        log.info("创建评论成功: 用户{}在文章{}下发表评论{}", dto.getUserId(), dto.getArticleId(), comment.getId());
        
        return comment;
    }
    
    /**
     * 获取评论详情
     */
    public Optional<CommentDetailDTO> findCommentDetailById(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            return Optional.empty();
        }
        
        // 获取用户信息
        User user = userMapper.selectById(comment.getUserId());
        
        CommentDetailDTO detailDTO = CommentDetailDTO.from(comment, user);
        
        // 获取回复数量
        Long replyCount = commentMapper.selectCount(
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, id)
                .eq(Comment::getStatus, "APPROVED")
        );
        detailDTO.setReplyCount(replyCount.intValue());
        
        return Optional.of(detailDTO);
    }
    
    /**
     * 分页查询评论
     */
    public PageResponse<CommentDetailDTO> findCommentsWithPage(CommentPageDTO pageDTO) {
        Page<Comment> page = new Page<>(pageDTO.getPage(), pageDTO.getSize());
        
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        
        // 文章筛选
        if (pageDTO.getArticleId() != null) {
            queryWrapper.eq(Comment::getArticleId, pageDTO.getArticleId());
        }
        
        // 用户筛选
        if (pageDTO.getUserId() != null) {
            queryWrapper.eq(Comment::getUserId, pageDTO.getUserId());
        }
        
        // 状态筛选
        if (pageDTO.getStatus() != null) {
            queryWrapper.eq(Comment::getStatus, pageDTO.getStatus());
        } else {
            // 默认只查询已审核通过的评论
            queryWrapper.eq(Comment::getStatus, "APPROVED");
        }
        
        // 是否只查询顶级评论
        if (pageDTO.getTopLevelOnly()) {
            queryWrapper.isNull(Comment::getParentId);
        }
        
        // 排序处理
        if ("likeCount".equals(pageDTO.getOrderBy())) {
            if ("asc".equalsIgnoreCase(pageDTO.getOrderDirection())) {
                queryWrapper.orderByAsc(Comment::getLikeCount);
            } else {
                queryWrapper.orderByDesc(Comment::getLikeCount);
            }
        } else {
            // 默认按创建时间排序
            if ("asc".equalsIgnoreCase(pageDTO.getOrderDirection())) {
                queryWrapper.orderByAsc(Comment::getCreateTime);
            } else {
                queryWrapper.orderByDesc(Comment::getCreateTime);
            }
        }
        
        IPage<Comment> result = commentMapper.selectPage(page, queryWrapper);
        
        // 转换为详情DTO
        List<CommentDetailDTO> detailDTOs = result.getRecords().stream()
            .map(comment -> {
                User user = userMapper.selectById(comment.getUserId());
                CommentDetailDTO dto = CommentDetailDTO.from(comment, user);
                
                // 获取回复数量
                Long replyCount = commentMapper.selectCount(
                    new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getParentId, comment.getId())
                        .eq(Comment::getStatus, "APPROVED")
                );
                dto.setReplyCount(replyCount.intValue());
                
                return dto;
            })
            .collect(Collectors.toList());
        
        log.info("分页查询评论: 页码={}, 大小={}, 总数={}", pageDTO.getPage(), pageDTO.getSize(), result.getTotal());
        
        return PageResponse.of(
            detailDTOs,
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }
    
    /**
     * 获取文章的评论树形结构
     */
    public List<CommentDetailDTO> findCommentTreeByArticleId(Long articleId) {
        // 查询所有已审核的评论
        List<Comment> comments = commentMapper.selectList(
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getArticleId, articleId)
                .eq(Comment::getStatus, "APPROVED")
                .orderByAsc(Comment::getCreateTime)
        );
        
        // 获取所有用户信息
        Set<Long> userIds = comments.stream().map(Comment::getUserId).collect(Collectors.toSet());
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        
        // 转换为DTO并构建用户映射
        List<CommentDetailDTO> commentDTOs = comments.stream()
            .map(comment -> {
                User user = userMap.get(comment.getUserId());
                return CommentDetailDTO.from(comment, user);
            })
            .collect(Collectors.toList());
        
        // 构建评论树形结构
        return buildCommentTree(commentDTOs);
    }
    
    /**
     * 构建评论树形结构
     */
    private List<CommentDetailDTO> buildCommentTree(List<CommentDetailDTO> comments) {
        Map<Long, CommentDetailDTO> commentMap = new HashMap<>();
        List<CommentDetailDTO> rootComments = new ArrayList<>();
        
        // 构建映射表
        for (CommentDetailDTO comment : comments) {
            comment.setReplies(new ArrayList<>());
            commentMap.put(comment.getId(), comment);
        }
        
        // 构建树形结构
        for (CommentDetailDTO comment : comments) {
            if (comment.getParentId() == null) {
                // 顶级评论
                rootComments.add(comment);
            } else {
                // 子评论
                CommentDetailDTO parent = commentMap.get(comment.getParentId());
                if (parent != null) {
                    parent.getReplies().add(comment);
                }
            }
        }
        
        // 计算回复数量
        calculateReplyCount(rootComments);
        
        return rootComments;
    }
    
    /**
     * 递归计算回复数量
     */
    private void calculateReplyCount(List<CommentDetailDTO> comments) {
        for (CommentDetailDTO comment : comments) {
            if (comment.getReplies() != null) {
                comment.setReplyCount(comment.getReplies().size());
                calculateReplyCount(comment.getReplies());
            }
        }
    }
    
    /**
     * 删除评论
     */
    @Transactional
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        // 删除所有子评论
        deleteCommentAndChildren(id);
        
        log.info("删除评论成功: {}", id);
    }
    
    /**
     * 递归删除评论及其子评论
     */
    private void deleteCommentAndChildren(Long commentId) {
        // 查找所有子评论
        List<Comment> childComments = commentMapper.selectList(
            new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, commentId)
        );
        
        // 递归删除子评论
        for (Comment child : childComments) {
            deleteCommentAndChildren(child.getId());
        }
        
        // 删除当前评论
        commentMapper.deleteById(commentId);
    }
    
    /**
     * 点赞评论
     */
    @Transactional
    public void likeComment(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        comment.setLikeCount(comment.getLikeCount() + 1);
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);
        
        log.info("点赞评论成功: {}", commentId);
    }
    
    /**
     * 更新评论状态
     */
    @Transactional
    public void updateCommentStatus(Long commentId, String status) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        comment.setStatus(status);
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);
        
        log.info("更新评论状态成功: {} -> {}", commentId, status);
    }
}

