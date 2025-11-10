package com.ruoyi.appmall.mapper;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallOrderDetail;

/**
 * 订单明细Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-29
 */
public interface AppMallOrderDetailMapper 
{
    /**
     * 查询订单明细
     * 
     * @param detailId 订单明细主键
     * @return 订单明细
     */
    public AppMallOrderDetail selectOrderDetailByDetailId(Long detailId);

    /**
     * 查询订单明细列表
     * 
     * @param orderDetail 订单明细
     * @return 订单明细集合
     */
    public List<AppMallOrderDetail> selectOrderDetailList(AppMallOrderDetail orderDetail);

    /**
     * 新增订单明细
     * 
     * @param orderDetail 订单明细
     * @return 结果
     */
    public int insertOrderDetail(AppMallOrderDetail orderDetail);

    /**
     * 修改订单明细
     * 
     * @param orderDetail 订单明细
     * @return 结果
     */
    public int updateOrderDetail(AppMallOrderDetail orderDetail);

    /**
     * 删除订单明细
     * 
     * @param detailId 订单明细主键
     * @return 结果
     */
    public int deleteOrderDetailByDetailId(Long detailId);

    /**
     * 批量删除订单明细
     * 
     * @param detailIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteOrderDetailByDetailIds(Long[] detailIds);
}

