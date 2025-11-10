package com.ruoyi.appmall.service;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallProductCategory;

/**
 * 商品分类Service接口
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public interface IAppMallProductCategoryService 
{
    /**
     * 查询商品分类
     * 
     * @param categoryId 商品分类主键
     * @return 商品分类
     */
    public AppMallProductCategory selectAppMallProductCategoryByCategoryId(String categoryId);

    /**
     * 查询商品分类列表
     * 
     * @param appMallProductCategory 商品分类
     * @return 商品分类集合
     */
    public List<AppMallProductCategory> selectAppMallProductCategoryList(AppMallProductCategory appMallProductCategory);

    /**
     * 新增商品分类
     * 
     * @param appMallProductCategory 商品分类
     * @return 结果
     */
    public int insertAppMallProductCategory(AppMallProductCategory appMallProductCategory);

    /**
     * 修改商品分类
     * 
     * @param appMallProductCategory 商品分类
     * @return 结果
     */
    public int updateAppMallProductCategory(AppMallProductCategory appMallProductCategory);

    /**
     * 批量删除商品分类
     * 
     * @param categoryIds 需要删除的商品分类主键集合
     * @return 结果
     */
    public int deleteAppMallProductCategoryByCategoryIds(String[] categoryIds);

    /**
     * 删除商品分类信息
     * 
     * @param categoryId 商品分类主键
     * @return 结果
     */
    public int deleteAppMallProductCategoryByCategoryId(String categoryId);
}
