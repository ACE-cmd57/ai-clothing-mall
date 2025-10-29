package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AppCategory;

/**
 * 商品分类 服务层
 * 
 * @author ruoyi
 */
public interface IAppCategoryService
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
     * 查询分类树形结构（包含子分类）
     * 
     * @return 分类树形结构
     */
    public List<AppCategory> selectCategoryTree();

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
     * 批量删除商品分类
     * 
     * @param ids 需要删除的商品分类主键集合
     * @return 结果
     */
    public int deleteAppCategoryByIds(Long[] ids);

    /**
     * 删除商品分类信息
     * 
     * @param id 商品分类主键
     * @return 结果
     */
    public int deleteAppCategoryById(Long id);
}

