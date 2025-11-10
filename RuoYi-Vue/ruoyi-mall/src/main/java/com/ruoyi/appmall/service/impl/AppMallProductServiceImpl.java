package com.ruoyi.appmall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.appmall.mapper.AppMallProductMapper;
import com.ruoyi.appmall.domain.AppMallProduct;
import com.ruoyi.appmall.service.IAppMallProductService;

/**
 * 商品信息（SPU）Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@Service
public class AppMallProductServiceImpl implements IAppMallProductService 
{
    @Autowired
    private AppMallProductMapper appMallProductMapper;

    /**
     * 查询商品信息（SPU）
     * 
     * @param productId 商品信息（SPU）主键
     * @return 商品信息（SPU）
     */
    @Override
    public AppMallProduct selectAppMallProductByProductId(String productId)
    {
        return appMallProductMapper.selectAppMallProductByProductId(productId);
    }

    /**
     * 查询商品信息（SPU）列表
     * 
     * @param appMallProduct 商品信息（SPU）
     * @return 商品信息（SPU）
     */
    @Override
    public List<AppMallProduct> selectAppMallProductList(AppMallProduct appMallProduct)
    {
        return appMallProductMapper.selectAppMallProductList(appMallProduct);
    }

    /**
     * 新增商品信息（SPU）
     * 
     * @param appMallProduct 商品信息（SPU）
     * @return 结果
     */
    @Override
    public int insertAppMallProduct(AppMallProduct appMallProduct)
    {
        appMallProduct.setCreateTime(DateUtils.getNowDate());
        return appMallProductMapper.insertAppMallProduct(appMallProduct);
    }

    /**
     * 修改商品信息（SPU）
     * 
     * @param appMallProduct 商品信息（SPU）
     * @return 结果
     */
    @Override
    public int updateAppMallProduct(AppMallProduct appMallProduct)
    {
        appMallProduct.setUpdateTime(DateUtils.getNowDate());
        return appMallProductMapper.updateAppMallProduct(appMallProduct);
    }

    /**
     * 批量删除商品信息（SPU）
     * 
     * @param productIds 需要删除的商品信息（SPU）主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductByProductIds(String[] productIds)
    {
        return appMallProductMapper.deleteAppMallProductByProductIds(productIds);
    }

    /**
     * 删除商品信息（SPU）信息
     * 
     * @param productId 商品信息（SPU）主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductByProductId(String productId)
    {
        return appMallProductMapper.deleteAppMallProductByProductId(productId);
    }
}
