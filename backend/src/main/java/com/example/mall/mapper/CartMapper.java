package com.example.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mall.entity.Cart;
import com.example.mall.vo.CartVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CartMapper extends BaseMapper<Cart> {

    /**
     * 查询某用户购物车，并关联商品与规格信息，供购物车页直接渲染。
     */
    @Select("SELECT c.cart_id AS cartId, c.sku_id AS skuId, c.quantity, c.selected, " +
            "g.goods_id AS goodsId, g.name AS goodsName, g.main_image AS mainImage, " +
            "g.status AS goodsStatus, s.price, s.stock, s.spec_json AS specJson " +
            "FROM cart c " +
            "LEFT JOIN goods_sku s ON c.sku_id = s.sku_id " +
            "LEFT JOIN goods g ON s.goods_id = g.goods_id " +
            "WHERE c.user_id = #{userId} " +
            "ORDER BY c.create_time DESC")
    List<CartVO> selectCartWithGoods(@Param("userId") Long userId);
}
