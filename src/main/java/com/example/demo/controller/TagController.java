package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.PageResponse;
import com.example.demo.dto.TagDTO;
import com.example.demo.entity.Tag;
import com.example.demo.service.TagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tags")
@CrossOrigin(origins = "http://localhost:5173")
public class TagController {
    
    private final TagService tagService;
    
    public TagController(TagService tagService) {
        this.tagService = tagService;
    }
    
    /**
     * 创建标签
     */
    @PostMapping
    public ApiResponse<Tag> createTag(@Valid @RequestBody TagDTO dto) {
        Tag tag = tagService.createTag(dto);
        return ApiResponse.success(tag);
    }
    
    /**
     * 更新标签
     */
    @PutMapping("/{id}")
    public ApiResponse<Tag> updateTag(@PathVariable Long id, @Valid @RequestBody TagDTO dto) {
        Tag tag = tagService.updateTag(id, dto);
        return ApiResponse.success(tag);
    }
    
    /**
     * 删除标签
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ApiResponse.success();
    }
    
    /**
     * 根据ID查询标签
     */
    @GetMapping("/{id}")
    public ApiResponse<Tag> getTagById(@PathVariable Long id) {
        Optional<Tag> tag = tagService.findTagById(id);
        if (tag.isPresent()) {
            return ApiResponse.success(tag.get());
        } else {
            return ApiResponse.fail("标签不存在");
        }
    }
    
    /**
     * 查询所有激活的标签
     */
    @GetMapping("/active")
    public ApiResponse<List<Tag>> getAllActiveTags() {
        List<Tag> tags = tagService.findAllActiveTags();
        return ApiResponse.success(tags);
    }
    
    /**
     * 分页查询标签
     */
    @GetMapping
    public ApiResponse<PageResponse<Tag>> getTagsWithPage(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        PageResponse<Tag> result = tagService.findTagsWithPage(page, size, keyword);
        return ApiResponse.success(result);
    }
    
    /**
     * 根据文章ID查询标签
     */
    @GetMapping("/article/{articleId}")
    public ApiResponse<List<Tag>> getTagsByArticleId(@PathVariable Long articleId) {
        List<Tag> tags = tagService.findTagsByArticleId(articleId);
        return ApiResponse.success(tags);
    }
    
    /**
     * 为文章设置标签
     */
    @PutMapping("/article/{articleId}")
    public ApiResponse<Void> setArticleTags(@PathVariable Long articleId, @RequestBody List<Long> tagIds) {
        tagService.setArticleTags(articleId, tagIds);
        return ApiResponse.success();
    }
}

