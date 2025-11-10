package com.ruoyi.appmall.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.annotation.Anonymous;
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
import com.ruoyi.appmall.domain.AppMallProductReview;
import com.ruoyi.appmall.service.IAppMallProductReviewService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商品评价Controller
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
@RestController
@RequestMapping("/app/mall/review")
public class AppMallProductReviewController extends BaseController
{
    @Autowired
    private IAppMallProductReviewService appMallProductReviewService;

    /**
     * 查询商品评价列表
     */
    @Anonymous
    @PreAuthorize("@ss.hasPermi('mall:review:list')")
    @GetMapping("/list")
    public TableDataInfo list(AppMallProductReview appMallProductReview)
    {
        startPage();
        List<AppMallProductReview> list = appMallProductReviewService.selectAppMallProductReviewList(appMallProductReview);
        return getDataTable(list);
    }

    /**
     * 导出商品评价列表
     */
    @PreAuthorize("@ss.hasPermi('mall:review:export')")
    @Log(title = "商品评价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute AppMallProductReview appMallProductReview)
    {
        List<AppMallProductReview> list = appMallProductReviewService.selectAppMallProductReviewList(appMallProductReview);
        ExcelUtil<AppMallProductReview> util = new ExcelUtil<AppMallProductReview>(AppMallProductReview.class);
        util.exportExcel(response, list, "商品评价数据");
    }

    /**
     * 获取商品评价详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:review:query')")
    @GetMapping(value = "/{reviewId}")
    public AjaxResult getInfo(@PathVariable("reviewId") String reviewId)
    {
        return AjaxResult.success(appMallProductReviewService.selectAppMallProductReviewByReviewId(reviewId));
    }

    /**
     * 新增商品评价
     */
    @PreAuthorize("@ss.hasPermi('mall:review:add')")
    @Log(title = "商品评价", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppMallProductReview appMallProductReview)
    {
        return toAjax(appMallProductReviewService.insertAppMallProductReview(appMallProductReview));
    }

    /**
     * 修改商品评价
     */
    @PreAuthorize("@ss.hasPermi('mall:review:edit')")
    @Log(title = "商品评价", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppMallProductReview appMallProductReview)
    {
        return toAjax(appMallProductReviewService.updateAppMallProductReview(appMallProductReview));
    }

    /**
     * 删除商品评价
     */
    @PreAuthorize("@ss.hasPermi('mall:review:remove')")
    @Log(title = "商品评价", businessType = BusinessType.DELETE)
	@DeleteMapping("/{reviewIds}")
    public AjaxResult remove(@PathVariable String[] reviewIds)
    {
        return toAjax(appMallProductReviewService.deleteAppMallProductReviewByReviewIds(reviewIds));
    }
}
