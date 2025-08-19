package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.dto.ArticleDetailDTO;
import com.example.demo.dto.ArticlePageDTO;
import com.example.demo.dto.ArticleWithTagsDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.entity.Article;
import com.example.demo.entity.Category;
import com.example.demo.entity.Tag;
import com.example.demo.Mapper.ArticleMapper;
import com.example.demo.Mapper.CategoryMapper;
import com.example.demo.service.TagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ArticleService {

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;
    private final TagService tagService;

    public ArticleService(ArticleMapper articleMapper, CategoryMapper categoryMapper, TagService tagService) {
        this.articleMapper = articleMapper;
        this.categoryMapper = categoryMapper;
        this.tagService = tagService;
    }

    public List<Article> findAllArticles() {
        return articleMapper.selectList(null); // 查询所有
    }

    public Optional<Article> findArticleById(Long id) {
        return Optional.ofNullable(articleMapper.selectById(id));
    }

    public Article saveArticle(Article article) {
        // 如果是新文章 (id 为 null)，则设置创建和更新时间
        if (article.getId() == null) {
            article.setCreateTime(LocalDateTime.now());
            article.setUpdateTime(LocalDateTime.now());
            articleMapper.insert(article);
        } else { // 否则只更新修改时间
            article.setUpdateTime(LocalDateTime.now());
            articleMapper.updateById(article);
        }
        return article;
    }

    public void deleteArticle(Long id) {
        articleMapper.deleteById(id);
    }
    
    /**
     * 分页查询文章
     */
    public PageResponse<Article> findArticlesWithPage(ArticlePageDTO pageDTO) {
        // 创建分页对象
        Page<Article> page = new Page<>(pageDTO.getPage(), pageDTO.getSize());
        
        // 构建查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（标题或内容包含关键词）
        if (StringUtils.hasText(pageDTO.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                .like(Article::getTitle, pageDTO.getKeyword())
                .or()
                .like(Article::getContent, pageDTO.getKeyword())
            );
        }
        
        // 分类筛选
        if (pageDTO.getCategoryId() != null) {
            queryWrapper.eq(Article::getCategoryId, pageDTO.getCategoryId());
        }
        
        // 作者筛选
        if (pageDTO.getAuthorId() != null) {
            queryWrapper.eq(Article::getAuthorId, pageDTO.getAuthorId());
        }
        
        // 状态筛选
        if (StringUtils.hasText(pageDTO.getStatus())) {
            queryWrapper.eq(Article::getStatus, pageDTO.getStatus());
        }
        
        // 排序处理
        String orderBy = pageDTO.getOrderBy();
        String orderDirection = pageDTO.getOrderDirection();
        
        // 验证排序字段
        List<String> validOrderFields = Arrays.asList("createTime", "updateTime", "viewCount", "likeCount");
        if (!validOrderFields.contains(orderBy)) {
            orderBy = "createTime"; // 默认按创建时间排序
        }
        
        // 添加排序条件
        if ("asc".equalsIgnoreCase(orderDirection)) {
            switch (orderBy) {
                case "createTime":
                    queryWrapper.orderByAsc(Article::getCreateTime);
                    break;
                case "updateTime":
                    queryWrapper.orderByAsc(Article::getUpdateTime);
                    break;
                case "viewCount":
                    queryWrapper.orderByAsc(Article::getViewCount);
                    break;
                case "likeCount":
                    queryWrapper.orderByAsc(Article::getLikeCount);
                    break;
            }
        } else {
            switch (orderBy) {
                case "createTime":
                    queryWrapper.orderByDesc(Article::getCreateTime);
                    break;
                case "updateTime":
                    queryWrapper.orderByDesc(Article::getUpdateTime);
                    break;
                case "viewCount":
                    queryWrapper.orderByDesc(Article::getViewCount);
                    break;
                case "likeCount":
                    queryWrapper.orderByDesc(Article::getLikeCount);
                    break;
            }
        }
        
        // 执行分页查询
        IPage<Article> result = articleMapper.selectPage(page, queryWrapper);
        
        log.info("分页查询文章: 页码={}, 大小={}, 总数={}", pageDTO.getPage(), pageDTO.getSize(), result.getTotal());
        
        // 转换为自定义分页响应格式
        return PageResponse.of(
            result.getRecords(),
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }
    
    /**
     * 创建带标签的文章
     */
    public Article createArticleWithTags(ArticleWithTagsDTO dto) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCoverImage(dto.getCoverImage());
        article.setAuthorId(dto.getAuthorId());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(dto.getStatus());
        article.setViewCount(dto.getViewCount());
        article.setLikeCount(dto.getLikeCount());
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        
        // 保存文章
        articleMapper.insert(article);
        
        // 设置标签
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            tagService.setArticleTags(article.getId(), dto.getTagIds());
        }
        
        log.info("创建带标签文章成功: {}, 标签: {}", article.getTitle(), dto.getTagIds());
        return article;
    }
    
    /**
     * 更新带标签的文章
     */
    public Article updateArticleWithTags(Long id, ArticleWithTagsDTO dto) {
        Article existingArticle = articleMapper.selectById(id);
        if (existingArticle == null) {
            throw new RuntimeException("文章不存在");
        }
        
        // 更新文章基本信息
        existingArticle.setTitle(dto.getTitle());
        existingArticle.setSummary(dto.getSummary());
        existingArticle.setContent(dto.getContent());
        existingArticle.setCoverImage(dto.getCoverImage());
        existingArticle.setAuthorId(dto.getAuthorId());
        existingArticle.setCategoryId(dto.getCategoryId());
        existingArticle.setStatus(dto.getStatus());
        existingArticle.setUpdateTime(LocalDateTime.now());
        
        articleMapper.updateById(existingArticle);
        
        // 更新标签
        tagService.setArticleTags(id, dto.getTagIds());
        
        log.info("更新带标签文章成功: {}, 标签: {}", existingArticle.getTitle(), dto.getTagIds());
        return existingArticle;
    }
    
    /**
     * 获取文章详情（包含分类和标签）
     */
    public Optional<ArticleDetailDTO> findArticleDetailById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            return Optional.empty();
        }
        
        // 获取分类信息
        Category category = null;
        if (article.getCategoryId() != null) {
            category = categoryMapper.selectById(article.getCategoryId());
        }
        
        // 获取标签信息
        List<Tag> tags = tagService.findTagsByArticleId(id);
        
        ArticleDetailDTO detailDTO = ArticleDetailDTO.from(article, category, tags);
        return Optional.of(detailDTO);
    }
}