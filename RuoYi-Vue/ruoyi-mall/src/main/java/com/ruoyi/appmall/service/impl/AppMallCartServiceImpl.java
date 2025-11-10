package com.ruoyi.appmall.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.appmall.domain.AppMallCart;
import com.ruoyi.appmall.mapper.AppMallCartMapper;
import com.ruoyi.appmall.service.IAppMallCartService;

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
     * 新增购物车（如果已存在相同的商品+SKU，则更新数量）
     * 
     * @param appMallCart 购物车
     * @return 结果
     */
    @Override
    public int insertAppMallCart(AppMallCart appMallCart)
    {
        // 设置删除标志为0（未删除）
        if (appMallCart.getDelFlag() == null) {
            appMallCart.setDelFlag("0");
        }
        
        // 先检查购物车中是否已存在相同的商品和SKU
        AppMallCart existingCart = appMallCartMapper.selectAppMallCartByUserAndProductAndSku(appMallCart);
        
        if (existingCart != null) {
            // 如果已存在，更新数量（累加新添加的数量）
            Long newCount = existingCart.getCount() + appMallCart.getCount();
            existingCart.setCount(newCount);
            existingCart.setAmount(existingCart.getPrice().multiply(new java.math.BigDecimal(newCount)));
            existingCart.setUpdateTime(DateUtils.getNowDate());
            return appMallCartMapper.updateAppMallCart(existingCart);
        } else {
            // 如果不存在，新增购物车项
            appMallCart.setCreateTime(DateUtils.getNowDate());
            return appMallCartMapper.insertAppMallCart(appMallCart);
        }
    }
    
    /**
     * 根据用户ID、商品ID和SKU ID查询购物车项
     * 
     * @param appMallCart 购物车（包含userId、productId、skuId）
     * @return 购物车
     */
    @Override
    public AppMallCart selectAppMallCartByUserAndProductAndSku(AppMallCart appMallCart)
    {
        return appMallCartMapper.selectAppMallCartByUserAndProductAndSku(appMallCart);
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
