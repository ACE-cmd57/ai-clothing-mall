package com.ruoyi.appmall.service;

import java.util.List;
import com.ruoyi.appmall.domain.AppMallProductImage;

/**
 * 商品图片Service接口
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public interface IAppMallProductImageService 
{
    /**
     * 查询商品图片
     * 
     * @param imageId 商品图片主键
     * @return 商品图片
     */
    public AppMallProductImage selectAppMallProductImageByImageId(String imageId);

    /**
     * 查询商品图片列表
     * 
     * @param appMallProductImage 商品图片
     * @return 商品图片集合
     */
    public List<AppMallProductImage> selectAppMallProductImageList(AppMallProductImage appMallProductImage);

    /**
     * 新增商品图片
     * 
     * @param appMallProductImage 商品图片
     * @return 结果
     */
    public int insertAppMallProductImage(AppMallProductImage appMallProductImage);

    /**
     * 修改商品图片
     * 
     * @param appMallProductImage 商品图片
     * @return 结果
     */
    public int updateAppMallProductImage(AppMallProductImage appMallProductImage);

    /**
     * 批量删除商品图片
     * 
     * @param imageIds 需要删除的商品图片主键集合
     * @return 结果
     */
    public int deleteAppMallProductImageByImageIds(String[] imageIds);

    /**
     * 删除商品图片信息
     * 
     * @param imageId 商品图片主键
     * @return 结果
     */
    public int deleteAppMallProductImageByImageId(String imageId);
}
