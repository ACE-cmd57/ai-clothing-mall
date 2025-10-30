package com.ruoyi.mall.controller;

import java.util.List;

import com.ruoyi.common.annotation.Anonymous;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.mall.domain.AppProduct;
import com.ruoyi.mall.service.IAppProductService;

/**
 * 商品 - 移动端接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/app/product")
public class AppProductController extends BaseController
{
    @Autowired
    private IAppProductService appProductService;

    /**
     * 查询商品列表
     */
    @Anonymous
    @GetMapping("/list")
    public TableDataInfo list(AppProduct appProduct)
    {
        startPage();
        List<AppProduct> list = appProductService.selectAppProductList(appProduct);
        return getDataTable(list);
    }

    /**
     * 获取商品详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(appProductService.selectAppProductById(id));
    }

    /**
     * 根据分类ID查询商品列表
     */
    @GetMapping("/category/{categoryId}")
    public TableDataInfo getByCategoryId(@PathVariable("categoryId") Long categoryId)
    {
        startPage();
        List<AppProduct> list = appProductService.selectProductsByCategoryId(categoryId);
        return getDataTable(list);
    }
}