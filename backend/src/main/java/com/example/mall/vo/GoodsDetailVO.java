package com.example.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GoodsDetailVO {

    private Long goodsId;
    private Long categoryId;
    private String name;
    private String brand;
    private BigDecimal price;
    private String mainImage;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private List<SkuVO> skus;
}
