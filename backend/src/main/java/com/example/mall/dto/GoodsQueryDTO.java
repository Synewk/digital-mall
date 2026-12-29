package com.example.mall.dto;

import lombok.Data;

@Data
public class GoodsQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private Long categoryId;

    private String keyword;

    /** 排序：default 综合、priceAsc 价格升序、priceDesc 价格降序、sales 销量（本项目按创建时间近似） */
    private String sort = "default";

    /** 后台可按上下架状态筛选；前台只查上架商品 */
    private Integer status;
}
