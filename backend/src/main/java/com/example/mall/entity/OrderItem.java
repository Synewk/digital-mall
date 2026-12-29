package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long itemId;

    private Long orderId;

    private Long skuId;

    /** 商品名称快照 */
    private String goodsName;

    /** 规格文本快照，如“曜石黑 / 256GB” */
    private String specText;

    /** 成交单价 */
    private BigDecimal price;

    private Integer quantity;

    private LocalDateTime createTime;
}
