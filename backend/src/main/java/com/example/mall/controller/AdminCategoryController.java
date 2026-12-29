package com.example.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mall.common.BusinessException;
import com.example.mall.common.Result;
import com.example.mall.common.ResultCode;
import com.example.mall.entity.Category;
import com.example.mall.mapper.CategoryMapper;
import com.example.mall.service.CategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台分类管理。
 */
@RestController
@RequestMapping("/api/admin/category")
public class AdminCategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    public AdminCategoryController(CategoryService categoryService, CategoryMapper categoryMapper) {
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryService.listAll());
    }

    @PostMapping
    public Result<Long> add(@RequestBody Category category) {
        category.setCategoryId(null);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        categoryMapper.insert(category);
        return Result.success(category.getCategoryId());
    }

    @PutMapping
    public Result<Void> update(@RequestBody Category category) {
        if (category.getCategoryId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        categoryMapper.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long childCount = categoryMapper.selectCount(
                new QueryWrapper<Category>().eq("parent_id", id));
        if (childCount != null && childCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "该分类下还有子分类，不能删除");
        }
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
