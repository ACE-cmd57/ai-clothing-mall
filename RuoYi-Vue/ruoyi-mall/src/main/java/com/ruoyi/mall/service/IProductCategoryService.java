package com.ruoyi.mall.service;

import java.util.List;

import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.mall.domain.ProductCategory;

/**
 * 商品分类Service接口
 *
 * @author TLN
 * @date 2025-10-27
 */
public interface IProductCategoryService
{
    /**
     * 查询商品分类
     *
     * @param categoryId 商品分类主键
     * @return 商品分类
     */
    public ProductCategory selectProductCategoryByCategoryId(Integer categoryId);
    /**
     * 查询产品分类树结构信息
     *
     * @param category 产品分类信息
     * @return 产品分类树信息集合
     */
    public List<TreeSelect> selectCategoryTreeList(ProductCategory category);

    /**
     * 构建前端所需要树结构
     *
     * @param categories 产品分类列表
     * @return 树结构列表
     */
    public List<ProductCategory> buildCategoryTree(List<ProductCategory> categories);

    /**
     * 构建前端所需要下拉树结构
     *
     * @param categories 产品分类列表
     * @return 下拉树结构列表
     */
    public List<TreeSelect> buildCategoryTreeSelect(List<ProductCategory> categories);

    /**
     * 查询商品分类列表
     *
     * @param productCategory 商品分类
     * @return 商品分类集合
     */
    public List<ProductCategory> selectProductCategoryList(ProductCategory productCategory);

    /**
     * 新增商品分类
     *
     * @param productCategory 商品分类
     * @return 结果
     */
    public int insertProductCategory(ProductCategory productCategory);

    /**
     * 修改商品分类
     *
     * @param productCategory 商品分类
     * @return 结果
     */
    public int updateProductCategory(ProductCategory productCategory);

    /**
     * 批量删除商品分类
     *
     * @param categoryIds 需要删除的商品分类主键集合
     * @return 结果
     */
    public int deleteProductCategoryByCategoryIds(Integer[] categoryIds);

    /**
     * 删除商品分类信息
     *
     * @param categoryId 商品分类主键
     * @return 结果
     */
    public int deleteProductCategoryByCategoryId(Integer categoryId);
}
