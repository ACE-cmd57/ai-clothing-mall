package com.ruoyi.appmall.mapper;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallAddress;

/**
 * 用户收货地址Mapper接口
 * 
 * @author ruoyi
 * @date 2025-11-04
 */
public interface AppMallAddressMapper 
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
     * 删除用户收货地址
     * 
     * @param adressId 用户收货地址主键
     * @return 结果
     */
    public int deleteAppMallAddressByAdressId(Long adressId);

    /**
     * 批量删除用户收货地址
     * 
     * @param adressIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAppMallAddressByAdressIds(Long[] adressIds);

    /**
     * 取消用户的所有默认地址
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int cancelDefaultByUserId(Long userId);

    /**
     * 设置默认地址
     * 
     * @param adressId 地址ID
     * @return 结果
     */
    public int setDefaultAddress(Long adressId);
}

