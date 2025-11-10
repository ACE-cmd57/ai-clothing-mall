package com.ruoyi.appmall.mapper;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallProductReview;

/**
 * 商品评价Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface AppMallProductReviewMapper 
{
    /**
     * 查询商品评价
     * 
     * @param reviewId 商品评价主键
     * @return 商品评价
     */
    public AppMallProductReview selectAppMallProductReviewByReviewId(Long reviewId);

    /**
     * 查询商品评价列表
     * 
     * @param appMallProductReview 商品评价
     * @return 商品评价集合
     */
    public List<AppMallProductReview> selectAppMallProductReviewList(AppMallProductReview appMallProductReview);

    /**
     * 根据订单ID查询评价
     * 
     * @param orderId 订单ID
     * @return 商品评价
     */
    public AppMallProductReview selectReviewByOrderId(Long orderId);

    /**
     * 新增商品评价
     * 
     * @param appMallProductReview 商品评价
     * @return 结果
     */
    public int insertAppMallProductReview(AppMallProductReview appMallProductReview);

    /**
     * 修改商品评价
     * 
     * @param appMallProductReview 商品评价
     * @return 结果
     */
    public int updateAppMallProductReview(AppMallProductReview appMallProductReview);

    /**
     * 删除商品评价
     * 
     * @param reviewId 商品评价主键
     * @return 结果
     */
    public int deleteAppMallProductReviewByReviewId(Long reviewId);

    /**
     * 批量删除商品评价
     * 
     * @param reviewIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAppMallProductReviewByReviewIds(Long[] reviewIds);
}
