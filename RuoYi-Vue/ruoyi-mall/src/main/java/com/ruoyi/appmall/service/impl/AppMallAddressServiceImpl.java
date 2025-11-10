package com.ruoyi.appmall.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.appmall.mapper.AppMallAddressMapper;
import com.ruoyi.appmall.domain.AppMallAddress;
import com.ruoyi.appmall.service.IAppMallAddressService;

/**
 * 用户收货地址Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-11-04
 */
@Service
public class AppMallAddressServiceImpl implements IAppMallAddressService 
{
    @Autowired
    private AppMallAddressMapper appMallAddressMapper;

    /**
     * 查询用户收货地址
     * 
     * @param adressId 用户收货地址主键
     * @return 用户收货地址
     */
    @Override
    public AppMallAddress selectAppMallAddressByAdressId(Long adressId)
    {
        return appMallAddressMapper.selectAppMallAddressByAdressId(adressId);
    }

    /**
     * 查询用户收货地址列表
     * 
     * @param appMallAddress 用户收货地址
     * @return 用户收货地址
     */
    @Override
    public List<AppMallAddress> selectAppMallAddressList(AppMallAddress appMallAddress)
    {
        return appMallAddressMapper.selectAppMallAddressList(appMallAddress);
    }

    /**
     * 新增用户收货地址
     * 
     * @param appMallAddress 用户收货地址
     * @return 结果
     */
    @Override
    @Transactional
    public int insertAppMallAddress(AppMallAddress appMallAddress)
    {
        // 如果设置为默认地址，先取消该用户的其他默认地址
        if (appMallAddress.getIsDefault() != null && appMallAddress.getIsDefault() == 1)
        {
            appMallAddressMapper.cancelDefaultByUserId(appMallAddress.getUserId());
        }
        return appMallAddressMapper.insertAppMallAddress(appMallAddress);
    }

    /**
     * 修改用户收货地址
     * 
     * @param appMallAddress 用户收货地址
     * @return 结果
     */
    @Override
    @Transactional
    public int updateAppMallAddress(AppMallAddress appMallAddress)
    {
        // 如果设置为默认地址，先取消该用户的其他默认地址
        if (appMallAddress.getIsDefault() != null && appMallAddress.getIsDefault() == 1)
        {
            // 获取原地址信息以获取userId
            AppMallAddress oldAddress = appMallAddressMapper.selectAppMallAddressByAdressId(appMallAddress.getAdressId());
            if (oldAddress != null)
            {
                appMallAddressMapper.cancelDefaultByUserId(oldAddress.getUserId());
            }
        }
        return appMallAddressMapper.updateAppMallAddress(appMallAddress);
    }

    /**
     * 批量删除用户收货地址
     * 
     * @param adressIds 需要删除的用户收货地址主键
     * @return 结果
     */
    @Override
    public int deleteAppMallAddressByAdressIds(Long[] adressIds)
    {
        return appMallAddressMapper.deleteAppMallAddressByAdressIds(adressIds);
    }

    /**
     * 删除用户收货地址信息
     * 
     * @param adressId 用户收货地址主键
     * @return 结果
     */
    @Override
    public int deleteAppMallAddressByAdressId(Long adressId)
    {
        return appMallAddressMapper.deleteAppMallAddressByAdressId(adressId);
    }

    /**
     * 设置默认地址
     * 
     * @param adressId 地址ID
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int setDefaultAddress(Long adressId, Long userId)
    {
        // 先取消该用户的所有默认地址
        appMallAddressMapper.cancelDefaultByUserId(userId);
        // 再设置新的默认地址
        return appMallAddressMapper.setDefaultAddress(adressId);
    }
}

