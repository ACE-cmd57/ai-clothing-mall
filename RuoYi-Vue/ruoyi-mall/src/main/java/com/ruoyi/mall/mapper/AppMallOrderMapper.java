package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.AppMallOrder;
import com.ruoyi.mall.domain.AppMallOrderDetail;
import com.ruoyi.mall.domain.vo.AppMallOrderVO;
import com.ruoyi.mall.domain.vo.AppMallOrderDetailVO;

public interface AppMallOrderMapper 
{
    public AppMallOrder selectOrderByOrderId(Long orderId);

    public List<AppMallOrder> selectOrderList(AppMallOrder order);
    
    public List<AppMallOrderVO> selectOrderVOList(AppMallOrder order);
    
    public AppMallOrderDetailVO selectOrderDetailByOrderId(Long orderId);
    
    public List<AppMallOrderDetail> selectOrderDetailList(Long orderId);

    public int insertOrder(AppMallOrder order);

    public int updateOrder(AppMallOrder order);

    public int deleteOrderByOrderId(Long orderId);

    public int deleteOrderByOrderIds(Long[] orderIds);
    
    public String selectMaxOrderNumberByDate(String datePrefix);
}

