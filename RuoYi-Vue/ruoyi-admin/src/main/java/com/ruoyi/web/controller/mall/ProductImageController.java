package com.ruoyi.web.controller.mall;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.ruoyi.mall.domain.ProductImage;
import com.ruoyi.mall.service.IProductImageService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商品图片Controller
 * 
 * @author wqq
 * @date 2025-10-27
 */
@RestController
@RequestMapping("/mall/image")
public class ProductImageController extends BaseController
{
    @Autowired
    private IProductImageService productImageService;

    /**
     * 查询商品图片列表
     */
    @PreAuthorize("@ss.hasPermi('mall:image:list')")
    @GetMapping("/list")
    public TableDataInfo list(ProductImage productImage)
    {
        startPage();
        List<ProductImage> list = productImageService.selectProductImageList(productImage);
        return getDataTable(list);
    }

    /**
     * 导出商品图片列表
     */
    @PreAuthorize("@ss.hasPermi('mall:image:export')")
    @Log(title = "商品图片", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProductImage productImage)
    {
        List<ProductImage> list = productImageService.selectProductImageList(productImage);
        ExcelUtil<ProductImage> util = new ExcelUtil<ProductImage>(ProductImage.class);
        util.exportExcel(response, list, "商品图片数据");
    }

    /**
     * 获取商品图片详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:image:query')")
    @GetMapping(value = "/{imageId}")
    public AjaxResult getInfo(@PathVariable("imageId") Integer imageId)
    {
        return AjaxResult.success(productImageService.selectProductImageByImageId(imageId));
    }

    /**
     * 新增商品图片
     */
    @PreAuthorize("@ss.hasPermi('mall:image:add')")
    @Log(title = "商品图片", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProductImage productImage)
    {
        return toAjax(productImageService.insertProductImage(productImage));
    }

    /**
     * 修改商品图片
     */
    @PreAuthorize("@ss.hasPermi('mall:image:edit')")
    @Log(title = "商品图片", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProductImage productImage)
    {
        return toAjax(productImageService.updateProductImage(productImage));
    }

    /**
     * 删除商品图片
     */
    @PreAuthorize("@ss.hasPermi('mall:image:remove')")
    @Log(title = "商品图片", businessType = BusinessType.DELETE)
	@DeleteMapping("/{imageIds}")
    public AjaxResult remove(@PathVariable Integer[] imageIds)
    {
        return toAjax(productImageService.deleteProductImageByImageIds(imageIds));
    }
}
