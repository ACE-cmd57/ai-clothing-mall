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
import com.ruoyi.mall.domain.Address;
import com.ruoyi.mall.service.IAddressService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户收货地址（省市区合并）Controller
 *
 * @author chenziyi
 * @date 2025-10-28
 */
@RestController
@RequestMapping("/mall/address")
public class AddressController extends BaseController
{
    @Autowired
    private IAddressService mallAddressService;

    /**
     * 查询用户收货地址（省市区合并）列表
     */
    @PreAuthorize("@ss.hasPermi('mall:address:list')")
    @GetMapping("/list")
    public TableDataInfo list(Address mallAddress)
    {
        startPage();
        List<Address> list = mallAddressService.selectMallAddressList(mallAddress);
        return getDataTable(list);
    }

    /**
     * 导出用户收货地址（省市区合并）列表
     */
    @PreAuthorize("@ss.hasPermi('mall:address:export')")
    @Log(title = "用户收货地址（省市区合并）", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Address mallAddress)
    {
        List<Address> list = mallAddressService.selectMallAddressList(mallAddress);
        ExcelUtil<Address> util = new ExcelUtil<Address>(Address.class);
        util.exportExcel(response, list, "用户收货地址（省市区合并）数据");
    }

    /**
     * 获取用户收货地址（省市区合并）详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall:address:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(mallAddressService.selectMallAddressById(id));
    }

    /**
     * 新增用户收货地址（省市区合并）
     */
    @PreAuthorize("@ss.hasPermi('mall:address:add')")
    @Log(title = "用户收货地址（省市区合并）", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Address mallAddress)
    {
        return toAjax(mallAddressService.insertMallAddress(mallAddress));
    }

    /**
     * 修改用户收货地址（省市区合并）
     */
    @PreAuthorize("@ss.hasPermi('mall:address:edit')")
    @Log(title = "用户收货地址（省市区合并）", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Address mallAddress)
    {
        return toAjax(mallAddressService.updateMallAddress(mallAddress));
    }

    /**
     * 删除用户收货地址（省市区合并）
     */
    @PreAuthorize("@ss.hasPermi('mall:address:remove')")
    @Log(title = "用户收货地址（省市区合并）", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(mallAddressService.deleteMallAddressByIds(ids));
    }
}
