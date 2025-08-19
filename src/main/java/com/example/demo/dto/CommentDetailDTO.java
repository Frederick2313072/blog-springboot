package com.example.demo.dto;

import com.example.demo.entity.Comment;
import com.example.demo.entity.User;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentDetailDTO {
    private Long id;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private String content;
    private String status;
    private Integer likeCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    /**
     * 评论用户信息
     */
    private UserBasicDTO user;
    
    /**
     * 子回复列表
     */
    private List<CommentDetailDTO> replies;
    
    /**
     * 回复数量
     */
    private Integer replyCount;
    
    @Data
    public static class UserBasicDTO {
        private Long id;
        private String username;
        private String nickname;
        private String avatar;
        
        public static UserBasicDTO from(User user) {
            if (user == null) return null;
            
            UserBasicDTO dto = new UserBasicDTO();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setNickname(user.getNickname());
            dto.setAvatar(user.getAvatar());
            return dto;
        }
    }
    
    public static CommentDetailDTO from(Comment comment, User user) {
        if (comment == null) return null;
        
        CommentDetailDTO dto = new CommentDetailDTO();
        dto.setId(comment.getId());
        dto.setArticleId(comment.getArticleId());
        dto.setUserId(comment.getUserId());
        dto.setParentId(comment.getParentId());
        dto.setContent(comment.getContent());
        dto.setStatus(comment.getStatus());
        dto.setLikeCount(comment.getLikeCount());
        dto.setCreateTime(comment.getCreateTime());
        dto.setUpdateTime(comment.getUpdateTime());
        dto.setUser(UserBasicDTO.from(user));
        dto.setReplyCount(0);
        return dto;
    }
}

