package com.ruoyi.appmall.mapper;

import java.util.List;

import com.ruoyi.appmall.domain.AppMallProductSku;

/**
 * 商品SKUMapper接口
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public interface AppMallProductSkuMapper 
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
     * 删除商品SKU
     * 
     * @param skuId 商品SKU主键
     * @return 结果
     */
    public int deleteAppMallProductSkuBySkuId(String skuId);

    /**
     * 批量删除商品SKU
     * 
     * @param skuIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAppMallProductSkuBySkuIds(String[] skuIds);

    /**
     * 减少SKU库存（原子操作）
     * 
     * @param skuId SKU ID
     * @param count 减少的数量
     * @return 更新的行数，如果库存不足则返回0
     */
    public int decreaseStock(String skuId, Long count);

    /**
     * 增加SKU库存（恢复库存）
     * 
     * @param skuId SKU ID
     * @param count 增加的数量
     * @return 更新的行数
     */
    public int increaseStock(String skuId, Long count);
}
