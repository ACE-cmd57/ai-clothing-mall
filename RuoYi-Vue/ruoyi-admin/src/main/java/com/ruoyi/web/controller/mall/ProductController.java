package com.ruoyi.web.controller.mall;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.mall.domain.*;
import com.ruoyi.mall.service.IProductCategoryService;
import com.ruoyi.mall.service.IProductImageService;
import com.ruoyi.mall.service.IProductSkuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mall.service.IProductService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.mall.domain.BatchStatusDTO;

/**
 * 商品信息（SPU）Controller
 *
 * @author TLN
 * @date 2025-10-27
 */
@RestController
@RequestMapping("/mall/product")
public class ProductController extends BaseController
{
    @Autowired
    private IProductService productService;

    @Autowired
    private IProductSkuService productSkuService;  // 添加
    @Autowired
    private IProductCategoryService productCategoryService;  // 添加
    @Autowired
    private IProductImageService productImageService;  // 添加

    /**
     * 查询商品信息（SPU）列表
     */
    @PreAuthorize("@ss.hasPermi('mall:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(Product product)
    {
        startPage();
        List<Product> list = productService.selectProductList(product);
        return getDataTable(list);
    }

    /**
     * 导出商品信息（SPU）列表
     */
    @PreAuthorize("@ss.hasPermi('mall:product:export')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Product product)
    {
        List<Product> list = productService.selectProductList(product);
        ExcelUtil<Product> util = new ExcelUtil<Product>(Product.class);
        util.exportExcel(response, list, "商品信息（SPU）数据");
    }

    /**
     * 获取商品信息（SPU）详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:product:query')")
    @GetMapping(value = "/{productId}")
    public AjaxResult getInfo(@PathVariable("productId") Integer productId)
    {
        return AjaxResult.success(productService.selectProductByProductId(productId));
    }

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult add(@RequestBody ProductVO productVO) {
        System.out.println("接收到的 ProductVO: " + productVO); // 🔍 打印
        System.out.println("图片数量: " + (productVO.getImages() != null ? productVO.getImages().size() : 0));
        try {
            // 1. 保存商品主信息（SPU）
            productService.insertProduct(productVO);
            // 修复点：将 Long 转换为 Integer
            Integer productId = productVO.getProductId().intValue(); // MyBatis 会自动回填 ID

            // 2. 保存 SKU 列表
            if (productVO.getSkus() != null && !productVO.getSkus().isEmpty()) {
                for (ProductSku sku : productVO.getSkus()) {
                    sku.setProductId(productId);
                    productSkuService.insertProductSku(sku);
                }
            }

            // 3. 保存商品图片
            if (productVO.getImages() != null && !productVO.getImages().isEmpty()) {
                for (ProductImage image : productVO.getImages()) {
                    image.setProductId(productId);
                    productImageService.insertProductImage(image);
                }
            }

            return AjaxResult.success("商品创建成功");
        } catch (Exception e) {
            return AjaxResult.error("商品创建失败：" + e.getMessage());
        }
    }

    /**
     * 修改商品信息（SPU）
     */
    @PreAuthorize("@ss.hasPermi('mall:product:edit')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Product product)
    {
        return toAjax(productService.updateProduct(product));
    }

    /**
     * 删除商品信息（SPU）
     */
    @PreAuthorize("@ss.hasPermi('mall:product:remove')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.DELETE)
    @DeleteMapping("/{productIds}")
    public AjaxResult remove(@PathVariable Integer[] productIds)
    {
        return toAjax(productService.deleteProductByProductIds(productIds));
    }
    /**
     * 获取分类树列表
     */
    @PreAuthorize("@ss.hasPermi('mall:product:list')")
    @GetMapping("/categoryTree")
    public AjaxResult categoryTree(ProductCategory category)
    {
        return AjaxResult.success(productCategoryService.selectCategoryTreeList(category));
    }
    /**
     * 批量修改商品状态（上架/下架）
     */
    @PreAuthorize("@ss.hasPermi('mall:product:edit')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.UPDATE)
    @PutMapping("/status/batch")
    public AjaxResult batchChangeStatus(@RequestBody BatchStatusDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            return AjaxResult.error("请选择要操作的商品");
        }
        if (dto.getStatus() == null) {
            return AjaxResult.error("状态不能为空");
        }
        int rows = productService.batchUpdateStatus(dto.getIds(), dto.getStatus());
        return AjaxResult.success("操作成功", rows);
    }
}
