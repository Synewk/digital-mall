package com.example.mall.vo;

import lombok.Data;

import java.util.List;

/**
 * 分页返回结构。
 */
@Data
public class PageVO<T> {

    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private List<T> list;

    public PageVO(Long total, Integer pageNum, Integer pageSize, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
    }
}
