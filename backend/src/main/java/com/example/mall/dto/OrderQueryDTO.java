package com.example.mall.dto;

import lombok.Data;

@Data
public class OrderQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 订单状态筛选 */
    private String status;

    /** 后台按订单号/收货人关键词搜索 */
    private String keyword;
}
