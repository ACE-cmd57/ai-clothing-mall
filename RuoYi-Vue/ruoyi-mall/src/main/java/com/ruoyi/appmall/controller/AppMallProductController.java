package com.ruoyi.appmall.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.appmall.domain.AppMallProduct;
import com.ruoyi.appmall.service.IAppMallProductService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 商品信息（SPU）Controller
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@RestController
@RequestMapping("/app/mall/product")
public class AppMallProductController extends BaseController
{
    @Autowired
    private IAppMallProductService appMallProductService;

    /**
     * 查询商品信息（SPU）列表
     */
    @Anonymous
    @GetMapping("/list")
    public TableDataInfo list(AppMallProduct appMallProduct)
    {
        startPage();
        List<AppMallProduct> list = appMallProductService.selectAppMallProductList(appMallProduct);
        return getDataTable(list);
    }

    /**
     * 导出商品信息（SPU）列表
     */
    @PreAuthorize("@ss.hasPermi('mall:product:export')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute AppMallProduct appMallProduct)
    {
        List<AppMallProduct> list = appMallProductService.selectAppMallProductList(appMallProduct);
        ExcelUtil<AppMallProduct> util = new ExcelUtil<>(AppMallProduct.class);
        util.exportExcel(response, list, "商品信息（SPU）数据");
    }

    /**
     * 获取商品信息（SPU）详细信息
     */
    @Anonymous
    @GetMapping(value = "/{productId}")
    public AjaxResult getInfo(@PathVariable("productId") String productId)
    {
        return AjaxResult.success(appMallProductService.selectAppMallProductByProductId(productId));
    }

    /**
     * 新增商品信息（SPU）
     */
    @PreAuthorize("@ss.hasPermi('mall:product:add')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppMallProduct appMallProduct)
    {
        return toAjax(appMallProductService.insertAppMallProduct(appMallProduct));
    }

    /**
     * 修改商品信息（SPU）
     */
    @PreAuthorize("@ss.hasPermi('mall:product:edit')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppMallProduct appMallProduct)
    {
        return toAjax(appMallProductService.updateAppMallProduct(appMallProduct));
    }

    /**
     * 删除商品信息（SPU）
     */
    @PreAuthorize("@ss.hasPermi('mall:product:remove')")
    @Log(title = "商品信息（SPU）", businessType = BusinessType.DELETE)
	@DeleteMapping("/{productIds}")
    public AjaxResult remove(@PathVariable String[] productIds)
    {
        return toAjax(appMallProductService.deleteAppMallProductByProductIds(productIds));
    }
    
    /**
     * 获取AI试衣商品图片列表（移动端）
     * 返回所有有neturl的商品图片，用于AI试衣功能
     */
    @Anonymous
    @GetMapping("/app/aitryon/images")
    public AjaxResult getAITryOnImages()
    {
        // 查询所有有neturl且上架的商品（不使用分页）
        AppMallProduct query = new AppMallProduct();
        query.setStatus(0); // 0-上架
        // 注意：这里不使用startPage()，因为需要获取所有商品
        List<AppMallProduct> products = appMallProductService.selectAppMallProductList(query);
        
        // 过滤出有neturl的商品，并转换为前端需要的格式
        List<Map<String, Object>> result = new ArrayList<>();
        for (AppMallProduct p : products) {
            if (p.getNeturl() != null && !p.getNeturl().trim().isEmpty()) {
                Map<String, Object> item = new HashMap<>();
                item.put("productId", p.getProductId());
                item.put("name", p.getProductName());
                item.put("url", p.getNeturl());
                item.put("categoryId", p.getCategoryId());
                result.add(item);
            }
        }
        
        return AjaxResult.success(result);
    }
}
