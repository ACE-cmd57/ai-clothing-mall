package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AppProduct;

/**
 * 商品 服务层
 * 
 * @author ruoyi
 */
public interface IAppProductService
{
    /**
     * 查询商品
     * 
     * @param id 商品主键
     * @return 商品
     */
    public AppProduct selectAppProductById(Long id);

    /**
     * 查询商品列表
     * 
     * @param appProduct 商品
     * @return 商品集合
     */
    public List<AppProduct> selectAppProductList(AppProduct appProduct);

    /**
     * 根据分类ID查询商品列表
     * 
     * @param categoryId 分类ID
     * @return 商品集合
     */
    public List<AppProduct> selectProductsByCategoryId(Long categoryId);

    /**
     * 新增商品
     * 
     * @param appProduct 商品
     * @return 结果
     */
    public int insertAppProduct(AppProduct appProduct);

    /**
     * 修改商品
     * 
     * @param appProduct 商品
     * @return 结果
     */
    public int updateAppProduct(AppProduct appProduct);

    /**
     * 批量删除商品
     * 
     * @param ids 需要删除的商品主键集合
     * @return 结果
     */
    public int deleteAppProductByIds(Long[] ids);

    /**
     * 删除商品信息
     * 
     * @param id 商品主键
     * @return 结果
     */
    public int deleteAppProductById(Long id);
}

