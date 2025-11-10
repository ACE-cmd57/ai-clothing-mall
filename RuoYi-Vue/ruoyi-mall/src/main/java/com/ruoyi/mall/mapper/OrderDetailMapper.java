package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.OrderDetail;

/**
 * 订单明细Mapper接口
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public interface OrderDetailMapper
{
    /**
     * 查询订单明细
     *
     * @param detailId 订单明细主键
     * @return 订单明细
     */
    public OrderDetail selectMallOrderDetailByDetailId(Long detailId);

    /**
     * 查询订单明细列表
     *
     * @param orderDetail 订单明细
     * @return 订单明细集合
     */
    public List<OrderDetail> selectMallOrderDetailList(OrderDetail orderDetail);

    /*
     * 订单明细列表
     * @param query
     * @return
     * List<MallOrderDetail>
     */
    public List<OrderDetail> selectMallOrderDetailVoList(OrderDetail query);

    /**
     * 新增订单明细
     *
     * @param orderDetail 订单明细
     * @return 结果
     */
    public int insertMallOrderDetail(OrderDetail orderDetail);

    /**
     * 修改订单明细
     *
     * @param orderDetail 订单明细
     * @return 结果
     */
    public int updateMallOrderDetail(OrderDetail orderDetail);

    /**
     * 删除订单明细
     *
     * @param detailId 订单明细主键
     * @return 结果
     */
    public int deleteMallOrderDetailByDetailId(Long detailId);

    /**
     * 批量删除订单明细
     *
     * @param detailIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMallOrderDetailByDetailIds(Long[] detailIds);
}
