package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.AddressMapper;
import com.ruoyi.mall.domain.Address;
import com.ruoyi.mall.service.IAddressService;

/**
 * 用户收货地址（省市区合并）Service业务层处理
 *
 * @author chenziyi
 * @date 2025-10-28
 */
@Service
public class AddressServiceImpl implements IAddressService
{
    @Autowired
    private AddressMapper mallAddressMapper;

    /**
     * 查询用户收货地址（省市区合并）
     *
     * @param id 用户收货地址（省市区合并）主键
     * @return 用户收货地址（省市区合并）
     */
    @Override
    public Address selectMallAddressById(Long id)
    {
        return mallAddressMapper.selectMallAddressById(id);
    }

    /**
     * 查询用户收货地址（省市区合并）列表
     *
     * @param mallAddress 用户收货地址（省市区合并）
     * @return 用户收货地址（省市区合并）
     */
    @Override
    public List<Address> selectMallAddressList(Address mallAddress)
    {
        return mallAddressMapper.selectMallAddressList(mallAddress);
    }

    /**
     * 新增用户收货地址（省市区合并）
     *
     * @param mallAddress 用户收货地址（省市区合并）
     * @return 结果
     */
    @Override
    public int insertMallAddress(Address mallAddress)
    {
        mallAddress.setCreateTime(DateUtils.getNowDate());
        return mallAddressMapper.insertMallAddress(mallAddress);
    }

    /**
     * 修改用户收货地址（省市区合并）
     *
     * @param mallAddress 用户收货地址（省市区合并）
     * @return 结果
     */
    @Override
    public int updateMallAddress(Address mallAddress)
    {
        mallAddress.setUpdateTime(DateUtils.getNowDate());
        return mallAddressMapper.updateMallAddress(mallAddress);
    }

    /**
     * 批量删除用户收货地址（省市区合并）
     *
     * @param ids 需要删除的用户收货地址（省市区合并）主键
     * @return 结果
     */
    @Override
    public int deleteMallAddressByIds(Long[] ids)
    {
        return mallAddressMapper.deleteMallAddressByIds(ids);
    }

    /**
     * 删除用户收货地址（省市区合并）信息
     *
     * @param id 用户收货地址（省市区合并）主键
     * @return 结果
     */
    @Override
    public int deleteMallAddressById(Long id)
    {
        return mallAddressMapper.deleteMallAddressById(id);
    }
}
