package com.example.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class AddressDTO {

    @NotBlank(message = "收货人不能为空")
    private String receiver;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "所在地区不能为空")
    private String region;

    @NotBlank(message = "详细地址不能为空")
    private String detail;

    /** 1 默认地址 0 普通地址 */
    private Integer isDefault;
}
