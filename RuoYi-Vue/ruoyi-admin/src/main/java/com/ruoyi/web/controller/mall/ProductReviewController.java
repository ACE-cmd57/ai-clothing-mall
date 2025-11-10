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
import com.ruoyi.mall.domain.ProductReview;
import com.ruoyi.mall.service.IProductReviewService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商品评价Controller
 *
 * @author chenziyi
 * @date 2025-10-28
 */
@RestController
@RequestMapping("/mall/review")
public class ProductReviewController extends BaseController
{
    @Autowired
    private IProductReviewService mallProductReviewService;

    /**
     * 查询商品评价列表
     */
    @PreAuthorize("@ss.hasPermi('mall:review:list')")
    @GetMapping("/list")
    public TableDataInfo list(ProductReview productReview)
    {
        startPage();
        List<ProductReview> list = mallProductReviewService.selectMallProductReviewList(productReview);
        return getDataTable(list);
    }

    /**
     * 根据订单ID查询商品评价列表
     */
    @PreAuthorize("@ss.hasPermi('mall:review:list')")
    @GetMapping("/listByOrderId/{orderId}")
    public AjaxResult listByOrderId(@PathVariable("orderId") Integer orderId)
    {
        List<ProductReview> list = mallProductReviewService.selectMallProductReviewByOrderId(orderId);
        return AjaxResult.success(list);
    }



    /**
     * 导出商品评价列表
     */
    @PreAuthorize("@ss.hasPermi('mall:review:export')")
    @Log(title = "商品评价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProductReview productReview)
    {
        List<ProductReview> list = mallProductReviewService.selectMallProductReviewList(productReview);
        ExcelUtil<ProductReview> util = new ExcelUtil<ProductReview>(ProductReview.class);
        util.exportExcel(response, list, "商品评价数据");
    }

    /**
     * 获取商品评价详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:review:query')")
    @GetMapping(value = "/{reviewId}")
    public AjaxResult getInfo(@PathVariable("reviewId") Integer reviewId)
    {
        return AjaxResult.success(mallProductReviewService.selectMallProductReviewByReviewId(reviewId));
    }

    /**
     * 新增商品评价
     */
    @PreAuthorize("@ss.hasPermi('mall:review:add')")
    @Log(title = "商品评价", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProductReview productReview)
    {
        return toAjax(mallProductReviewService.insertMallProductReview(productReview));
    }

    /**
     * 修改商品评价
     */
    @PreAuthorize("@ss.hasPermi('mall:review:edit')")
    @Log(title = "商品评价", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProductReview productReview)
    {
        return toAjax(mallProductReviewService.updateMallProductReview(productReview));
    }

    /**
     * 删除商品评价
     */
    @PreAuthorize("@ss.hasPermi('mall:review:remove')")
    @Log(title = "商品评价", businessType = BusinessType.DELETE)
    @DeleteMapping("/{reviewIds}")
    public AjaxResult remove(@PathVariable Integer[] reviewIds)
    {
        return toAjax(mallProductReviewService.deleteMallProductReviewByReviewIds(reviewIds));
    }
}
