package com.ruoyi.mall.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.mall.domain.AppMallCart;
import com.ruoyi.mall.mapper.AppMallCartMapper;
import com.ruoyi.mall.service.IAppMallCartService;

/**
 * 购物车Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-31
 */
@Service
public class AppMallCartServiceImpl implements IAppMallCartService 
{
    @Autowired
    private AppMallCartMapper appMallCartMapper;

    /**
     * 查询购物车
     * 
     * @param cartId 购物车主键
     * @return 购物车
     */
    @Override
    public AppMallCart selectAppMallCartByCartId(Long cartId)
    {
        return appMallCartMapper.selectAppMallCartByCartId(cartId);
    }

    /**
     * 查询购物车列表
     * 
     * @param appMallCart 购物车
     * @return 购物车
     */
    @Override
    public List<AppMallCart> selectAppMallCartList(AppMallCart appMallCart)
    {
        return appMallCartMapper.selectAppMallCartList(appMallCart);
    }

    /**
     * 新增购物车
     * 如果购物车中已存在相同的商品（相同userId、productId、skuId），则增加数量，否则新增
     * 
     * @param appMallCart 购物车
     * @return 结果
     */
    @Override
    public int insertAppMallCart(AppMallCart appMallCart)
    {
        // 查询购物车中是否已存在相同的商品
        AppMallCart queryCart = new AppMallCart();
        queryCart.setUserId(appMallCart.getUserId());
        queryCart.setProductId(appMallCart.getProductId());
        queryCart.setSkuId(appMallCart.getSkuId());
        
        List<AppMallCart> existingCarts = appMallCartMapper.selectAppMallCartList(queryCart);
        
        if (existingCarts != null && !existingCarts.isEmpty()) {
            // 已存在相同商品，更新数量
            AppMallCart existingCart = existingCarts.get(0);
            Long existingCountValue = existingCart.getCount();
            Long addCountValue = appMallCart.getCount();
            long existingCount = existingCountValue == null ? 0L : existingCountValue;
            long addCount = addCountValue == null ? 1L : addCountValue;
            Long newCount = existingCount + addCount;
            existingCart.setCount(newCount);
            existingCart.setAmount(existingCart.getPrice().multiply(new java.math.BigDecimal(String.valueOf(newCount))));
            existingCart.setUpdateTime(DateUtils.getNowDate());
            return appMallCartMapper.updateAppMallCart(existingCart);
        } else {
            // 不存在，新增购物车项
            appMallCart.setCreateTime(DateUtils.getNowDate());
            return appMallCartMapper.insertAppMallCart(appMallCart);
        }
    }

    /**
     * 修改购物车
     * 
     * @param appMallCart 购物车
     * @return 结果
     */
    @Override
    public int updateAppMallCart(AppMallCart appMallCart)
    {
        appMallCart.setUpdateTime(DateUtils.getNowDate());
        return appMallCartMapper.updateAppMallCart(appMallCart);
    }

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的购物车主键
     * @return 结果
     */
    @Override
    public int deleteAppMallCartByCartIds(Long[] cartIds)
    {
        return appMallCartMapper.deleteAppMallCartByCartIds(cartIds);
    }

    /**
     * 删除购物车信息
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    @Override
    public int deleteAppMallCartByCartId(Long cartId)
    {
        return appMallCartMapper.deleteAppMallCartByCartId(cartId);
    }
}
