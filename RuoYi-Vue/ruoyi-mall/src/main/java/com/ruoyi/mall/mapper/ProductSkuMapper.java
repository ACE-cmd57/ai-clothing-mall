package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.ProductSku;

/**
 * 商品SKUMapper接口
 * 
 * @author wqq
 * @date 2025-10-27
 */
public interface ProductSkuMapper 
{
    /**
     * 查询商品SKU
     * 
     * @param skuId 商品SKU主键
     * @return 商品SKU
     */
    public ProductSku selectProductSkuBySkuId(Integer skuId);

    /**
     * 查询商品SKU列表
     * 
     * @param productSku 商品SKU
     * @return 商品SKU集合
     */
    public List<ProductSku> selectProductSkuList(ProductSku productSku);

    /**
     * 新增商品SKU
     * 
     * @param productSku 商品SKU
     * @return 结果
     */
    public int insertProductSku(ProductSku productSku);

    /**
     * 修改商品SKU
     * 
     * @param productSku 商品SKU
     * @return 结果
     */
    public int updateProductSku(ProductSku productSku);

    /**
     * 删除商品SKU
     * 
     * @param skuId 商品SKU主键
     * @return 结果
     */
    public int deleteProductSkuBySkuId(Integer skuId);

    /**
     * 批量删除商品SKU
     * 
     * @param skuIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProductSkuBySkuIds(Integer[] skuIds);
}
