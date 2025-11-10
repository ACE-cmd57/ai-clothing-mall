package com.ruoyi.appmall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.appmall.mapper.AppMallProductSkuMapper;
import com.ruoyi.appmall.domain.AppMallProductSku;
import com.ruoyi.appmall.service.IAppMallProductSkuService;

/**
 * 商品SKUService业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@Service
public class AppMallProductSkuServiceImpl implements IAppMallProductSkuService 
{
    @Autowired
    private AppMallProductSkuMapper appMallProductSkuMapper;

    /**
     * 查询商品SKU
     * 
     * @param skuId 商品SKU主键
     * @return 商品SKU
     */
    @Override
    public AppMallProductSku selectAppMallProductSkuBySkuId(String skuId)
    {
        return appMallProductSkuMapper.selectAppMallProductSkuBySkuId(skuId);
    }

    /**
     * 查询商品SKU列表
     * 
     * @param appMallProductSku 商品SKU
     * @return 商品SKU
     */
    @Override
    public List<AppMallProductSku> selectAppMallProductSkuList(AppMallProductSku appMallProductSku)
    {
        return appMallProductSkuMapper.selectAppMallProductSkuList(appMallProductSku);
    }

    /**
     * 新增商品SKU
     * 
     * @param appMallProductSku 商品SKU
     * @return 结果
     */
    @Override
    public int insertAppMallProductSku(AppMallProductSku appMallProductSku)
    {
        appMallProductSku.setCreateTime(DateUtils.getNowDate());
        return appMallProductSkuMapper.insertAppMallProductSku(appMallProductSku);
    }

    /**
     * 修改商品SKU
     * 
     * @param appMallProductSku 商品SKU
     * @return 结果
     */
    @Override
    public int updateAppMallProductSku(AppMallProductSku appMallProductSku)
    {
        appMallProductSku.setUpdateTime(DateUtils.getNowDate());
        return appMallProductSkuMapper.updateAppMallProductSku(appMallProductSku);
    }

    /**
     * 批量删除商品SKU
     * 
     * @param skuIds 需要删除的商品SKU主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductSkuBySkuIds(String[] skuIds)
    {
        return appMallProductSkuMapper.deleteAppMallProductSkuBySkuIds(skuIds);
    }

    /**
     * 删除商品SKU信息
     * 
     * @param skuId 商品SKU主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductSkuBySkuId(String skuId)
    {
        return appMallProductSkuMapper.deleteAppMallProductSkuBySkuId(skuId);
    }
}
