package com.ruoyi.appmall.service;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallAddress;

/**
 * 用户收货地址Service接口
 * 
 * @author ruoyi
 * @date 2025-11-04
 */
public interface IAppMallAddressService 
{
    /**
     * 查询用户收货地址
     * 
     * @param adressId 用户收货地址主键
     * @return 用户收货地址
     */
    public AppMallAddress selectAppMallAddressByAdressId(Long adressId);

    /**
     * 查询用户收货地址列表
     * 
     * @param appMallAddress 用户收货地址
     * @return 用户收货地址集合
     */
    public List<AppMallAddress> selectAppMallAddressList(AppMallAddress appMallAddress);

    /**
     * 新增用户收货地址
     * 
     * @param appMallAddress 用户收货地址
     * @return 结果
     */
    public int insertAppMallAddress(AppMallAddress appMallAddress);

    /**
     * 修改用户收货地址
     * 
     * @param appMallAddress 用户收货地址
     * @return 结果
     */
    public int updateAppMallAddress(AppMallAddress appMallAddress);

    /**
     * 批量删除用户收货地址
     * 
     * @param adressIds 需要删除的用户收货地址主键集合
     * @return 结果
     */
    public int deleteAppMallAddressByAdressIds(Long[] adressIds);

    /**
     * 删除用户收货地址信息
     * 
     * @param adressId 用户收货地址主键
     * @return 结果
     */
    public int deleteAppMallAddressByAdressId(Long adressId);

    /**
     * 设置默认地址
     * 
     * @param adressId 地址ID
     * @return 结果
     */
    public int setDefaultAddress(Long adressId, Long userId);
}

