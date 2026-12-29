package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mall.common.BusinessException;
import com.example.mall.common.ResultCode;
import com.example.mall.common.SpecUtil;
import com.example.mall.dto.CartAddDTO;
import com.example.mall.dto.CartUpdateDTO;
import com.example.mall.entity.Cart;
import com.example.mall.entity.GoodsSku;
import com.example.mall.mapper.CartMapper;
import com.example.mall.mapper.GoodsSkuMapper;
import com.example.mall.security.UserContext;
import com.example.mall.vo.CartVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartService {

    private final CartMapper cartMapper;
    private final GoodsSkuMapper skuMapper;

    public CartService(CartMapper cartMapper, GoodsSkuMapper skuMapper) {
        this.cartMapper = cartMapper;
        this.skuMapper = skuMapper;
    }

    public List<CartVO> list() {
        Long userId = UserContext.getUserId();
        List<CartVO> list = cartMapper.selectCartWithGoods(userId);
        for (CartVO vo : list) {
            vo.setSpecText(SpecUtil.toText(vo.getSpecJson()));
        }
        return list;
    }

    public void add(CartAddDTO dto) {
        Long userId = UserContext.getUserId();
        GoodsSku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null || sku.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "商品规格不存在或已下架");
        }
        if (dto.getQuantity() > sku.getStock()) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "库存不足，最多可购买 " + sku.getStock() + " 件");
        }

        Cart exist = cartMapper.selectOne(new QueryWrapper<Cart>()
                .eq("user_id", userId)
                .eq("sku_id", dto.getSkuId()));
        if (exist != null) {
            int newQty = exist.getQuantity() + dto.getQuantity();
            if (newQty > sku.getStock()) {
                throw new BusinessException(ResultCode.CONFLICT.getCode(), "购物车数量超过库存");
            }
            exist.setQuantity(newQty);
            exist.setUpdateTime(LocalDateTime.now());
            cartMapper.updateById(exist);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setSkuId(dto.getSkuId());
            cart.setQuantity(dto.getQuantity());
            cart.setSelected(1);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            cartMapper.insert(cart);
        }
    }

    public void update(Long cartId, CartUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (dto.getQuantity() != null) {
            GoodsSku sku = skuMapper.selectById(cart.getSkuId());
            if (sku != null && dto.getQuantity() > sku.getStock()) {
                throw new BusinessException(ResultCode.CONFLICT.getCode(), "数量超过库存");
            }
            cart.setQuantity(dto.getQuantity());
        }
        if (dto.getSelected() != null) {
            cart.setSelected(dto.getSelected());
        }
        cart.setUpdateTime(LocalDateTime.now());
        cartMapper.updateById(cart);
    }

    public void delete(Long cartId) {
        Long userId = UserContext.getUserId();
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        cartMapper.deleteById(cartId);
    }

    /** 下单成功后清除已结算的购物车条目 */
    public void deleteByIds(List<Long> cartIds) {
        if (cartIds == null || cartIds.isEmpty()) {
            return;
        }
        Long userId = UserContext.getUserId();
        cartMapper.delete(new QueryWrapper<Cart>()
                .eq("user_id", userId)
                .in("cart_id", cartIds));
    }
}
