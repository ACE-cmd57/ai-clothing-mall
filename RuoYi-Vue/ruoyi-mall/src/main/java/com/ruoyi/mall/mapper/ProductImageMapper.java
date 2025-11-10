package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.ProductImage;

/**
 * 商品图片Mapper接口
 * 
 * @author wqq
 * @date 2025-10-27
 */
public interface ProductImageMapper 
{
    /**
     * 查询商品图片
     * 
     * @param imageId 商品图片主键
     * @return 商品图片
     */
    public ProductImage selectProductImageByImageId(Integer imageId);

    /**
     * 查询商品图片列表
     * 
     * @param productImage 商品图片
     * @return 商品图片集合
     */
    public List<ProductImage> selectProductImageList(ProductImage productImage);

    /**
     * 新增商品图片
     * 
     * @param productImage 商品图片
     * @return 结果
     */
    public int insertProductImage(ProductImage productImage);

    /**
     * 修改商品图片
     * 
     * @param productImage 商品图片
     * @return 结果
     */
    public int updateProductImage(ProductImage productImage);

    /**
     * 删除商品图片
     * 
     * @param imageId 商品图片主键
     * @return 结果
     */
    public int deleteProductImageByImageId(Integer imageId);

    /**
     * 批量删除商品图片
     * 
     * @param imageIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProductImageByImageIds(Integer[] imageIds);
}
