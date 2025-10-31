package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.AppMallCartMapper;
import com.ruoyi.mall.domain.AppMallCart;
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
     * 
     * @param appMallCart 购物车
     * @return 结果
     */
    @Override
    public int insertAppMallCart(AppMallCart appMallCart)
    {
        appMallCart.setCreateTime(DateUtils.getNowDate());
        return appMallCartMapper.insertAppMallCart(appMallCart);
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
