package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.ProfileDTO;
import com.example.mall.service.UserService;
import com.example.mall.vo.UserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 当前登录用户信息（/api/user/profile 已在拦截器中要求登录）。
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.success(userService.profile());
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@Valid @RequestBody ProfileDTO dto) {
        return Result.success(userService.updateProfile(dto));
    }
}
