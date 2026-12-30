package com.mall.controller.merchant;

import com.mall.constant.JwtClaimsConstant;
import com.mall.dto.MerchantDTO;
import com.mall.dto.MerchantLoginDTO;
import com.mall.dto.MerchantPageQueryDTO;
import com.mall.dto.PasswordEditDTO;
import com.mall.entity.Merchant;
import com.mall.properties.JwtProperties;
import com.mall.result.PageResult;
import com.mall.result.Result;
import com.mall.service.MerchantService;
import com.mall.utils.JwtUtil;
import com.mall.vo.MerchantLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 商家端 - 后台账号与运营人员管理接口
 */
@RestController
@RequestMapping("/merchant/account")
@Tag(name = "商家端-账号与人员管理")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final JwtProperties jwtProperties;

    @PostMapping("/login")
    @Operation(summary = "商家后台登录", description = "校验账号密码后签发商家端独立 JWT 令牌")
    public Result<MerchantLoginVO> login(@RequestBody MerchantLoginDTO loginDTO) {
        Merchant merchant = merchantService.login(loginDTO);
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.MERCHANT_ID, merchant.getId());
        claims.put(JwtClaimsConstant.USERNAME, merchant.getUsername());
        String token = JwtUtil.createJWT(
                jwtProperties.getMerchantSecretKey(),
                jwtProperties.getMerchantTtl(),
                claims);
        MerchantLoginVO vo = MerchantLoginVO.builder()
                .id(merchant.getId())
                .username(merchant.getUsername())
                .name(merchant.getName())
                .token(token)
                .build();
        return Result.success(vo);
    }

    @PostMapping("/logout")
    @Operation(summary = "商家退出登录")
    public Result<Void> logout() {
        return Result.success();
    }

    @PostMapping
    @Operation(summary = "新增运营账号", description = "新建商家后台账号，初始密码默认为 123456")
    public Result<Void> save(@RequestBody MerchantDTO merchantDTO) {
        merchantService.save(merchantDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询商家账号列表")
    public Result<PageResult<Merchant>> page(MerchantPageQueryDTO queryDTO) {
        return Result.success(merchantService.pageQuery(queryDTO));
    }

    @PostMapping("/status/{status}")
    @Operation(summary = "启用或禁用运营账号")
    public Result<Void> updateStatus(@PathVariable Integer status, @RequestParam Long id) {
        merchantService.updateStatus(status, id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 查询账号详情")
    public Result<Merchant> getById(@PathVariable Long id) {
        return Result.success(merchantService.getById(id));
    }

    @PutMapping
    @Operation(summary = "修改运营账号信息")
    public Result<Void> update(@RequestBody MerchantDTO merchantDTO) {
        merchantService.update(merchantDTO);
        return Result.success();
    }

    @PutMapping("/editPassword")
    @Operation(summary = "修改当前登录商家密码")
    public Result<Void> editPassword(@RequestBody PasswordEditDTO passwordEditDTO) {
        merchantService.editPassword(passwordEditDTO);
        return Result.success();
    }
}
