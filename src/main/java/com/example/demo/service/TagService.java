package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.Mapper.ArticleTagMapper;
import com.example.demo.Mapper.TagMapper;
import com.example.demo.dto.PageResponse;
import com.example.demo.dto.TagDTO;
import com.example.demo.entity.ArticleTag;
import com.example.demo.entity.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class TagService {
    
    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;
    
    public TagService(TagMapper tagMapper, ArticleTagMapper articleTagMapper) {
        this.tagMapper = tagMapper;
        this.articleTagMapper = articleTagMapper;
    }
    
    /**
     * 创建标签
     */
    public Tag createTag(TagDTO dto) {
        // 检查标签名称是否已存在
        Long count = tagMapper.selectCount(
            new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, dto.getName())
        );
        if (count > 0) {
            throw new RuntimeException("标签名称已存在");
        }
        
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        tag.setStatus(dto.getStatus());
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());
        
        tagMapper.insert(tag);
        log.info("创建标签成功: {}", tag.getName());
        
        return tag;
    }
    
    /**
     * 更新标签
     */
    public Tag updateTag(Long id, TagDTO dto) {
        Tag existingTag = tagMapper.selectById(id);
        if (existingTag == null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 检查名称是否与其他标签重复
        Long count = tagMapper.selectCount(
            new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, dto.getName())
                .ne(Tag::getId, id)
        );
        if (count > 0) {
            throw new RuntimeException("标签名称已存在");
        }
        
        existingTag.setName(dto.getName());
        existingTag.setColor(dto.getColor());
        existingTag.setStatus(dto.getStatus());
        existingTag.setUpdateTime(LocalDateTime.now());
        
        tagMapper.updateById(existingTag);
        log.info("更新标签成功: {}", existingTag.getName());
        
        return existingTag;
    }
    
    /**
     * 删除标签
     */
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 删除文章标签关联
        articleTagMapper.delete(
            new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getTagId, id)
        );
        
        // 删除标签
        tagMapper.deleteById(id);
        log.info("删除标签成功: {}", tag.getName());
    }
    
    /**
     * 根据ID查询标签
     */
    public Optional<Tag> findTagById(Long id) {
        return Optional.ofNullable(tagMapper.selectById(id));
    }
    
    /**
     * 查询所有激活的标签
     */
    public List<Tag> findAllActiveTags() {
        return tagMapper.selectList(
            new LambdaQueryWrapper<Tag>()
                .eq(Tag::getStatus, "ACTIVE")
                .orderByDesc(Tag::getCreateTime)
        );
    }
    
    /**
     * 分页查询标签
     */
    public PageResponse<Tag> findTagsWithPage(Long page, Long size, String keyword) {
        Page<Tag> pageObj = new Page<>(page, size);
        
        LambdaQueryWrapper<Tag> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Tag::getName, keyword);
        }
        
        // 排序
        queryWrapper.orderByDesc(Tag::getCreateTime);
        
        IPage<Tag> result = tagMapper.selectPage(pageObj, queryWrapper);
        
        log.info("分页查询标签: 页码={}, 大小={}, 总数={}", page, size, result.getTotal());
        
        return PageResponse.of(
            result.getRecords(),
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }
    
    /**
     * 根据文章ID查询标签
     */
    public List<Tag> findTagsByArticleId(Long articleId) {
        // 先查询文章标签关联
        List<ArticleTag> articleTags = articleTagMapper.selectList(
            new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, articleId)
        );
        
        if (articleTags.isEmpty()) {
            return List.of();
        }
        
        // 提取标签ID列表
        List<Long> tagIds = articleTags.stream()
                                    .map(ArticleTag::getTagId)
                                    .toList();
        
        // 查询标签详情
        return tagMapper.selectList(
            new LambdaQueryWrapper<Tag>()
                .in(Tag::getId, tagIds)
                .eq(Tag::getStatus, "ACTIVE")
        );
    }
    
    /**
     * 为文章设置标签
     */
    @Transactional
    public void setArticleTags(Long articleId, List<Long> tagIds) {
        // 删除现有关联
        articleTagMapper.delete(
            new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, articleId)
        );
        
        // 添加新关联
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                ArticleTag articleTag = new ArticleTag();
                articleTag.setArticleId(articleId);
                articleTag.setTagId(tagId);
                articleTag.setCreateTime(LocalDateTime.now());
                articleTagMapper.insert(articleTag);
            }
        }
        
        log.info("为文章{}设置标签: {}", articleId, tagIds);
    }
}

