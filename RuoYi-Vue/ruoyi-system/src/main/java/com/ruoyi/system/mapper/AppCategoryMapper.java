package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.AppCategory;

/**
 * 商品分类 数据层
 * 
 * @author ruoyi
 */
public interface AppCategoryMapper
{
    /**
     * 查询商品分类
     * 
     * @param id 商品分类主键
     * @return 商品分类
     */
    public AppCategory selectAppCategoryById(Long id);

    /**
     * 查询商品分类列表
     * 
     * @param appCategory 商品分类
     * @return 商品分类集合
     */
    public List<AppCategory> selectAppCategoryList(AppCategory appCategory);

    /**
     * 查询所有一级分类
     * 
     * @return 一级分类集合
     */
    public List<AppCategory> selectParentCategories();

    /**
     * 根据父级ID查询子分类列表
     * 
     * @param parentId 父级ID
     * @return 子分类集合
     */
    public List<AppCategory> selectCategoriesByParentId(Long parentId);

    /**
     * 新增商品分类
     * 
     * @param appCategory 商品分类
     * @return 结果
     */
    public int insertAppCategory(AppCategory appCategory);

    /**
     * 修改商品分类
     * 
     * @param appCategory 商品分类
     * @return 结果
     */
    public int updateAppCategory(AppCategory appCategory);

    /**
     * 删除商品分类
     * 
     * @param id 商品分类主键
     * @return 结果
     */
    public int deleteAppCategoryById(Long id);

    /**
     * 批量删除商品分类
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAppCategoryByIds(Long[] ids);
}

