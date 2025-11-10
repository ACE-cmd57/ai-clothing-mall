package com.ruoyi.mall.service.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.ProductCategoryMapper;
import com.ruoyi.mall.domain.ProductCategory;
import com.ruoyi.mall.service.IProductCategoryService;

/**
 * 商品分类Service业务层处理
 *
 * @author TLN
 * @date 2025-10-27
 */
@Service
public class ProductCategoryServiceImpl implements IProductCategoryService
{
    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    @Autowired
    private IProductCategoryService productCategoryService; // 注入自己（接口）
    /**
     * 查询商品分类
     *
     * @param categoryId 商品分类主键
     * @return 商品分类
     */
    @Override
    public ProductCategory selectProductCategoryByCategoryId(Integer categoryId)
    {
        return productCategoryMapper.selectProductCategoryByCategoryId(categoryId);
    }
    /**
     * 查询产品分类树结构信息
     *
     * @param category 产品分类信息
     * @return 产品分类树信息集合
     */
    @Override
    public List<TreeSelect> selectCategoryTreeList(ProductCategory category) {
        // 使用注入的 service（已经是代理对象）
        List<ProductCategory> categories = productCategoryService.selectProductCategoryList(category);
        return buildCategoryTreeSelect(categories);
    }

    /**
     * 构建前端所需要树结构
     *
     * @param categories 产品分类列表
     * @return 树结构列表
     */
    @Override
    public List<ProductCategory> buildCategoryTree(List<ProductCategory> categories)
    {
        List<ProductCategory> returnList = new ArrayList<ProductCategory>();
        List<Long> tempList = new ArrayList<Long>();
//        for (ProductCategory category : categories)
//        {
//            tempList.add(category.getCategoryId());
//        }
        for (ProductCategory category : categories)
        {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (category.getParentId() == 0)
            {
                recursionFn(categories, category);
                returnList.add(category);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = categories;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param categories 产品分类列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildCategoryTreeSelect(List<ProductCategory> categories)
    {
        List<ProductCategory> categoryTrees = buildCategoryTree(categories);
        return categoryTrees.stream().map(this::convertToTreeSelect).collect(Collectors.toList());
    }

    /**
     * 将ProductCategory转换为TreeSelect
     *
     * @param category 产品分类
     * @return TreeSelect对象
     */
    private TreeSelect convertToTreeSelect(ProductCategory category)
    {
        List<TreeSelect> children = null;
        if (category.getChildren() != null && !category.getChildren().isEmpty())
        {
            children = category.getChildren().stream().map(this::convertToTreeSelect).collect(Collectors.toList());
        }
        return new TreeSelect(category.getCategoryId(), category.getCategoryName(), children);
    }

    /**
     * 查询商品分类列表
     *
     * @param productCategory 商品分类
     * @return 商品分类
     */
    @Override
    public List<ProductCategory> selectProductCategoryList(ProductCategory productCategory)
    {
        return productCategoryMapper.selectProductCategoryList(productCategory);
    }

    /**
     * 新增商品分类
     *
     * @param productCategory 商品分类
     * @return 结果
     */
    @Override
    public int insertProductCategory(ProductCategory productCategory)
    {
        productCategory.setCreateTime(DateUtils.getNowDate());
        return productCategoryMapper.insertProductCategory(productCategory);
    }

    /**
     * 修改商品分类
     *
     * @param productCategory 商品分类
     * @return 结果
     */
    @Override
    public int updateProductCategory(ProductCategory productCategory)
    {
        productCategory.setUpdateTime(DateUtils.getNowDate());
        return productCategoryMapper.updateProductCategory(productCategory);
    }

    /**
     * 批量删除商品分类
     *
     * @param categoryIds 需要删除的商品分类主键
     * @return 结果
     */
    @Override
    public int deleteProductCategoryByCategoryIds(Integer[] categoryIds)
    {
        return productCategoryMapper.deleteProductCategoryByCategoryIds(categoryIds);
    }

    /**
     * 删除商品分类信息
     *
     * @param categoryId 商品分类主键
     * @return 结果
     */
    @Override
    public int deleteProductCategoryByCategoryId(Integer categoryId)
    {
        return productCategoryMapper.deleteProductCategoryByCategoryId(categoryId);
    }
    /**
     * 递归列表
     */
    private void recursionFn(List<ProductCategory> list, ProductCategory t)
    {
        // 得到子节点列表
        List<ProductCategory> childList = getChildList(list, t);
        t.setChildren(childList);
        for (ProductCategory tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<ProductCategory> getChildList(List<ProductCategory> list, ProductCategory t)
    {
        List<ProductCategory> tlist = new ArrayList<ProductCategory>();
        Iterator<ProductCategory> it = list.iterator();
        while (it.hasNext())
        {
            ProductCategory n = (ProductCategory) it.next();
            if (StringUtils.isNotNull(n.getParentId()) && n.getParentId().longValue() == t.getCategoryId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<ProductCategory> list, ProductCategory t)
    {
        return getChildList(list, t).size() > 0;
    }

}
