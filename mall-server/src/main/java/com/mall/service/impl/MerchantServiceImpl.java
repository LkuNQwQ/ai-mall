package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.constant.MessageConstant;
import com.mall.constant.StatusConstant;
import com.mall.context.BaseContext;
import com.mall.dto.MerchantDTO;
import com.mall.dto.MerchantLoginDTO;
import com.mall.dto.MerchantPageQueryDTO;
import com.mall.dto.PasswordEditDTO;
import com.mall.entity.Merchant;
import com.mall.exception.BaseException;
import com.mall.mapper.MerchantMapper;
import com.mall.result.PageResult;
import com.mall.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * 商家后台账号管理服务实现（复用原 EmployeeServiceImpl 核心校验逻辑，升级至 MyBatis-Plus 分页与 Lambda 查询）
 */
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;

    @Override
    public Merchant login(MerchantLoginDTO loginDTO) {
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();

        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUsername, username));
        if (merchant == null) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        if (!encryptedPassword.equals(merchant.getPassword())) {
            throw new BaseException(MessageConstant.PASSWORD_ERROR);
        }
        if (StatusConstant.DISABLE.equals(merchant.getStatus())) {
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }
        return merchant;
    }

    @Override
    public void save(MerchantDTO merchantDTO) {
        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchant.setStatus(StatusConstant.ENABLE);
        merchant.setPassword(DigestUtils.md5DigestAsHex(
                StatusConstant.DEFAULT_PASSWORD.getBytes(StandardCharsets.UTF_8)));
        merchantMapper.insertWithAutoFill(merchant);
    }

    @Override
    public PageResult<Merchant> pageQuery(MerchantPageQueryDTO queryDTO) {
        Page<Merchant> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>()
                .like(StringUtils.hasText(queryDTO.getName()), Merchant::getName, queryDTO.getName())
                .orderByDesc(Merchant::getCreateTime);
        Page<Merchant> result = merchantMapper.selectPage(page, wrapper);
        // 返回列表时抹除密码密文，避免敏感信息外泄
        result.getRecords().forEach(item -> item.setPassword("******"));
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public void updateStatus(Integer status, Long id) {
        Merchant merchant = Merchant.builder().id(id).status(status).build();
        merchantMapper.updateByIdWithAutoFill(merchant);
    }

    @Override
    public Merchant getById(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant != null) {
            merchant.setPassword("******");
        }
        return merchant;
    }

    @Override
    public void update(MerchantDTO merchantDTO) {
        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchantMapper.updateByIdWithAutoFill(merchant);
    }

    @Override
    public void editPassword(PasswordEditDTO passwordEditDTO) {
        Long merchantId = BaseContext.getCurrentId();
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        String oldMd5 = DigestUtils.md5DigestAsHex(passwordEditDTO.getOldPassword().getBytes(StandardCharsets.UTF_8));
        if (!oldMd5.equals(merchant.getPassword())) {
            throw new BaseException(MessageConstant.PASSWORD_EDIT_FAILED);
        }
        String newMd5 = DigestUtils.md5DigestAsHex(passwordEditDTO.getNewPassword().getBytes(StandardCharsets.UTF_8));
        merchantMapper.updateByIdWithAutoFill(Merchant.builder().id(merchantId).password(newMd5).build());
    }
}
