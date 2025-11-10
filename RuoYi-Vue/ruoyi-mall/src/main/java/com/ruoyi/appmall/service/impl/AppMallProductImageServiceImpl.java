package com.ruoyi.appmall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.appmall.mapper.AppMallProductImageMapper;
import com.ruoyi.appmall.domain.AppMallProductImage;
import com.ruoyi.appmall.service.IAppMallProductImageService;

/**
 * 商品图片Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@Service
public class AppMallProductImageServiceImpl implements IAppMallProductImageService 
{
    @Autowired
    private AppMallProductImageMapper appMallProductImageMapper;

    /**
     * 查询商品图片
     * 
     * @param imageId 商品图片主键
     * @return 商品图片
     */
    @Override
    public AppMallProductImage selectAppMallProductImageByImageId(String imageId)
    {
        return appMallProductImageMapper.selectAppMallProductImageByImageId(imageId);
    }

    /**
     * 查询商品图片列表
     * 
     * @param appMallProductImage 商品图片
     * @return 商品图片
     */
    @Override
    public List<AppMallProductImage> selectAppMallProductImageList(AppMallProductImage appMallProductImage)
    {
        return appMallProductImageMapper.selectAppMallProductImageList(appMallProductImage);
    }

    /**
     * 新增商品图片
     * 
     * @param appMallProductImage 商品图片
     * @return 结果
     */
    @Override
    public int insertAppMallProductImage(AppMallProductImage appMallProductImage)
    {
        appMallProductImage.setCreateTime(DateUtils.getNowDate());
        return appMallProductImageMapper.insertAppMallProductImage(appMallProductImage);
    }

    /**
     * 修改商品图片
     * 
     * @param appMallProductImage 商品图片
     * @return 结果
     */
    @Override
    public int updateAppMallProductImage(AppMallProductImage appMallProductImage)
    {
        appMallProductImage.setUpdateTime(DateUtils.getNowDate());
        return appMallProductImageMapper.updateAppMallProductImage(appMallProductImage);
    }

    /**
     * 批量删除商品图片
     * 
     * @param imageIds 需要删除的商品图片主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductImageByImageIds(String[] imageIds)
    {
        return appMallProductImageMapper.deleteAppMallProductImageByImageIds(imageIds);
    }

    /**
     * 删除商品图片信息
     * 
     * @param imageId 商品图片主键
     * @return 结果
     */
    @Override
    public int deleteAppMallProductImageByImageId(String imageId)
    {
        return appMallProductImageMapper.deleteAppMallProductImageByImageId(imageId);
    }
}
