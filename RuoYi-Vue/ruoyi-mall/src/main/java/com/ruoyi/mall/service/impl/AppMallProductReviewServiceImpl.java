package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.AppMallProductReviewMapper;
import com.ruoyi.mall.domain.AppMallProductReview;
import com.ruoyi.mall.service.IAppMallProductReviewService;

/**
 * 商品评价Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@Service
public class AppMallProductReviewServiceImpl implements IAppMallProductReviewService 
{
    @Autowired
    private AppMallProductReviewMapper appMallProductReviewMapper;

    /**
     * 查询商品评价
     * 
     * @param reviewId 商品评价主键
     * @return 商品评价
     */
    @Override
    public AppMallProductReview selectAppMallProductReviewByReviewId(String reviewId)
    {
        return appMallProductReviewMapper.selectAppMallProductReviewByReviewId(Long.valueOf(reviewId));
    }

    /**
     * 查询商品评价列表
     * 
     * @param appMallProductReview 商品评价
     * @return 商品评价
     */
    @Override
    public List<AppMallProductReview> selectAppMallProductReviewList(AppMallProductReview appMallProductReview)
    {
        return appMallProductReviewMapper.selectAppMallProductReviewList(appMallProductReview);
    }

    /**
     * 新增商品评价
     * 
     * @param appMallProductReview 商品评价
     * @return 结果
     */
    @Override
    public int insertAppMallProductReview(AppMallProductReview appMallProductReview)
    {
        appMallProductReview.setCreateTime(DateUtils.getNowDate());
        return appMallProductReviewMapper.insertAppMallProductReview(appMallProductReview);
    }

    /**
     * 修改商品评价
     * 
     * @param appMallProductReview 商品评价
     * @return 结果
     */
    @Override
    public int updateAppMallProductReview(AppMallProductReview appMallProductReview)
    {
        appMallProductReview.setUpdateTime(DateUtils.getNowDate());
        return appMallProductReviewMapper.updateAppMallProductReview(appMallProductReview);
    }

    /**
     * 批量删除商品评价
     * 
     * @param reviewIds 需要删除的商品评价主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductReviewByReviewIds(String[] reviewIds)
    {
        if (reviewIds == null || reviewIds.length == 0) {
            return 0;
        }
        Long[] ids = new Long[reviewIds.length];
        for (int i = 0; i < reviewIds.length; i++) {
            ids[i] = Long.valueOf(reviewIds[i]);
        }
        return appMallProductReviewMapper.deleteAppMallProductReviewByReviewIds(ids);
    }

    /**
     * 删除商品评价信息
     * 
     * @param reviewId 商品评价主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductReviewByReviewId(String reviewId)
    {
        return appMallProductReviewMapper.deleteAppMallProductReviewByReviewId(Long.valueOf(reviewId));
    }
}
