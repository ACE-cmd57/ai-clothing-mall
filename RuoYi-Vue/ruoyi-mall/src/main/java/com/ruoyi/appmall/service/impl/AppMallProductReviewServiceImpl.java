package com.ruoyi.appmall.service.impl;

import java.io.File;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.appmall.mapper.AppMallProductReviewMapper;
import com.ruoyi.appmall.domain.AppMallProductReview;
import com.ruoyi.appmall.service.IAppMallProductReviewService;

/**
 * 商品评价Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@Service
public class AppMallProductReviewServiceImpl implements IAppMallProductReviewService 
{
    private static final Logger log = LoggerFactory.getLogger(AppMallProductReviewServiceImpl.class);
    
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
        
        // 先删除每个评论的图片文件
        for (String reviewId : reviewIds) {
            try {
                AppMallProductReview review = appMallProductReviewMapper.selectAppMallProductReviewByReviewId(Long.valueOf(reviewId));
                if (review != null) {
                    deleteReviewImages(review);
                }
            } catch (Exception e) {
                log.error("删除评论图片失败，reviewId: {}, error: {}", reviewId, e.getMessage());
                // 即使图片删除失败，也继续删除评论记录
            }
        }
        
        // 删除数据库记录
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
        try {
            // 先查询评论信息
            AppMallProductReview review = appMallProductReviewMapper.selectAppMallProductReviewByReviewId(Long.valueOf(reviewId));
            if (review != null) {
                // 删除图片文件
                deleteReviewImages(review);
            }
        } catch (Exception e) {
            log.error("删除评论图片失败，reviewId: {}, error: {}", reviewId, e.getMessage());
            // 即使图片删除失败，也继续删除评论记录
        }
        
        // 删除数据库记录
        return appMallProductReviewMapper.deleteAppMallProductReviewByReviewId(Long.valueOf(reviewId));
    }
    
    /**
     * 删除评论的图片文件
     * 
     * @param review 评论对象
     */
    private void deleteReviewImages(AppMallProductReview review) {
        if (review == null || StringUtils.isEmpty(review.getImageList())) {
            return;
        }
        
        try {
            String imageListJson = review.getImageList();
            // 解析JSON数组
            ObjectMapper objectMapper = new ObjectMapper();
            String[] imageUrls = objectMapper.readValue(imageListJson, String[].class);
            
            if (imageUrls == null || imageUrls.length == 0) {
                return;
            }
            
            // 获取文件存储的基础路径
            String basePath = RuoYiConfig.getProfile();
            
            for (String imageUrl : imageUrls) {
                try {
                    // 从URL中提取文件路径
                    // URL格式：http://localhost:8080/profile/upload/2025/11/05/xxx.png
                    // 需要提取：/upload/2025/11/05/xxx.png
                    String filePath = extractFilePathFromUrl(imageUrl);
                    if (StringUtils.isNotEmpty(filePath)) {
                        // 组合完整的文件路径
                        String fullPath = basePath + File.separator + filePath.replace("/", File.separator);
                        
                        // 删除文件
                        boolean deleted = FileUtils.deleteFile(fullPath);
                        if (deleted) {
                            log.info("成功删除评论图片: {}", fullPath);
                        } else {
                            log.warn("删除评论图片失败或文件不存在: {}", fullPath);
                        }
                    }
                } catch (Exception e) {
                    log.error("删除单个图片文件失败，imageUrl: {}, error: {}", imageUrl, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("解析图片列表JSON失败，imageList: {}, error: {}", review.getImageList(), e.getMessage());
        }
    }
    
    /**
     * 从图片URL中提取文件路径
     * 
     * @param imageUrl 图片URL
     * @return 文件相对路径
     */
    private String extractFilePathFromUrl(String imageUrl) {
        if (StringUtils.isEmpty(imageUrl)) {
            return null;
        }
        
        // 如果是完整的URL，提取路径部分
        if (imageUrl.contains("/profile/")) {
            // 从 /profile/ 后面开始提取
            int index = imageUrl.indexOf("/profile/");
            if (index >= 0) {
                String path = imageUrl.substring(index + "/profile/".length());
                return path;
            }
        }
        
        // 如果已经是相对路径，直接返回
        if (imageUrl.startsWith("upload/") || imageUrl.startsWith("/upload/")) {
            return imageUrl.startsWith("/") ? imageUrl.substring(1) : imageUrl;
        }
        
        return null;
    }
}
