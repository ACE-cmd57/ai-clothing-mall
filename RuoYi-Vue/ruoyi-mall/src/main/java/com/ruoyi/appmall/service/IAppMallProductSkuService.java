package com.ruoyi.appmall.service;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallProductSku;

/**
 * 商品SKUService接口
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public interface IAppMallProductSkuService 
{
    /**
     * 查询商品SKU
     * 
     * @param skuId 商品SKU主键
     * @return 商品SKU
     */
    public AppMallProductSku selectAppMallProductSkuBySkuId(String skuId);

    /**
     * 查询商品SKU列表
     * 
     * @param appMallProductSku 商品SKU
     * @return 商品SKU集合
     */
    public List<AppMallProductSku> selectAppMallProductSkuList(AppMallProductSku appMallProductSku);

    /**
     * 新增商品SKU
     * 
     * @param appMallProductSku 商品SKU
     * @return 结果
     */
    public int insertAppMallProductSku(AppMallProductSku appMallProductSku);

    /**
     * 修改商品SKU
     * 
     * @param appMallProductSku 商品SKU
     * @return 结果
     */
    public int updateAppMallProductSku(AppMallProductSku appMallProductSku);

    /**
     * 批量删除商品SKU
     * 
     * @param skuIds 需要删除的商品SKU主键集合
     * @return 结果
     */
    public int deleteAppMallProductSkuBySkuIds(String[] skuIds);

    /**
     * 删除商品SKU信息
     * 
     * @param skuId 商品SKU主键
     * @return 结果
     */
    public int deleteAppMallProductSkuBySkuId(String skuId);
}
