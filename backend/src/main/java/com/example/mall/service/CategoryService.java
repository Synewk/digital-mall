package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mall.entity.Category;
import com.example.mall.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /** 前台只返回启用分类，按 sort 升序 */
    public List<Category> listEnabled() {
        return categoryMapper.selectList(new QueryWrapper<Category>()
                .eq("status", 1)
                .orderByAsc("sort")
                .orderByAsc("category_id"));
    }

    /** 后台返回全部分类 */
    public List<Category> listAll() {
        return categoryMapper.selectList(new QueryWrapper<Category>()
                .orderByAsc("sort")
                .orderByAsc("category_id"));
    }
}
