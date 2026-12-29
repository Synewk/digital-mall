package com.example.mall.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class OrderCreateDTO {

    @NotNull(message = "请选择收货地址")
    private Long addressId;

    /** 直接购买时传入的商品条目；购物车结算时也由前端组装后传入 */
    @NotEmpty(message = "订单商品不能为空")
    @Valid
    private List<Item> items;

    /** 购物车结算时，需要在下单成功后清除的购物车条目编号 */
    private List<Long> cartIds;

    private String remark;

    @Data
    public static class Item {
        @NotNull(message = "规格编号不能为空")
        private Long skuId;

        @NotNull(message = "购买数量不能为空")
        private Integer quantity;
    }
}
