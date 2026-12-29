package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("goods_sku")
public class GoodsSku {

    @TableId(type = IdType.AUTO)
    private Long skuId;

    private Long goodsId;

    /** 规格 JSON，例如 {"颜色":"曜石黑","容量":"256GB"} */
    private String specJson;

    private BigDecimal price;

    private Integer stock;

    /** 1 启用 0 停用 */
    private Integer status;
}
