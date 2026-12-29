package com.example.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mall.entity.GoodsSku;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface GoodsSkuMapper extends BaseMapper<GoodsSku> {

    /**
     * 条件扣减库存：只有 stock >= quantity 时才更新成功。
     * 返回受影响行数，为 0 说明库存不足，事务回滚。
     */
    @Update("UPDATE goods_sku SET stock = stock - #{quantity} " +
            "WHERE sku_id = #{skuId} AND stock >= #{quantity}")
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    /** 取消未支付订单时回补库存 */
    @Update("UPDATE goods_sku SET stock = stock + #{quantity} WHERE sku_id = #{skuId}")
    int addStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);
}
