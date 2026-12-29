package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mall.common.BusinessException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.LoginDTO;
import com.example.mall.dto.ProfileDTO;
import com.example.mall.dto.RegisterDTO;
import com.example.mall.entity.User;
import com.example.mall.mapper.UserMapper;
import com.example.mall.security.JwtUtil;
import com.example.mall.security.UserContext;
import com.example.mall.vo.LoginVO;
import com.example.mall.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new QueryWrapper<User>().eq("username", dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "用户名已存在");
        }
        if (StringUtils.hasText(dto.getPhone())) {
            Long phoneCount = userMapper.selectCount(
                    new QueryWrapper<User>().eq("phone", dto.getPhone()));
            if (phoneCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT.getCode(), "该手机号已被注册");
            }
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRole("USER");
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new QueryWrapper<User>().eq("username", dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        return vo;
    }

    public UserVO profile() {
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return toVO(user);
    }

    public UserVO updateProfile(ProfileDTO dto) {
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (StringUtils.hasText(dto.getPhone())) {
            Long phoneCount = userMapper.selectCount(new QueryWrapper<User>()
                    .eq("phone", dto.getPhone())
                    .ne("user_id", userId));
            if (phoneCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT.getCode(), "该手机号已被其他账号使用");
            }
            user.setPhone(dto.getPhone());
        }
        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return toVO(user);
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        return vo;
    }
}
