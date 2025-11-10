package com.ruoyi.appmall.service;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallProductReview;

/**
 * 商品评价Service接口
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public interface IAppMallProductReviewService 
{
    /**
     * 查询商品评价
     * 
     * @param reviewId 商品评价主键
     * @return 商品评价
     */
    public AppMallProductReview selectAppMallProductReviewByReviewId(String reviewId);

    /**
     * 查询商品评价列表
     * 
     * @param appMallProductReview 商品评价
     * @return 商品评价集合
     */
    public List<AppMallProductReview> selectAppMallProductReviewList(AppMallProductReview appMallProductReview);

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
     * 批量删除商品评价
     * 
     * @param reviewIds 需要删除的商品评价主键集合
     * @return 结果
     */
    public int deleteAppMallProductReviewByReviewIds(String[] reviewIds);

    /**
     * 删除商品评价信息
     * 
     * @param reviewId 商品评价主键
     * @return 结果
     */
    public int deleteAppMallProductReviewByReviewId(String reviewId);
}
