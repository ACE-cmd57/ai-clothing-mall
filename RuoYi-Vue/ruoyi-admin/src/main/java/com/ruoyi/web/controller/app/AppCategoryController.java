package com.ruoyi.web.controller.app;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.AppCategory;
import com.ruoyi.system.service.IAppCategoryService;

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
    @GetMapping("/list")
    public AjaxResult list(AppCategory appCategory)
    {
        List<AppCategory> list = appCategoryService.selectAppCategoryList(appCategory);
        return success(list);
    }

    /**
     * 获取分类树形结构（包含子分类）
     */
    @GetMapping("/tree")
    public AjaxResult tree()
    {
        List<AppCategory> tree = appCategoryService.selectCategoryTree();
        return success(tree);
    }

    /**
     * 根据分类编号获取详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(appCategoryService.selectAppCategoryById(id));
    }
}

