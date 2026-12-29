package com.example.mall.dto;

import lombok.Data;

import javax.validation.constraints.Pattern;

@Data
public class ProfileDTO {

    private String nickname;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
