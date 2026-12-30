package com.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.constant.MessageConstant;
import com.mall.dto.UserLoginDTO;
import com.mall.entity.User;
import com.mall.exception.BaseException;
import com.mall.mapper.UserMapper;
import com.mall.properties.WeChatProperties;
import com.mall.service.UserService;
import com.mall.utils.HttpClientUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 客户端会员登录服务实现
 * <p>保留原微信小程序 {@code jscode2session} 认证流程，同时兼容 H5/Web 电商客户端通过手机号快捷登录与自动注册。</p>
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final WeChatProperties weChatProperties;
    private final UserMapper userMapper;

    @Override
    public User login(UserLoginDTO loginDTO) {
        // 1. 优先支持 H5 / 联调手机号快捷登录
        if (StringUtils.hasText(loginDTO.getPhone())) {
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getPhone, loginDTO.getPhone()));
            if (user == null) {
                String nick = StringUtils.hasText(loginDTO.getNickname())
                        ? loginDTO.getNickname()
                        : "商城会员_" + loginDTO.getPhone().substring(Math.max(0, loginDTO.getPhone().length() - 4));
                user = User.builder()
                        .openid("phone_" + loginDTO.getPhone())
                        .phone(loginDTO.getPhone())
                        .name(nick)
                        .createTime(LocalDateTime.now())
                        .build();
                userMapper.insert(user);
            }
            return user;
        }

        // 2. 微信小程序 code 换取 openid 登录
        if (!StringUtils.hasText(loginDTO.getCode())) {
            throw new BaseException(MessageConstant.LOGIN_FAILED);
        }
        String openid = resolveWeChatOpenId(loginDTO.getCode());
        if (!StringUtils.hasText(openid)) {
            throw new BaseException(MessageConstant.LOGIN_FAILED);
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        if (user == null) {
            user = User.builder()
                    .openid(openid)
                    .name(StringUtils.hasText(loginDTO.getNickname()) ? loginDTO.getNickname() : "微信会员")
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }
        return user;
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    private String resolveWeChatOpenId(String code) {
        Map<String, String> params = new HashMap<>();
        params.put("appid", weChatProperties.getAppid());
        params.put("secret", weChatProperties.getSecret());
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");

        String json = HttpClientUtil.doGet(WX_LOGIN_URL, params);
        if (!StringUtils.hasText(json)) {
            return null;
        }
        JSONObject jsonObject = JSON.parseObject(json);
        return jsonObject == null ? null : jsonObject.getString("openid");
    }
}
