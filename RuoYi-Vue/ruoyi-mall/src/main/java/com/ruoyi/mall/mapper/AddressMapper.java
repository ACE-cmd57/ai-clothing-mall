package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.Address;

/**
 * 用户收货地址（省市区合并）Mapper接口
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public interface AddressMapper
{
    /**
     * 查询用户收货地址（省市区合并）
     *
     * @param id 用户收货地址（省市区合并）主键
     * @return 用户收货地址（省市区合并）
     */
    public Address selectMallAddressById(Long id);

    /**
     * 查询用户收货地址（省市区合并）列表
     *
     * @param mallAddress 用户收货地址（省市区合并）
     * @return 用户收货地址（省市区合并）集合
     */
    public List<Address> selectMallAddressList(Address mallAddress);

    /**
     * 新增用户收货地址（省市区合并）
     *
     * @param mallAddress 用户收货地址（省市区合并）
     * @return 结果
     */
    public int insertMallAddress(Address mallAddress);

    /**
     * 修改用户收货地址（省市区合并）
     *
     * @param mallAddress 用户收货地址（省市区合并）
     * @return 结果
     */
    public int updateMallAddress(Address mallAddress);

    /**
     * 删除用户收货地址（省市区合并）
     *
     * @param id 用户收货地址（省市区合并）主键
     * @return 结果
     */
    public int deleteMallAddressById(Long id);

    /**
     * 批量删除用户收货地址（省市区合并）
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMallAddressByIds(Long[] ids);
}
