package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.ProductReview;

/**
 * 商品评价Mapper接口
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public interface ProductReviewMapper
{
    /**
     * 查询商品评价
     *
     * @param reviewId 商品评价主键
     * @return 商品评价
     */
    public ProductReview selectMallProductReviewByReviewId(Integer reviewId);
//    /**
//     * 查询商品评价
//     *
//     * @param orderId 商品评价订单ID
//     * @return 商品评价
//     */
//    public MallProductReview selectMallProductReviewByOrderId(Integer orderId);
//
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
     * 删除商品评价
     *
     * @param reviewId 商品评价主键
     * @return 结果
     */
    public int deleteMallProductReviewByReviewId(Integer reviewId);

    /**
     * 批量删除商品评价
     *
     * @param reviewIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMallProductReviewByReviewIds(Integer[] reviewIds);
}
