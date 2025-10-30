package com.ruoyi.mall.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.AppProductMapper;
import com.ruoyi.mall.domain.AppProduct;
import com.ruoyi.mall.service.IAppProductService;
import com.ruoyi.common.core.text.Convert;

/**
 * 商品 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class AppProductServiceImpl implements IAppProductService
{
    @Autowired
    private AppProductMapper appProductMapper;

    /**
     * 查询商品
     * 
     * @param id 商品主键
     * @return 商品
     */
    @Override
    public AppProduct selectAppProductById(Long id)
    {
        return appProductMapper.selectAppProductById(id);
    }

    /**
     * 查询商品列表
     * 
     * @param appProduct 商品
     * @return 商品集合
     */
    @Override
    public List<AppProduct> selectAppProductList(AppProduct appProduct)
    {
        return appProductMapper.selectAppProductList(appProduct);
    }

    /**
     * 根据分类ID查询商品列表
     * 
     * @param categoryId 分类ID
     * @return 商品集合
     */
    @Override
    public List<AppProduct> selectProductsByCategoryId(Long categoryId)
    {
        return appProductMapper.selectProductsByCategoryId(categoryId);
    }

    /**
     * 新增商品
     * 
     * @param appProduct 商品
     * @return 结果
     */
    @Override
    public int insertAppProduct(AppProduct appProduct)
    {
        return appProductMapper.insertAppProduct(appProduct);
    }

    /**
     * 修改商品
     * 
     * @param appProduct 商品
     * @return 结果
     */
    @Override
    public int updateAppProduct(AppProduct appProduct)
    {
        return appProductMapper.updateAppProduct(appProduct);
    }

    /**
     * 批量删除商品
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    @Override
    public int deleteAppProductByIds(Long[] ids)
    {
        return appProductMapper.deleteAppProductByIds(ids);
    }

    /**
     * 删除商品信息
     * 
     * @param id 商品主键
     * @return 结果
     */
    @Override
    public int deleteAppProductById(Long id)
    {
        return appProductMapper.deleteAppProductById(id);
    }
}