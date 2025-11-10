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

import com.ruoyi.appmall.domain.AppMallProductImage;
import com.ruoyi.appmall.service.IAppMallProductImageService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 商品图片Controller
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@RestController
@RequestMapping("/app/mall/image")
public class AppMallProductImageController extends BaseController
{
    @Autowired
    private IAppMallProductImageService appMallProductImageService;

    /**
     * 查询商品图片列表
     */
    @Anonymous
    @PreAuthorize("@ss.hasPermi('mall:image:list')")
    @GetMapping("/list")
    public TableDataInfo list(AppMallProductImage appMallProductImage)
    {
        startPage();
        List<AppMallProductImage> list = appMallProductImageService.selectAppMallProductImageList(appMallProductImage);
        return getDataTable(list);
    }

    /**
     * 导出商品图片列表
     */
    @PreAuthorize("@ss.hasPermi('mall:image:export')")
    @Log(title = "商品图片", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute AppMallProductImage appMallProductImage)
    {
        List<AppMallProductImage> list = appMallProductImageService.selectAppMallProductImageList(appMallProductImage);
        ExcelUtil<AppMallProductImage> util = new ExcelUtil<>(AppMallProductImage.class);
        util.exportExcel(response, list, "商品图片数据");
    }

    /**
     * 获取商品图片详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:image:query')")
    @GetMapping(value = "/{imageId}")
    public AjaxResult getInfo(@PathVariable("imageId") String imageId)
    {
        return AjaxResult.success(appMallProductImageService.selectAppMallProductImageByImageId(imageId));
    }

    /**
     * 新增商品图片
     */
    @PreAuthorize("@ss.hasPermi('mall:image:add')")
    @Log(title = "商品图片", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppMallProductImage appMallProductImage)
    {
        return toAjax(appMallProductImageService.insertAppMallProductImage(appMallProductImage));
    }

    /**
     * 修改商品图片
     */
    @PreAuthorize("@ss.hasPermi('mall:image:edit')")
    @Log(title = "商品图片", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppMallProductImage appMallProductImage)
    {
        return toAjax(appMallProductImageService.updateAppMallProductImage(appMallProductImage));
    }

    /**
     * 删除商品图片
     */
    @PreAuthorize("@ss.hasPermi('mall:image:remove')")
    @Log(title = "商品图片", businessType = BusinessType.DELETE)
	@DeleteMapping("/{imageIds}")
    public AjaxResult remove(@PathVariable String[] imageIds)
    {
        return toAjax(appMallProductImageService.deleteAppMallProductImageByImageIds(imageIds));
    }
}
