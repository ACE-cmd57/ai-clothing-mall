package com.ruoyi.appmall.service;

import java.util.List;

import com.ruoyi.appmall.domain.AppMallCart;

/**
 * 购物车Service接口
 * 
 * @author ruoyi
 * @date 2025-10-31
 */
public interface IAppMallCartService 
{
    /**
     * 查询购物车
     * 
     * @param cartId 购物车主键
     * @return 购物车
     */
    public AppMallCart selectAppMallCartByCartId(Long cartId);

    /**
     * 查询购物车列表
     * 
     * @param appMallCart 购物车
     * @return 购物车集合
     */
    public List<AppMallCart> selectAppMallCartList(AppMallCart appMallCart);

    /**
     * 根据用户ID、商品ID和SKU ID查询购物车项
     * 
     * @param appMallCart 购物车（包含userId、productId、skuId）
     * @return 购物车
     */
    public AppMallCart selectAppMallCartByUserAndProductAndSku(AppMallCart appMallCart);

    /**
     * 新增购物车
     * 
     * @param appMallCart 购物车
     * @return 结果
     */
    public int insertAppMallCart(AppMallCart appMallCart);

    /**
     * 修改购物车
     * 
     * @param appMallCart 购物车
     * @return 结果
     */
    public int updateAppMallCart(AppMallCart appMallCart);

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的购物车主键集合
     * @return 结果
     */
    public int deleteAppMallCartByCartIds(Long[] cartIds);

    /**
     * 删除购物车信息
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    public int deleteAppMallCartByCartId(Long cartId);
}
