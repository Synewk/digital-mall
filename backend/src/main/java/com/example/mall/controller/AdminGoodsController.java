package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.GoodsDTO;
import com.example.mall.dto.GoodsQueryDTO;
import com.example.mall.entity.Goods;
import com.example.mall.service.GoodsService;
import com.example.mall.vo.GoodsDetailVO;
import com.example.mall.vo.PageVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 后台商品管理（/api/admin/** 仅 ADMIN 可访问）。
 */
@RestController
@RequestMapping("/api/admin/goods")
public class AdminGoodsController {

    private final GoodsService goodsService;

    public AdminGoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @GetMapping("/page")
    public Result<PageVO<Goods>> page(@ModelAttribute GoodsQueryDTO query) {
        return Result.success(goodsService.page(query, true));
    }

    @GetMapping("/{id}")
    public Result<GoodsDetailVO> detail(@PathVariable Long id) {
        return Result.success(goodsService.adminDetail(id));
    }

    @PostMapping
    public Result<Long> save(@Valid @RequestBody GoodsDTO dto) {
        return Result.success(goodsService.save(dto));
    }

    @PutMapping
    public Result<Long> update(@Valid @RequestBody GoodsDTO dto) {
        return Result.success(goodsService.save(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success();
    }
}
