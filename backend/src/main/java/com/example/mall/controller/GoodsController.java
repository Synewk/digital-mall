package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.GoodsQueryDTO;
import com.example.mall.entity.Goods;
import com.example.mall.service.GoodsService;
import com.example.mall.vo.GoodsDetailVO;
import com.example.mall.vo.PageVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台商品浏览（公开接口）：分页筛选、排序、详情。
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @GetMapping("/page")
    public Result<PageVO<Goods>> page(@ModelAttribute GoodsQueryDTO query) {
        return Result.success(goodsService.page(query, false));
    }

    @GetMapping("/{id}")
    public Result<GoodsDetailVO> detail(@PathVariable Long id) {
        return Result.success(goodsService.detail(id));
    }
}
