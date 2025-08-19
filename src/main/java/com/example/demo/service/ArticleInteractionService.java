package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Mapper.*;
import com.example.demo.dto.*;
import com.example.demo.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ArticleInteractionService {
    
    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleFavoriteMapper articleFavoriteMapper;
    private final ArticleShareMapper articleShareMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final UserInteractionStatsMapper userStatsMapper;
    private final ArticleMapper articleMapper;
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    
    public ArticleInteractionService(ArticleLikeMapper articleLikeMapper,
                                   ArticleFavoriteMapper articleFavoriteMapper,
                                   ArticleShareMapper articleShareMapper,
                                   CommentLikeMapper commentLikeMapper,
                                   UserInteractionStatsMapper userStatsMapper,
                                   ArticleMapper articleMapper,
                                   CommentMapper commentMapper,
                                   UserMapper userMapper) {
        this.articleLikeMapper = articleLikeMapper;
        this.articleFavoriteMapper = articleFavoriteMapper;
        this.articleShareMapper = articleShareMapper;
        this.commentLikeMapper = commentLikeMapper;
        this.userStatsMapper = userStatsMapper;
        this.articleMapper = articleMapper;
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
    }
    
    /**
     * 点赞或取消点赞文章
     */
    @Transactional
    public InteractionResultDTO toggleArticleLike(Long articleId, Long userId) {
        // 检查文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return InteractionResultDTO.failure("LIKE", "文章不存在");
        }
        
        // 初始化用户统计
        initUserStatsIfNotExists(userId);
        
        // 检查用户是否已点赞
        LambdaQueryWrapper<ArticleLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ArticleLike::getArticleId, articleId)
                   .eq(ArticleLike::getUserId, userId);
        
        ArticleLike existingLike = articleLikeMapper.selectOne(queryWrapper);
        
        if (existingLike != null) {
            // 取消点赞
            articleLikeMapper.deleteById(existingLike.getId());
            
            // 更新文章点赞数
            article.setLikeCount(Math.max(0, article.getLikeCount() - 1));
            articleMapper.updateById(article);
            
            // 更新用户统计
            userStatsMapper.decrementLikesGiven(userId);
            
            log.info("用户 {} 取消点赞文章 {}", userId, articleId);
            return InteractionResultDTO.success("UNLIKE", article.getLikeCount(), false, "取消点赞成功");
            
        } else {
            // 添加点赞
            ArticleLike newLike = new ArticleLike();
            newLike.setArticleId(articleId);
            newLike.setUserId(userId);
            newLike.setLikeTime(LocalDateTime.now());
            articleLikeMapper.insert(newLike);
            
            // 更新文章点赞数
            article.setLikeCount(article.getLikeCount() + 1);
            articleMapper.updateById(article);
            
            // 更新用户统计
            userStatsMapper.incrementLikesGiven(userId);
            
            log.info("用户 {} 点赞文章 {}", userId, articleId);
            return InteractionResultDTO.success("LIKE", article.getLikeCount(), true, "点赞成功");
        }
    }
    
    /**
     * 收藏或取消收藏文章
     */
    @Transactional
    public InteractionResultDTO toggleArticleFavorite(Long articleId, Long userId, String folderName) {
        // 检查文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return InteractionResultDTO.failure("FAVORITE", "文章不存在");
        }
        
        // 初始化用户统计
        initUserStatsIfNotExists(userId);
        
        // 检查用户是否已收藏
        LambdaQueryWrapper<ArticleFavorite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ArticleFavorite::getArticleId, articleId)
                   .eq(ArticleFavorite::getUserId, userId);
        
        ArticleFavorite existingFavorite = articleFavoriteMapper.selectOne(queryWrapper);
        
        if (existingFavorite != null) {
            // 取消收藏
            articleFavoriteMapper.deleteById(existingFavorite.getId());
            
            // 更新文章收藏数
            article.setFavoriteCount(Math.max(0, article.getFavoriteCount() - 1));
            articleMapper.updateById(article);
            
            // 更新用户统计
            userStatsMapper.decrementFavorites(userId);
            
            log.info("用户 {} 取消收藏文章 {}", userId, articleId);
            return InteractionResultDTO.success("UNFAVORITE", article.getFavoriteCount(), false, "取消收藏成功");
            
        } else {
            // 添加收藏
            ArticleFavorite newFavorite = new ArticleFavorite();
            newFavorite.setArticleId(articleId);
            newFavorite.setUserId(userId);
            newFavorite.setFavoriteTime(LocalDateTime.now());
            newFavorite.setFolderName(StringUtils.hasText(folderName) ? folderName : "默认收藏夹");
            articleFavoriteMapper.insert(newFavorite);
            
            // 更新文章收藏数
            article.setFavoriteCount(article.getFavoriteCount() + 1);
            articleMapper.updateById(article);
            
            // 更新用户统计
            userStatsMapper.incrementFavorites(userId);
            
            log.info("用户 {} 收藏文章 {} 到收藏夹 {}", userId, articleId, newFavorite.getFolderName());
            return InteractionResultDTO.success("FAVORITE", article.getFavoriteCount(), true, "收藏成功");
        }
    }
    
    /**
     * 记录文章分享
     */
    @Transactional
    public InteractionResultDTO shareArticle(Long articleId, Long userId, String sharePlatform, String ipAddress, String userAgent) {
        // 检查文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return InteractionResultDTO.failure("SHARE", "文章不存在");
        }
        
        // 验证分享平台
        if (!isValidSharePlatform(sharePlatform)) {
            return InteractionResultDTO.failure("SHARE", "不支持的分享平台");
        }
        
        // 初始化用户统计
        initUserStatsIfNotExists(userId);
        
        // 记录分享
        ArticleShare newShare = new ArticleShare();
        newShare.setArticleId(articleId);
        newShare.setUserId(userId);
        newShare.setSharePlatform(sharePlatform);
        newShare.setShareTime(LocalDateTime.now());
        newShare.setIpAddress(ipAddress);
        newShare.setUserAgent(userAgent);
        articleShareMapper.insert(newShare);
        
        // 更新文章分享数
        article.setShareCount(article.getShareCount() + 1);
        articleMapper.updateById(article);
        
        // 更新用户统计
        userStatsMapper.incrementShares(userId);
        
        log.info("用户 {} 分享文章 {} 到 {}", userId, articleId, sharePlatform);
        return InteractionResultDTO.success("SHARE", article.getShareCount(), null, "分享成功");
    }
    
    /**
     * 增加文章浏览量
     */
    @Transactional
    public void incrementArticleViewCount(Long articleId) {
        Article article = articleMapper.selectById(articleId);
        if (article != null) {
            article.setViewCount(article.getViewCount() + 1);
            articleMapper.updateById(article);
            log.debug("文章 {} 浏览量增加到 {}", articleId, article.getViewCount());
        }
    }
    
    /**
     * 点赞或取消点赞评论
     */
    @Transactional
    public InteractionResultDTO toggleCommentLike(Long commentId, Long userId) {
        // 检查评论是否存在
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return InteractionResultDTO.failure("COMMENT_LIKE", "评论不存在");
        }
        
        // 初始化用户统计
        initUserStatsIfNotExists(userId);
        
        // 检查用户是否已点赞
        LambdaQueryWrapper<CommentLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CommentLike::getCommentId, commentId)
                   .eq(CommentLike::getUserId, userId);
        
        CommentLike existingLike = commentLikeMapper.selectOne(queryWrapper);
        
        if (existingLike != null) {
            // 取消点赞
            commentLikeMapper.deleteById(existingLike.getId());
            
            // 更新评论点赞数
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            commentMapper.updateById(comment);
            
            log.info("用户 {} 取消点赞评论 {}", userId, commentId);
            return InteractionResultDTO.success("COMMENT_UNLIKE", comment.getLikeCount(), false, "取消点赞成功");
            
        } else {
            // 添加点赞
            CommentLike newLike = new CommentLike();
            newLike.setCommentId(commentId);
            newLike.setUserId(userId);
            newLike.setLikeTime(LocalDateTime.now());
            commentLikeMapper.insert(newLike);
            
            // 更新评论点赞数
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentMapper.updateById(comment);
            
            log.info("用户 {} 点赞评论 {}", userId, commentId);
            return InteractionResultDTO.success("COMMENT_LIKE", comment.getLikeCount(), true, "点赞成功");
        }
    }
    
    /**
     * 获取文章互动统计
     */
    public ArticleInteractionStatsDTO getArticleInteractionStats(Long articleId, Long currentUserId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return null;
        }
        
        ArticleInteractionStatsDTO stats = ArticleInteractionStatsDTO.create(articleId, article.getTitle());
        stats.setViewCount(article.getViewCount());
        stats.setLikeCount(article.getLikeCount());
        stats.setFavoriteCount(article.getFavoriteCount());
        stats.setShareCount(article.getShareCount());
        
        // 获取评论数
        LambdaQueryWrapper<Comment> commentQuery = new LambdaQueryWrapper<>();
        commentQuery.eq(Comment::getArticleId, articleId);
        long commentCount = commentMapper.selectCount(commentQuery);
        stats.setCommentCount((int) commentCount);
        
        // 如果提供了当前用户ID，检查用户互动状态
        if (currentUserId != null) {
            stats.setIsLiked(articleLikeMapper.countUserLike(articleId, currentUserId) > 0);
            stats.setIsFavorited(articleFavoriteMapper.countUserFavorite(articleId, currentUserId) > 0);
        }
        
        // 获取最近点赞者
        List<Long> recentLikerIds = articleLikeMapper.findArticleLikers(articleId, 5);
        if (!recentLikerIds.isEmpty()) {
            List<User> recentLikers = userMapper.selectBatchIds(recentLikerIds);
            List<String> likerNames = recentLikers.stream()
                .map(user -> StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername())
                .collect(Collectors.toList());
            stats.setRecentLikers(likerNames);
        }
        
        // 获取分享平台统计
        List<Map<String, Object>> sharePlatformData = articleShareMapper.getArticleSharePlatformStats(articleId);
        Map<String, Integer> platformStats = new HashMap<>();
        for (Map<String, Object> data : sharePlatformData) {
            platformStats.put((String) data.get("share_platform"), ((Number) data.get("count")).intValue());
        }
        stats.setSharePlatformStats(platformStats);
        
        return stats;
    }
    
    /**
     * 获取用户互动历史
     */
    public UserInteractionHistoryDTO getUserInteractionHistory(Long userId, Integer limit) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        
        UserInteractionHistoryDTO history = new UserInteractionHistoryDTO();
        history.setUserId(userId);
        history.setUsername(user.getUsername());
        history.setNickname(user.getNickname());
        
        int queryLimit = limit != null ? limit : 20;
        
        // 获取点赞的文章
        List<Long> likedArticleIds = articleLikeMapper.findLikedArticleIds(userId, queryLimit);
        history.setLikedArticles(buildArticleBasicInfoList(likedArticleIds, "LIKE"));
        
        // 获取收藏的文章
        List<Long> favoritedArticleIds = articleFavoriteMapper.findFavoritedArticleIds(userId, queryLimit);
        history.setFavoritedArticles(buildArticleBasicInfoList(favoritedArticleIds, "FAVORITE"));
        
        // 获取分享的文章
        List<Long> sharedArticleIds = articleShareMapper.findSharedArticleIds(userId, queryLimit);
        history.setSharedArticles(buildArticleBasicInfoList(sharedArticleIds, "SHARE"));
        
        // 获取用户互动统计
        UserInteractionStats userStats = userStatsMapper.selectOne(
            new LambdaQueryWrapper<UserInteractionStats>().eq(UserInteractionStats::getUserId, userId)
        );
        if (userStats != null) {
            UserInteractionHistoryDTO.UserInteractionStats stats = new UserInteractionHistoryDTO.UserInteractionStats();
            stats.setTotalLikesGiven(userStats.getTotalLikesGiven());
            stats.setTotalFavorites(userStats.getTotalFavorites());
            stats.setTotalShares(userStats.getTotalShares());
            stats.setTotalLikesReceived(userStats.getTotalLikesReceived());
            stats.setLastActiveTime(userStats.getUpdateTime());
            history.setInteractionStats(stats);
        }
        
        return history;
    }
    
    /**
     * 初始化用户统计数据（如果不存在）
     */
    private void initUserStatsIfNotExists(Long userId) {
        UserInteractionStats existingStats = userStatsMapper.selectOne(
            new LambdaQueryWrapper<UserInteractionStats>().eq(UserInteractionStats::getUserId, userId)
        );
        
        if (existingStats == null) {
            UserInteractionStats newStats = new UserInteractionStats();
            newStats.setUserId(userId);
            newStats.setTotalLikesGiven(0);
            newStats.setTotalFavorites(0);
            newStats.setTotalShares(0);
            newStats.setTotalLikesReceived(0);
            newStats.setUpdateTime(LocalDateTime.now());
            userStatsMapper.insert(newStats);
            log.debug("初始化用户 {} 的互动统计数据", userId);
        }
    }
    
    /**
     * 验证分享平台是否有效
     */
    private boolean isValidSharePlatform(String platform) {
        if (platform == null) return false;
        return Arrays.asList("WECHAT", "WEIBO", "QQ", "LINK", "DOUBAN", "ZHIHU").contains(platform.toUpperCase());
    }
    
    /**
     * 构建文章基本信息列表
     */
    private List<UserInteractionHistoryDTO.ArticleBasicInfo> buildArticleBasicInfoList(List<Long> articleIds, String interactionType) {
        if (articleIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Article> articles = articleMapper.selectBatchIds(articleIds);
        return articles.stream().map(article -> {
            UserInteractionHistoryDTO.ArticleBasicInfo info = new UserInteractionHistoryDTO.ArticleBasicInfo();
            info.setArticleId(article.getId());
            info.setTitle(article.getTitle());
            info.setCoverImage(article.getCoverImage());
            info.setInteractionType(interactionType);
            
            // 获取作者信息
            if (article.getAuthorId() != null) {
                User author = userMapper.selectById(article.getAuthorId());
                if (author != null) {
                    info.setAuthorName(StringUtils.hasText(author.getNickname()) ? author.getNickname() : author.getUsername());
                }
            }
            
            return info;
        }).collect(Collectors.toList());
    }
}

