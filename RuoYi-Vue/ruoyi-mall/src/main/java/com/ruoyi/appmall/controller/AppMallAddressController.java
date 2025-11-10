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
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.appmall.domain.AppMallAddress;
import com.ruoyi.appmall.service.IAppMallAddressService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户收货地址Controller（移动端）
 * 
 * @author ruoyi
 * @date 2025-11-04
 */
@RestController
@RequestMapping("/app/mall/address")
public class AppMallAddressController extends BaseController
{
    @Autowired
    private IAppMallAddressService appMallAddressService;

    /**
     * 查询用户收货地址列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppMallAddress appMallAddress)
    {
        // 自动设置当前用户ID，确保只能查询自己的地址
        Long userId = SecurityUtils.getUserId();
        appMallAddress.setUserId(userId);
        appMallAddress.setStatus(1); // 只查询状态为正常的地址
        
        startPage();
        List<AppMallAddress> list = appMallAddressService.selectAppMallAddressList(appMallAddress);
        return getDataTable(list);
    }

    /**
     * 导出用户收货地址列表
     */
    @PreAuthorize("@ss.hasPermi('mall:address:export')")
    @Log(title = "用户收货地址", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute AppMallAddress appMallAddress)
    {
        List<AppMallAddress> list = appMallAddressService.selectAppMallAddressList(appMallAddress);
        ExcelUtil<AppMallAddress> util = new ExcelUtil<AppMallAddress>(AppMallAddress.class);
        util.exportExcel(response, list, "用户收货地址数据");
    }

    /**
     * 获取用户收货地址详细信息
     */
    @GetMapping(value = "/{addressId}")
    public AjaxResult getInfo(@PathVariable("addressId") Long addressId)
    {
        AppMallAddress address = appMallAddressService.selectAppMallAddressByAdressId(addressId);
        
        // 安全检查：确保只能查询自己的地址
        if (address != null)
        {
            Long userId = SecurityUtils.getUserId();
            if (!address.getUserId().equals(userId))
            {
                return error("无权访问该地址");
            }
        }
        
        return AjaxResult.success(address);
    }

    /**
     * 新增用户收货地址
     */
    @Log(title = "用户收货地址", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppMallAddress appMallAddress)
    {
        // 设置当前用户ID
        Long userId = SecurityUtils.getUserId();
        appMallAddress.setUserId(userId);
        
        // 设置状态为正常
        if (appMallAddress.getStatus() == null)
        {
            appMallAddress.setStatus(1);
        }
        
        // 如果isDefault为null，设置为0
        if (appMallAddress.getIsDefault() == null)
        {
            appMallAddress.setIsDefault(0);
        }
        
        return toAjax(appMallAddressService.insertAppMallAddress(appMallAddress));
    }

    /**
     * 修改用户收货地址
     */
    @Log(title = "用户收货地址", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppMallAddress appMallAddress)
    {
        // 安全检查：确保只能修改自己的地址
        AppMallAddress oldAddress = appMallAddressService.selectAppMallAddressByAdressId(appMallAddress.getAdressId());
        if (oldAddress != null)
        {
            Long userId = SecurityUtils.getUserId();
            if (!oldAddress.getUserId().equals(userId))
            {
                return error("无权修改该地址");
            }
        }
        else
        {
            return error("地址不存在");
        }
        
        return toAjax(appMallAddressService.updateAppMallAddress(appMallAddress));
    }

    /**
     * 删除用户收货地址
     */
    @Log(title = "用户收货地址", businessType = BusinessType.DELETE)
    @DeleteMapping("/{addressIds}")
    public AjaxResult remove(@PathVariable Long[] addressIds)
    {
        // 安全检查：确保只能删除自己的地址
        Long userId = SecurityUtils.getUserId();
        for (Long addressId : addressIds)
        {
            AppMallAddress address = appMallAddressService.selectAppMallAddressByAdressId(addressId);
            if (address != null && !address.getUserId().equals(userId))
            {
                return error("无权删除该地址");
            }
        }
        
        return toAjax(appMallAddressService.deleteAppMallAddressByAdressIds(addressIds));
    }

    /**
     * 设置默认地址
     */
    @Log(title = "设置默认地址", businessType = BusinessType.UPDATE)
    @PutMapping("/setDefault/{addressId}")
    public AjaxResult setDefault(@PathVariable Long addressId)
    {
        // 安全检查：确保只能修改自己的地址
        AppMallAddress address = appMallAddressService.selectAppMallAddressByAdressId(addressId);
        if (address == null)
        {
            return error("地址不存在");
        }
        
        Long userId = SecurityUtils.getUserId();
        if (!address.getUserId().equals(userId))
        {
            return error("无权修改该地址");
        }
        
        return toAjax(appMallAddressService.setDefaultAddress(addressId, userId));
    }
}

