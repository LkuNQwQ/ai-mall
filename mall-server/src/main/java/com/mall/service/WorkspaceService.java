package com.mall.service;

import com.mall.vo.BusinessDataVO;
import com.mall.vo.OrderOverViewVO;
import com.mall.vo.ProductOverViewVO;

import java.time.LocalDateTime;

/**
 * 商家端工作台运营总览服务接口
 */
public interface WorkspaceService {

    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    OrderOverViewVO getOrderOverView();

    ProductOverViewVO getProductOverView();

    ProductOverViewVO getBundleOverView();
}
