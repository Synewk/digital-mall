package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单主表。order 是 MySQL 保留字，表名使用反引号包裹。
 */
@Data
@TableName("`order`")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long orderId;

    private String orderNo;

    private Long userId;

    private BigDecimal totalAmount;

    /** PENDING 待付款 / PAID 已付款 / SHIPPED 已发货 / COMPLETED 已完成 / CANCELLED 已取消 */
    private String status;

    /** 下单时地址快照 JSON，避免地址后续修改影响历史订单 */
    private String addressSnapshot;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime payTime;
}
