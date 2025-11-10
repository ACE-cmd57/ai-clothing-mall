package com.ruoyi.appmall.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.appmall.domain.AppMallProductSku;
import com.ruoyi.appmall.service.IAppMallProductSkuService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商品SKUController
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@RestController
@RequestMapping("/app/mall/sku")
public class AppMallProductSkuController extends BaseController
{
    @Autowired
    private IAppMallProductSkuService appMallProductSkuService;

    /**
     * 查询商品SKU列表
     */
    @PreAuthorize("@ss.hasPermi('mall:sku:list')")
    @GetMapping("/list")
    public TableDataInfo list(AppMallProductSku appMallProductSku)
    {
        startPage();
        List<AppMallProductSku> list = appMallProductSkuService.selectAppMallProductSkuList(appMallProductSku);
        return getDataTable(list);
    }

    /**
     * 导出商品SKU列表
     */
    @PreAuthorize("@ss.hasPermi('mall:sku:export')")
    @Log(title = "商品SKU", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute AppMallProductSku appMallProductSku)
    {
        List<AppMallProductSku> list = appMallProductSkuService.selectAppMallProductSkuList(appMallProductSku);
        ExcelUtil<AppMallProductSku> util = new ExcelUtil<AppMallProductSku>(AppMallProductSku.class);
        util.exportExcel(response, list, "商品SKU数据");
    }

    /**
     * 获取商品SKU详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:sku:query')")
    @GetMapping(value = "/{skuId}")
    public AjaxResult getInfo(@PathVariable("skuId") String skuId)
    {
        return AjaxResult.success(appMallProductSkuService.selectAppMallProductSkuBySkuId(skuId));
    }

    /**
     * 新增商品SKU
     */
    @PreAuthorize("@ss.hasPermi('mall:sku:add')")
    @Log(title = "商品SKU", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppMallProductSku appMallProductSku)
    {
        return toAjax(appMallProductSkuService.insertAppMallProductSku(appMallProductSku));
    }

    /**
     * 修改商品SKU
     */
    @PreAuthorize("@ss.hasPermi('mall:sku:edit')")
    @Log(title = "商品SKU", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppMallProductSku appMallProductSku)
    {
        return toAjax(appMallProductSkuService.updateAppMallProductSku(appMallProductSku));
    }

    /**
     * 删除商品SKU
     */
    @PreAuthorize("@ss.hasPermi('mall:sku:remove')")
    @Log(title = "商品SKU", businessType = BusinessType.DELETE)
	@DeleteMapping("/{skuIds}")
    public AjaxResult remove(@PathVariable String[] skuIds)
    {
        return toAjax(appMallProductSkuService.deleteAppMallProductSkuBySkuIds(skuIds));
    }
}
