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
import com.ruoyi.mall.domain.AppCategory;
import com.ruoyi.mall.service.IAppCategoryService;

/**
 * 商品分类 - 移动端接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/app/category")
public class AppCategoryController extends BaseController
{
    @Autowired
    private IAppCategoryService appCategoryService;

    /**
     * 获取分类列表
     */
    @Anonymous
    @GetMapping("/list")
    public AjaxResult list(AppCategory appCategory)
    {
        List<AppCategory> list = appCategoryService.selectAppCategoryList(appCategory);
        return success(list);
    }

    /**
     * 获取分类树形结构（包含子分类）
     */
    @Anonymous
    @GetMapping("/tree")
    public AjaxResult tree()
    {
        List<AppCategory> tree = appCategoryService.selectCategoryTree();
        return success(tree);
    }

    /**
     * 根据分类编号获取详细信息
     */
    @Anonymous
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(appCategoryService.selectAppCategoryById(id));
    }
}