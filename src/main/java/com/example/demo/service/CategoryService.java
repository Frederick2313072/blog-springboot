package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.Mapper.CategoryMapper;
import com.example.demo.dto.CategoryDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.entity.Category;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CategoryService {
    
    private final CategoryMapper categoryMapper;
    
    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }
    
    /**
     * 创建分类
     */
    public Category createCategory(CategoryDTO dto) {
        // 检查分类名称是否已存在
        Long count = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getName, dto.getName())
        );
        if (count > 0) {
            throw new RuntimeException("分类名称已存在");
        }
        
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setSortOrder(dto.getSortOrder());
        category.setStatus(dto.getStatus());
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        
        categoryMapper.insert(category);
        log.info("创建分类成功: {}", category.getName());
        
        return category;
    }
    
    /**
     * 更新分类
     */
    public Category updateCategory(Long id, CategoryDTO dto) {
        Category existingCategory = categoryMapper.selectById(id);
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 检查名称是否与其他分类重复
        Long count = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getName, dto.getName())
                .ne(Category::getId, id)
        );
        if (count > 0) {
            throw new RuntimeException("分类名称已存在");
        }
        
        existingCategory.setName(dto.getName());
        existingCategory.setDescription(dto.getDescription());
        existingCategory.setSortOrder(dto.getSortOrder());
        existingCategory.setStatus(dto.getStatus());
        existingCategory.setUpdateTime(LocalDateTime.now());
        
        categoryMapper.updateById(existingCategory);
        log.info("更新分类成功: {}", existingCategory.getName());
        
        return existingCategory;
    }
    
    /**
     * 删除分类
     */
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // TODO: 检查是否有文章使用该分类，如有则不允许删除
        
        categoryMapper.deleteById(id);
        log.info("删除分类成功: {}", category.getName());
    }
    
    /**
     * 根据ID查询分类
     */
    public Optional<Category> findCategoryById(Long id) {
        return Optional.ofNullable(categoryMapper.selectById(id));
    }
    
    /**
     * 查询所有激活的分类
     */
    public List<Category> findAllActiveCategories() {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, "ACTIVE")
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getCreateTime)
        );
    }
    
    /**
     * 分页查询分类
     */
    public PageResponse<Category> findCategoriesWithPage(Long page, Long size, String keyword) {
        Page<Category> pageObj = new Page<>(page, size);
        
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Category::getName, keyword)
                       .or()
                       .like(Category::getDescription, keyword);
        }
        
        // 排序
        queryWrapper.orderByAsc(Category::getSortOrder)
                   .orderByDesc(Category::getCreateTime);
        
        IPage<Category> result = categoryMapper.selectPage(pageObj, queryWrapper);
        
        log.info("分页查询分类: 页码={}, 大小={}, 总数={}", page, size, result.getTotal());
        
        return PageResponse.of(
            result.getRecords(),
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }
}

