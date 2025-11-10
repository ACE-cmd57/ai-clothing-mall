package com.ruoyi.appmall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.appmall.mapper.AppMallProductCategoryMapper;
import com.ruoyi.appmall.domain.AppMallProductCategory;
import com.ruoyi.appmall.service.IAppMallProductCategoryService;

/**
 * 商品分类Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@Service
public class AppMallProductCategoryServiceImpl implements IAppMallProductCategoryService 
{
    @Autowired
    private AppMallProductCategoryMapper appMallProductCategoryMapper;

    /**
     * 查询商品分类
     * 
     * @param categoryId 商品分类主键
     * @return 商品分类
     */
    @Override
    public AppMallProductCategory selectAppMallProductCategoryByCategoryId(String categoryId)
    {
        return appMallProductCategoryMapper.selectAppMallProductCategoryByCategoryId(categoryId);
    }

    /**
     * 查询商品分类列表
     * 
     * @param appMallProductCategory 商品分类
     * @return 商品分类
     */
    @Override
    public List<AppMallProductCategory> selectAppMallProductCategoryList(AppMallProductCategory appMallProductCategory)
    {
        return appMallProductCategoryMapper.selectAppMallProductCategoryList(appMallProductCategory);
    }

    /**
     * 新增商品分类
     * 
     * @param appMallProductCategory 商品分类
     * @return 结果
     */
    @Override
    public int insertAppMallProductCategory(AppMallProductCategory appMallProductCategory)
    {
        appMallProductCategory.setCreateTime(DateUtils.getNowDate());
        return appMallProductCategoryMapper.insertAppMallProductCategory(appMallProductCategory);
    }

    /**
     * 修改商品分类
     * 
     * @param appMallProductCategory 商品分类
     * @return 结果
     */
    @Override
    public int updateAppMallProductCategory(AppMallProductCategory appMallProductCategory)
    {
        appMallProductCategory.setUpdateTime(DateUtils.getNowDate());
        return appMallProductCategoryMapper.updateAppMallProductCategory(appMallProductCategory);
    }

    /**
     * 批量删除商品分类
     * 
     * @param categoryIds 需要删除的商品分类主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductCategoryByCategoryIds(String[] categoryIds)
    {
        return appMallProductCategoryMapper.deleteAppMallProductCategoryByCategoryIds(categoryIds);
    }

    /**
     * 删除商品分类信息
     * 
     * @param categoryId 商品分类主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductCategoryByCategoryId(String categoryId)
    {
        return appMallProductCategoryMapper.deleteAppMallProductCategoryByCategoryId(categoryId);
    }
}
