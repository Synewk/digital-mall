package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long userId;

    private String username;

    /** 昵称，可与用户名不同 */
    private String nickname;

    /** BCrypt 加密后的密码，不向前端返回 */
    private String password;

    private String phone;

    /** USER / ADMIN */
    private String role;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
