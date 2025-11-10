package com.ruoyi.mall.service;

import java.util.List;
import com.ruoyi.mall.domain.ProductReview;

/**
 * 商品评价Service接口
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public interface IProductReviewService
{
    /**
     * 查询商品评价
     *
     * @param reviewId 商品评价主键
     * @return 商品评价
     */
    public ProductReview selectMallProductReviewByReviewId(Integer reviewId);


    /**
     * 根据订单ID查询商品评价列表
     */
    public List<ProductReview> selectMallProductReviewByOrderId(Integer orderId);

    /**
     * 查询商品评价列表
     *
     * @param productReview 商品评价
     * @return 商品评价集合
     */
    public List<ProductReview> selectMallProductReviewList(ProductReview productReview);

    /**
     * 新增商品评价
     *
     * @param productReview 商品评价
     * @return 结果
     */
    public int insertMallProductReview(ProductReview productReview);

    /**
     * 修改商品评价
     *
     * @param productReview 商品评价
     * @return 结果
     */
    public int updateMallProductReview(ProductReview productReview);

    /**
     * 批量删除商品评价
     *
     * @param reviewIds 需要删除的商品评价主键集合
     * @return 结果
     */
    public int deleteMallProductReviewByReviewIds(Integer[] reviewIds);

    /**
     * 删除商品评价信息
     *
     * @param reviewId 商品评价主键
     * @return 结果
     */
    public int deleteMallProductReviewByReviewId(Integer reviewId);
}
