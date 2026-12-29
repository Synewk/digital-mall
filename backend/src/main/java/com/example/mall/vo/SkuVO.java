package com.example.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SkuVO {

    private Long skuId;
    private String specJson;
    private String specText;
    private BigDecimal price;
    private Integer stock;
}
