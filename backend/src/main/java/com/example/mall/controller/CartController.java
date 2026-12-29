package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.CartAddDTO;
import com.example.mall.dto.CartUpdateDTO;
import com.example.mall.service.CartService;
import com.example.mall.vo.CartVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 购物车（需要登录）。
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/list")
    public Result<List<CartVO>> list() {
        return Result.success(cartService.list());
    }

    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(dto);
        return Result.success();
    }

    @PutMapping("/{cartId}")
    public Result<Void> update(@PathVariable Long cartId, @Valid @RequestBody CartUpdateDTO dto) {
        cartService.update(cartId, dto);
        return Result.success();
    }

    @DeleteMapping("/{cartId}")
    public Result<Void> delete(@PathVariable Long cartId) {
        cartService.delete(cartId);
        return Result.success();
    }
}
