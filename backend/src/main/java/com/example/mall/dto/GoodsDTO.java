package com.example.mall.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 后台新增/编辑商品。规格列表随商品一起提交，保存时先删旧规格再插新规格。
 */
@Data
public class GoodsDTO {

    private Long goodsId;

    @NotNull(message = "请选择商品分类")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    private String name;

    private String brand;

    @NotNull(message = "参考价格不能为空")
    private BigDecimal price;

    private String mainImage;

    private String description;

    /** 1 上架 0 下架 */
    private Integer status;

    @Valid
    private List<Sku> skus;

    @Data
    public static class Sku {
        private Long skuId;
        /** 规格 JSON 字符串，例如 {"颜色":"黑色","容量":"256GB"} */
        private String specJson;
        @NotNull(message = "规格价格不能为空")
        private BigDecimal price;
        @NotNull(message = "规格库存不能为空")
        private Integer stock;
    }
}
