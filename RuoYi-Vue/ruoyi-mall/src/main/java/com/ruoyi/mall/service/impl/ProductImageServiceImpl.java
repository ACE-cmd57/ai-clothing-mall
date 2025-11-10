package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.ProductImageMapper;
import com.ruoyi.mall.domain.ProductImage;
import com.ruoyi.mall.service.IProductImageService;

/**
 * 商品图片Service业务层处理
 * 
 * @author wqq
 * @date 2025-10-27
 */
@Service
public class ProductImageServiceImpl implements IProductImageService 
{
    @Autowired
    private ProductImageMapper productImageMapper;

    /**
     * 查询商品图片
     * 
     * @param imageId 商品图片主键
     * @return 商品图片
     */
    @Override
    public ProductImage selectProductImageByImageId(Integer imageId)
    {
        return productImageMapper.selectProductImageByImageId(imageId);
    }

    /**
     * 查询商品图片列表
     * 
     * @param productImage 商品图片
     * @return 商品图片
     */
    @Override
    public List<ProductImage> selectProductImageList(ProductImage productImage)
    {
        return productImageMapper.selectProductImageList(productImage);
    }

    /**
     * 新增商品图片
     * 
     * @param productImage 商品图片
     * @return 结果
     */
    @Override
    public int insertProductImage(ProductImage productImage)
    {
        productImage.setCreateTime(DateUtils.getNowDate());
        return productImageMapper.insertProductImage(productImage);
    }

    /**
     * 修改商品图片
     * 
     * @param productImage 商品图片
     * @return 结果
     */
    @Override
    public int updateProductImage(ProductImage productImage)
    {
        productImage.setUpdateTime(DateUtils.getNowDate());
        return productImageMapper.updateProductImage(productImage);
    }

    /**
     * 批量删除商品图片
     * 
     * @param imageIds 需要删除的商品图片主键
     * @return 结果
     */
    @Override
    public int deleteProductImageByImageIds(Integer[] imageIds)
    {
        return productImageMapper.deleteProductImageByImageIds(imageIds);
    }

    /**
     * 删除商品图片信息
     * 
     * @param imageId 商品图片主键
     * @return 结果
     */
    @Override
    public int deleteProductImageByImageId(Integer imageId)
    {
        return productImageMapper.deleteProductImageByImageId(imageId);
    }
}
