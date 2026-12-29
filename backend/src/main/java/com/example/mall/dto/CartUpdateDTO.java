package com.example.mall.dto;

import lombok.Data;

import javax.validation.constraints.Min;

@Data
public class CartUpdateDTO {

    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity;

    /** 0 取消选中 1 选中 */
    private Integer selected;
}
