package com.example.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemVO {

    private Long itemId;
    private Long skuId;
    private String goodsName;
    private String specText;
    private BigDecimal price;
    private Integer quantity;
}
