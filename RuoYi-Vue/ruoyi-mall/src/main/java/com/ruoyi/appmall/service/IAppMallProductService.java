package com.ruoyi.appmall.service;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallProduct;

/**
 * 商品信息（SPU）Service接口
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public interface IAppMallProductService 
{
    /**
     * 查询商品信息（SPU）
     * 
     * @param productId 商品信息（SPU）主键
     * @return 商品信息（SPU）
     */
    public AppMallProduct selectAppMallProductByProductId(String productId);

    /**
     * 查询商品信息（SPU）列表
     * 
     * @param appMallProduct 商品信息（SPU）
     * @return 商品信息（SPU）集合
     */
    public List<AppMallProduct> selectAppMallProductList(AppMallProduct appMallProduct);

    /**
     * 新增商品信息（SPU）
     * 
     * @param appMallProduct 商品信息（SPU）
     * @return 结果
     */
    public int insertAppMallProduct(AppMallProduct appMallProduct);

    /**
     * 修改商品信息（SPU）
     * 
     * @param appMallProduct 商品信息（SPU）
     * @return 结果
     */
    public int updateAppMallProduct(AppMallProduct appMallProduct);

    /**
     * 批量删除商品信息（SPU）
     * 
     * @param productIds 需要删除的商品信息（SPU）主键集合
     * @return 结果
     */
    public int deleteAppMallProductByProductIds(String[] productIds);

    /**
     * 删除商品信息（SPU）信息
     * 
     * @param productId 商品信息（SPU）主键
     * @return 结果
     */
    public int deleteAppMallProductByProductId(String productId);
}
