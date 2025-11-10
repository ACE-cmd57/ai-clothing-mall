package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.ProductReviewMapper;
import com.ruoyi.mall.domain.ProductReview;
import com.ruoyi.mall.service.IProductReviewService;

/**
 * 商品评价Service业务层处理
 *
 * @author chenziyi
 * @date 2025-10-28
 */
@Service
public class ProductReviewServiceImpl implements IProductReviewService
{
    @Autowired
    private ProductReviewMapper productReviewMapper;

    /**
     * 查询商品评价
     *
     * @param reviewId 商品评价主键
     * @return 商品评价
     */
    @Override
    public ProductReview selectMallProductReviewByReviewId(Integer reviewId)
    {
        return productReviewMapper.selectMallProductReviewByReviewId(reviewId);
    }

    /**
     * 根据订单ID查询商品评价列表
     */
    @Override
    public List<ProductReview> selectMallProductReviewByOrderId(Integer orderId)
    {
        return productReviewMapper.selectMallProductReviewByOrderId(orderId);
    }


    /**
     * 查询商品评价列表
     *
     * @param productReview 商品评价
     * @return 商品评价
     */
    @Override
    public List<ProductReview> selectMallProductReviewList(ProductReview productReview)
    {
        return productReviewMapper.selectMallProductReviewList(productReview);
    }

    /**
     * 新增商品评价
     *
     * @param productReview 商品评价
     * @return 结果
     */
    @Override
    public int insertMallProductReview(ProductReview productReview)
    {
        productReview.setCreateTime(DateUtils.getNowDate());
        return productReviewMapper.insertMallProductReview(productReview);
    }

    /**
     * 修改商品评价
     *
     * @param productReview 商品评价
     * @return 结果
     */
    @Override
    public int updateMallProductReview(ProductReview productReview)
    {
        productReview.setUpdateTime(DateUtils.getNowDate());
        return productReviewMapper.updateMallProductReview(productReview);
    }

    /**
     * 批量删除商品评价
     *
     * @param reviewIds 需要删除的商品评价主键
     * @return 结果
     */
    @Override
    public int deleteMallProductReviewByReviewIds(Integer[] reviewIds)
    {
        return productReviewMapper.deleteMallProductReviewByReviewIds(reviewIds);
    }

    /**
     * 删除商品评价信息
     *
     * @param reviewId 商品评价主键
     * @return 结果
     */
    @Override
    public int deleteMallProductReviewByReviewId(Integer reviewId)
    {
        return productReviewMapper.deleteMallProductReviewByReviewId(reviewId);
    }
}
