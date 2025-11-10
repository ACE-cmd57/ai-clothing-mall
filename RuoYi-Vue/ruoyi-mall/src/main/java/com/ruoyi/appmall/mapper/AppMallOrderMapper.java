package com.ruoyi.appmall.mapper;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallOrder;
import com.ruoyi.appmall.domain.AppMallOrderDetail;
import com.ruoyi.appmall.domain.vo.AppMallOrderVO;
import com.ruoyi.appmall.domain.vo.AppMallOrderDetailVO;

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

