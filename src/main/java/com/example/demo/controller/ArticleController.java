package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.ArticleDetailDTO;
import com.example.demo.dto.ArticlePageDTO;
import com.example.demo.dto.ArticleWithTagsDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.entity.Article;
import com.example.demo.service.ArticleService;
import com.example.demo.service.ArticleInteractionService;
import com.example.demo.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "http://localhost:5173") // 允许前端跨域请求
public class ArticleController {

    @Autowired
    private ArticleService articleService;
    
    @Autowired
    private ArticleInteractionService interactionService;

    @GetMapping
    public ApiResponse<List<Article>> getAllArticles() {
        List<Article> articles = articleService.findAllArticles();
        return ApiResponse.success(articles);
    }

    /**
     * 分页查询文章列表
     * 支持关键词搜索、分类筛选、排序等功能
     */
    @GetMapping("/page")
    public ApiResponse<PageResponse<Article>> getArticlesWithPage(@Valid ArticlePageDTO pageDTO) {
        PageResponse<Article> result = articleService.findArticlesWithPage(pageDTO);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Article> getArticleById(@PathVariable Long id) {
        Optional<Article> article = articleService.findArticleById(id);
        if (article.isPresent()) {
            // 增加浏览量
            interactionService.incrementArticleViewCount(id);
            return ApiResponse.success(article.get());
        } else {
            return ApiResponse.fail("文章不存在");
        }
    }

    /**
     * 获取文章详情（包含分类和标签）
     */
    @GetMapping("/{id}/detail")
    public ApiResponse<ArticleDetailDTO> getArticleDetailById(@PathVariable Long id, HttpServletRequest request) {
        Optional<ArticleDetailDTO> articleDetail = articleService.findArticleDetailById(id);
        if (articleDetail.isPresent()) {
            // 增加浏览量
            interactionService.incrementArticleViewCount(id);
            return ApiResponse.success(articleDetail.get());
        } else {
            return ApiResponse.fail("文章不存在");
        }
    }

    @PostMapping
    public ApiResponse<Article> createArticle(@RequestBody Article article) {
        // 确保 id 为 null，以触发新增逻辑
        article.setId(null);
        Article savedArticle = articleService.saveArticle(article);
        return ApiResponse.success(savedArticle);
    }

    /**
     * 创建带标签的文章
     */
    @PostMapping("/with-tags")
    public ApiResponse<Article> createArticleWithTags(@Valid @RequestBody ArticleWithTagsDTO dto) {
        Article savedArticle = articleService.createArticleWithTags(dto);
        return ApiResponse.success(savedArticle);
    }

    @PutMapping("/{id}")
    public ApiResponse<Article> updateArticle(@PathVariable Long id, @RequestBody Article articleDetails) {
        Optional<Article> existingArticle = articleService.findArticleById(id);
        if (existingArticle.isPresent()) {
            articleDetails.setId(id); // 设置 ID 以触发更新逻辑
            // 保留原创建时间
            articleDetails.setCreateTime(existingArticle.get().getCreateTime());
            Article updatedArticle = articleService.saveArticle(articleDetails);
            return ApiResponse.success(updatedArticle);
        } else {
            return ApiResponse.fail("文章不存在");
        }
    }

    /**
     * 更新带标签的文章
     */
    @PutMapping("/{id}/with-tags")
    public ApiResponse<Article> updateArticleWithTags(@PathVariable Long id, @Valid @RequestBody ArticleWithTagsDTO dto) {
        Article updatedArticle = articleService.updateArticleWithTags(id, dto);
        return ApiResponse.success(updatedArticle);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteArticle(@PathVariable Long id) {
        Optional<Article> article = articleService.findArticleById(id);
        if (article.isPresent()) {
            articleService.deleteArticle(id);
            return ApiResponse.success();
        } else {
            return ApiResponse.fail("文章不存在");
        }
    }
}
