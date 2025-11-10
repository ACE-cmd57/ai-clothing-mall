package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.OrderDetailMapper;
import com.ruoyi.mall.domain.OrderDetail;
import com.ruoyi.mall.service.IOrderDetailService;

/**
 * 订单明细Service业务层处理
 *
 * @author chenziyi
 * @date 2025-10-28
 */
@Service
public class OrderDetailServiceImpl implements IOrderDetailService
{
    @Autowired
    private OrderDetailMapper orderDetailMapper;

    /**
     * 查询订单明细
     *
     * @param detailId 订单明细主键
     * @return 订单明细
     */
    @Override
    public OrderDetail selectMallOrderDetailByDetailId(Long detailId)
    {
        return orderDetailMapper.selectMallOrderDetailByDetailId(detailId);
    }

    /**
     * 查询订单明细列表
     *
     * @param orderDetail 订单明细
     * @return 订单明细
     */
    @Override
    public List<OrderDetail> selectMallOrderDetailList(OrderDetail orderDetail)
    {
        return orderDetailMapper.selectMallOrderDetailList(orderDetail);
    }

    /**
     * 新增订单明细
     *
     * @param orderDetail 订单明细
     * @return 结果
     */
    @Override
    public int insertMallOrderDetail(OrderDetail orderDetail)
    {
        orderDetail.setCreateTime(DateUtils.getNowDate());
        return orderDetailMapper.insertMallOrderDetail(orderDetail);
    }

    /**
     * 修改订单明细
     *
     * @param orderDetail 订单明细
     * @return 结果
     */
    @Override
    public int updateMallOrderDetail(OrderDetail orderDetail)
    {
        orderDetail.setUpdateTime(DateUtils.getNowDate());
        return orderDetailMapper.updateMallOrderDetail(orderDetail);
    }

    /**
     * 批量删除订单明细
     *
     * @param detailIds 需要删除的订单明细主键
     * @return 结果
     */
    @Override
    public int deleteMallOrderDetailByDetailIds(Long[] detailIds)
    {
        return orderDetailMapper.deleteMallOrderDetailByDetailIds(detailIds);
    }

    /**
     * 删除订单明细信息
     *
     * @param detailId 订单明细主键
     * @return 结果
     */
    @Override
    public int deleteMallOrderDetailByDetailId(Long detailId)
    {
        return orderDetailMapper.deleteMallOrderDetailByDetailId(detailId);
    }
}
