package com.example.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {

    private Long orderId;
    private String orderNo;
    private Long userId;
    private BigDecimal totalAmount;
    private String status;
    private String statusText;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime payTime;

    /** 地址快照原始 JSON 字符串 */
    private String addressSnapshot;
    /** 解析后的地址对象，便于前端直接渲染 */
    private Object address;

    private List<OrderItemVO> items;
}
