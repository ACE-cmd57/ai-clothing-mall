package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.AppCategoryMapper;
import com.ruoyi.system.domain.AppCategory;
import com.ruoyi.system.service.IAppCategoryService;

/**
 * 商品分类 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class AppCategoryServiceImpl implements IAppCategoryService
{
    @Autowired
    private AppCategoryMapper appCategoryMapper;

    /**
     * 查询商品分类
     * 
     * @param id 商品分类主键
     * @return 商品分类
     */
    @Override
    public AppCategory selectAppCategoryById(Long id)
    {
        return appCategoryMapper.selectAppCategoryById(id);
    }

    /**
     * 查询商品分类列表
     * 
     * @param appCategory 商品分类
     * @return 商品分类
     */
    @Override
    public List<AppCategory> selectAppCategoryList(AppCategory appCategory)
    {
        return appCategoryMapper.selectAppCategoryList(appCategory);
    }

    /**
     * 查询分类树形结构（包含子分类）
     * 
     * @return 分类树形结构
     */
    @Override
    public List<AppCategory> selectCategoryTree()
    {
        // 获取所有一级分类
        List<AppCategory> parentCategories = appCategoryMapper.selectParentCategories();
        
        // 为每个一级分类查询子分类
        for (AppCategory parent : parentCategories)
        {
            List<AppCategory> children = appCategoryMapper.selectCategoriesByParentId(parent.getId());
            parent.setSubcategories(children);
        }
        
        return parentCategories;
    }

    /**
     * 新增商品分类
     * 
     * @param appCategory 商品分类
     * @return 结果
     */
    @Override
    public int insertAppCategory(AppCategory appCategory)
    {
        return appCategoryMapper.insertAppCategory(appCategory);
    }

    /**
     * 修改商品分类
     * 
     * @param appCategory 商品分类
     * @return 结果
     */
    @Override
    public int updateAppCategory(AppCategory appCategory)
    {
        return appCategoryMapper.updateAppCategory(appCategory);
    }

    /**
     * 批量删除商品分类
     * 
     * @param ids 需要删除的商品分类主键
     * @return 结果
     */
    @Override
    public int deleteAppCategoryByIds(Long[] ids)
    {
        return appCategoryMapper.deleteAppCategoryByIds(ids);
    }

    /**
     * 删除商品分类信息
     * 
     * @param id 商品分类主键
     * @return 结果
     */
    @Override
    public int deleteAppCategoryById(Long id)
    {
        return appCategoryMapper.deleteAppCategoryById(id);
    }
}

