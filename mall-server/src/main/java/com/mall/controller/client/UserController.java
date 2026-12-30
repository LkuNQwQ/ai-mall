package com.mall.controller.client;

import com.mall.constant.JwtClaimsConstant;
import com.mall.context.BaseContext;
import com.mall.dto.UserLoginDTO;
import com.mall.entity.User;
import com.mall.properties.JwtProperties;
import com.mall.result.Result;
import com.mall.service.UserService;
import com.mall.utils.JwtUtil;
import com.mall.vo.UserLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端 - 会员登录与个人信息接口
 */
@RestController
@RequestMapping("/client/user")
@Tag(name = "客户端-会员认证")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtProperties jwtProperties;

    @PostMapping("/login")
    @Operation(summary = "客户端会员登录", description = "支持微信小程序 code 登录及 H5 手机号快捷登录，首次登录自动完成注册")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO loginDTO) {
        User user = userService.login(loginDTO);
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);
        UserLoginVO vo = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .name(user.getName())
                .token(token)
                .build();
        return Result.success(vo);
    }

    @GetMapping("/profile")
    @Operation(summary = "查询当前登录会员个人资料")
    public Result<User> profile() {
        return Result.success(userService.getById(BaseContext.getCurrentId()));
    }
}
