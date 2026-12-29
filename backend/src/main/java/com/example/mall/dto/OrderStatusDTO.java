package com.example.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class OrderStatusDTO {

    @NotBlank(message = "目标状态不能为空")
    private String status;
}
