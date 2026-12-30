package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.BundleProduct;
import com.mall.vo.BundleProductItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 组合套装-商品关联持久层接口
 */
@Mapper
public interface BundleProductMapper extends BaseMapper<BundleProduct> {

    /**
     * 查询指定组合套装包含的商品简览列表
     */
    @Select("SELECT bp.product_id AS productId, bp.name, bp.copies, p.image, p.description " +
            "FROM bundle_product bp LEFT JOIN product p ON bp.product_id = p.id " +
            "WHERE bp.bundle_id = #{bundleId}")
    List<BundleProductItemVO> getProductItemsByBundleId(@Param("bundleId") Long bundleId);
}
