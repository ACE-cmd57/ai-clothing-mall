package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.ProductMapper;
import com.ruoyi.mall.domain.Product;
import com.ruoyi.mall.service.IProductService;

/**
 * 商品信息（SPU）Service业务层处理
 *
 * @author TLN
 * @date 2025-10-27
 */
@Service
public class ProductServiceImpl implements IProductService
{
    @Autowired
    private ProductMapper productMapper;

    /**
     * 查询商品信息（SPU）
     *
     * @param productId 商品信息（SPU）主键
     * @return 商品信息（SPU）
     */
    @Override
    public Product selectProductByProductId(Integer productId)
    {
        return productMapper.selectProductByProductId(productId);
    }

    /**
     * 查询商品信息（SPU）列表
     *
     * @param product 商品信息（SPU）
     * @return 商品信息（SPU）
     */
    @Override
    public List<Product> selectProductList(Product product)
    {
        return productMapper.selectProductList(product);
    }

    /**
     * 新增商品信息（SPU）
     *
     * @param product 商品信息（SPU）
     * @return 结果
     */
    @Override
    public int insertProduct(Product product)
    {
        product.setCreateTime(DateUtils.getNowDate());
        return productMapper.insertProduct(product);
    }

    /**
     * 修改商品信息（SPU）
     *
     * @param product 商品信息（SPU）
     * @return 结果
     */
    @Override
    public int updateProduct(Product product)
    {
        product.setUpdateTime(DateUtils.getNowDate());
        return productMapper.updateProduct(product);
    }

    /**
     * 批量删除商品信息（SPU）
     *
     * @param productIds 需要删除的商品信息（SPU）主键
     * @return 结果
     */
    @Override
    public int deleteProductByProductIds(Integer[] productIds)
    {
        return productMapper.deleteProductByProductIds(productIds);
    }
    @Override
    public int batchUpdateStatus(List<Long> productIds, Integer status) {
        if (productIds == null || productIds.isEmpty() || status == null) {
            throw new IllegalArgumentException("商品ID列表和状态不能为空");
        }
        return productMapper.batchUpdateStatus(productIds, status);
    }
    /**
     * 删除商品信息（SPU）信息
     *
     * @param productId 商品信息（SPU）主键
     * @return 结果
     */
    @Override
    public int deleteProductByProductId(Integer productId)
    {
        return productMapper.deleteProductByProductId(productId);
    }
}
