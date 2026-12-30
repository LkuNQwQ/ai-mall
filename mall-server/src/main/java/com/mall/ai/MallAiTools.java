package com.mall.ai;

import com.alibaba.fastjson2.JSON;
import com.mall.context.BaseContext;
import com.mall.dto.OrdersPageQueryDTO;
import com.mall.dto.ShoppingCartDTO;
import com.mall.entity.Bundle;
import com.mall.result.PageResult;
import com.mall.service.BundleService;
import com.mall.service.OrderService;
import com.mall.service.ProductService;
import com.mall.service.ShoppingCartService;
import com.mall.vo.OrderVO;
import com.mall.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Spring AI 1.0 Function Calling 工具集（供大模型自主决策调用商城真实业务接口）
 * <p>通过 {@link ToolContext} 跨线程安全传递当前登录会员 ID，同时兼容同步 {@code call()} 与 SSE 流式 {@code stream()}。</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MallAiTools {

    public static final String CTX_USER_ID = "userId";

    private final ProductService productService;
    private final BundleService bundleService;
    private final OrderService orderService;
    private final ShoppingCartService shoppingCartService;

    @Tool(description = "按关键词和最高预算搜索商城在售商品，返回商品ID、名称、品牌、价格、库存、卖点及可选规格")
    public String searchProducts(
            @ToolParam(description = "搜索关键词，如耳机、机械键盘、显示器、充电宝等，可为空", required = false) String keyword,
            @ToolParam(description = "最高价格预算（单位：元），可为空", required = false) BigDecimal maxPrice) {
        log.info("[Spring AI Tool] searchProducts called: keyword={}, maxPrice={}", keyword, maxPrice);
        List<ProductVO> products = productService.searchOnSaleProducts(keyword, maxPrice);
        if (products.isEmpty()) {
            return "未检索到符合条件的在售商品。";
        }
        return JSON.toJSONString(products);
    }

    @Tool(description = "根据商品ID查询该商品的详细参数描述、价格、实时库存以及全部可选规格")
    public String getProductDetail(
            @ToolParam(description = "商品主键ID") Long productId) {
        log.info("[Spring AI Tool] getProductDetail called: productId={}", productId);
        ProductVO vo = productService.getByIdWithSpecs(productId);
        if (vo == null) {
            return "未找到 ID=" + productId + " 的商品信息。";
        }
        return JSON.toJSONString(vo);
    }

    @Tool(description = "查询商城当前热销的优惠组合套装列表，用于向用户推荐打包省钱方案")
    public String listHotBundles() {
        log.info("[Spring AI Tool] listHotBundles called");
        List<Bundle> bundles = bundleService.listHotOnSaleBundles(5);
        if (bundles.isEmpty()) {
            return "当前暂无上架的优惠组合套装。";
        }
        return JSON.toJSONString(bundles);
    }

    @Tool(description = "查询当前登录会员最近的商城订单，包含订单号、状态、实付金额、快递公司和物流单号")
    public String queryMyRecentOrders(ToolContext toolContext) {
        Long userId = resolveUserId(toolContext);
        if (userId == null) {
            return "当前用户尚未登录，无法查询个人订单。";
        }
        log.info("[Spring AI Tool] queryMyRecentOrders called: userId={}", userId);
        OrdersPageQueryDTO queryDTO = new OrdersPageQueryDTO();
        queryDTO.setPage(1);
        queryDTO.setPageSize(5);
        queryDTO.setUserId(userId);
        PageResult<OrderVO> page = orderService.conditionSearch(queryDTO);
        if (page.getRecords().isEmpty()) {
            return "当前会员暂无历史订单记录。";
        }
        return JSON.toJSONString(page.getRecords());
    }

    @Tool(description = "当用户明确要求加购某款商品时调用此工具，将商品加入当前登录用户的购物车")
    public String addProductToCart(
            @ToolParam(description = "要加入购物车的商品ID") Long productId,
            @ToolParam(description = "用户选择的商品规格，如星光黑/256GB，可为空", required = false) String productSpec,
            @ToolParam(description = "购买数量，默认 1", required = false) Integer quantity,
            ToolContext toolContext) {
        Long userId = resolveUserId(toolContext);
        if (userId == null) {
            return "当前用户尚未登录，请先登录后再加入购物车。";
        }
        log.info("[Spring AI Tool] addProductToCart called: userId={}, productId={}, spec={}, qty={}",
                userId, productId, productSpec, quantity);
        Long previousId = BaseContext.getCurrentId();
        try {
            BaseContext.setCurrentId(userId);
            ShoppingCartDTO dto = new ShoppingCartDTO();
            dto.setProductId(productId);
            dto.setProductSpec(productSpec);
            dto.setQuantity(quantity != null && quantity > 0 ? quantity : 1);
            shoppingCartService.add(dto);
            return "已成功将商品（ID=" + productId + "，数量=" + dto.getQuantity() + "）加入购物车！";
        } catch (Exception e) {
            return "加入购物车失败：" + e.getMessage();
        } finally {
            if (previousId == null) {
                BaseContext.removeCurrentId();
            } else {
                BaseContext.setCurrentId(previousId);
            }
        }
    }

    private Long resolveUserId(ToolContext toolContext) {
        if (toolContext != null && toolContext.getContext() != null) {
            Object val = toolContext.getContext().get(CTX_USER_ID);
            if (val instanceof Long id) {
                return id;
            }
            if (val instanceof Number num) {
                return num.longValue();
            }
        }
        return BaseContext.getCurrentId();
    }
}
