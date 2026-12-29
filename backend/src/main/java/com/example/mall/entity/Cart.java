package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cart")
public class Cart {

    @TableId(type = IdType.AUTO)
    private Long cartId;

    private Long userId;

    private Long skuId;

    private Integer quantity;

    /** 0 未选中 1 选中 */
    private Integer selected;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
