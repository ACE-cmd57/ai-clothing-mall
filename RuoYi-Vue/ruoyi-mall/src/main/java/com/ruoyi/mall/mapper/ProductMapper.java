package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.Product;
import org.apache.ibatis.annotations.Param;

/**
 * 商品信息（SPU）Mapper接口
 *
 * @author TLN
 * @date 2025-10-27
 */
public interface ProductMapper
{
    /**
     * 查询商品信息（SPU）
     *
     * @param productId 商品信息（SPU）主键
     * @return 商品信息（SPU）
     */
    public Product selectProductByProductId(Integer productId);

    /**
     * 查询商品信息（SPU）列表
     *
     * @param product 商品信息（SPU）
     * @return 商品信息（SPU）集合
     */
    public List<Product> selectProductList(Product product);

    /**
     * 新增商品信息（SPU）
     *
     * @param product 商品信息（SPU）
     * @return 结果
     */
    public int insertProduct(Product product);

    /**
     * 修改商品信息（SPU）
     *
     * @param product 商品信息（SPU）
     * @return 结果
     */
    public int updateProduct(Product product);
    /**
     * 批量更新商品状态
     *
     * @param productIds 商品ID列表
     * @param status 目标状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("productIds") List<Long> productIds, @Param("status") Integer status);
    /**
     * 删除商品信息（SPU）
     *
     * @param productId 商品信息（SPU）主键
     * @return 结果
     */
    public int deleteProductByProductId(Integer productId);

    /**
     * 批量删除商品信息（SPU）
     *
     * @param productIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProductByProductIds(Integer[] productIds);
}
