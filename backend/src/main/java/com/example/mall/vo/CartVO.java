package com.example.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartVO {

    private Long cartId;
    private Long skuId;
    private Integer quantity;
    private Integer selected;

    private Long goodsId;
    private String goodsName;
    private String mainImage;
    private Integer goodsStatus;

    private BigDecimal price;
    private Integer stock;
    private String specJson;
    /** 由 specJson 转换得到的可读规格文本 */
    private String specText;
}
