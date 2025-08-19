package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.CategoryDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.entity.Category;
import com.example.demo.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    /**
     * 创建分类
     */
    @PostMapping
    public ApiResponse<Category> createCategory(@Valid @RequestBody CategoryDTO dto) {
        Category category = categoryService.createCategory(dto);
        return ApiResponse.success(category);
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public ApiResponse<Category> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        Category category = categoryService.updateCategory(id, dto);
        return ApiResponse.success(category);
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ApiResponse.success();
    }
    
    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    public ApiResponse<Category> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryService.findCategoryById(id);
        if (category.isPresent()) {
            return ApiResponse.success(category.get());
        } else {
            return ApiResponse.fail("分类不存在");
        }
    }
    
    /**
     * 查询所有激活的分类
     */
    @GetMapping("/active")
    public ApiResponse<List<Category>> getAllActiveCategories() {
        List<Category> categories = categoryService.findAllActiveCategories();
        return ApiResponse.success(categories);
    }
    
    /**
     * 分页查询分类
     */
    @GetMapping
    public ApiResponse<PageResponse<Category>> getCategoriesWithPage(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        PageResponse<Category> result = categoryService.findCategoriesWithPage(page, size, keyword);
        return ApiResponse.success(result);
    }
}

