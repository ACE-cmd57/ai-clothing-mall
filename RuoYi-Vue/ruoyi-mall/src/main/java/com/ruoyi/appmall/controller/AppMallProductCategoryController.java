package com.ruoyi.appmall.controller;

import java.util.List;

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

import com.ruoyi.appmall.domain.AppMallProductCategory;
import com.ruoyi.appmall.service.IAppMallProductCategoryService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 商品分类Controller
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@RestController
@RequestMapping("/app/mall/category")
public class AppMallProductCategoryController extends BaseController
{
    @Autowired
    private IAppMallProductCategoryService appMallProductCategoryService;

    /**
     * 查询商品分类列表
     */
    @Anonymous
    @GetMapping("/list")
    public TableDataInfo list(AppMallProductCategory appMallProductCategory)
    {
        // 分类列表不需要分页，返回所有数据以便前端构建树形结构
        // 如果未指定status，默认只查询启用状态的分类
        if (appMallProductCategory.getStatus() == null) {
            appMallProductCategory.setStatus(1);
        }
        List<AppMallProductCategory> list = appMallProductCategoryService.selectAppMallProductCategoryList(appMallProductCategory);
        return getDataTable(list);
    }

    /**
     * 导出商品分类列表
     */
    @PreAuthorize("@ss.hasPermi('mall:category:export')")
    @Log(title = "商品分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute AppMallProductCategory appMallProductCategory)
    {
        List<AppMallProductCategory> list = appMallProductCategoryService.selectAppMallProductCategoryList(appMallProductCategory);
        ExcelUtil<AppMallProductCategory> util = new ExcelUtil<>(AppMallProductCategory.class);
        util.exportExcel(response, list, "商品分类数据");
    }

    /**
     * 获取商品分类详细信息
     */
    @Anonymous
    @GetMapping(value = "/{categoryId}")
    public AjaxResult getInfo(@PathVariable("categoryId") String categoryId)
    {
        return AjaxResult.success(appMallProductCategoryService.selectAppMallProductCategoryByCategoryId(categoryId));
    }

    /**
     * 新增商品分类
     */

    @PreAuthorize("@ss.hasPermi('mall:category:add')")
    @Log(title = "商品分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppMallProductCategory appMallProductCategory)
    {
        return toAjax(appMallProductCategoryService.insertAppMallProductCategory(appMallProductCategory));
    }

    /**
     * 修改商品分类
     */
    @PreAuthorize("@ss.hasPermi('mall:category:edit')")
    @Log(title = "商品分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppMallProductCategory appMallProductCategory)
    {
        return toAjax(appMallProductCategoryService.updateAppMallProductCategory(appMallProductCategory));
    }

    /**
     * 删除商品分类
     */
    @PreAuthorize("@ss.hasPermi('mall:category:remove')")
    @Log(title = "商品分类", businessType = BusinessType.DELETE)
	@DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable String[] categoryIds)
    {
        return toAjax(appMallProductCategoryService.deleteAppMallProductCategoryByCategoryIds(categoryIds));
    }
}
