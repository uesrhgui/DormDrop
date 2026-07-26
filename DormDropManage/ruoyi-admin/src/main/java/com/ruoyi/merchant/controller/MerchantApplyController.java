package com.ruoyi.merchant.controller;

import java.util.List;

import com.ruoyi.users.service.IUserService;
import jakarta.servlet.http.HttpServletResponse;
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
import com.ruoyi.merchant.domain.MerchantApply;
import com.ruoyi.merchant.service.IMerchantApplyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商家申请Controller
 * 
 * @author ruoyi
 * @date 2025-11-15
 */
@RestController
@RequestMapping("/merchant/merchant")
public class MerchantApplyController extends BaseController
{
    @Autowired
    private IMerchantApplyService merchantApplyService;
    @Autowired
    private IUserService userService;

    /**
     * 查询商家申请列表
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:list')")
    @GetMapping("/list")
    public TableDataInfo list(MerchantApply merchantApply)
    {
        startPage();
        List<MerchantApply> list = merchantApplyService.selectMerchantApplyList(merchantApply);
        return getDataTable(list);
    }

    /**
     * 导出商家申请列表
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:export')")
    @Log(title = "商家申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MerchantApply merchantApply)
    {
        List<MerchantApply> list = merchantApplyService.selectMerchantApplyList(merchantApply);
        ExcelUtil<MerchantApply> util = new ExcelUtil<MerchantApply>(MerchantApply.class);
        util.exportExcel(response, list, "商家申请数据");
    }

    /**
     * 获取商家申请详细信息
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(merchantApplyService.selectMerchantApplyById(id));
    }

    /**
     * 新增商家申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:add')")
    @Log(title = "商家申请", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MerchantApply merchantApply)
    {
        return toAjax(merchantApplyService.insertMerchantApply(merchantApply));
    }

    /**
     * 修改商家申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:edit')")
    @Log(title = "商家申请", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MerchantApply merchantApply)
    {
        return toAjax(merchantApplyService.updateMerchantApply(merchantApply));
    }

    /**
     * 删除商家申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:remove')")
    @Log(title = "商家申请", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(merchantApplyService.deleteMerchantApplyByIds(ids));
    }
    /**
     * 通过商家申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:edit')")
    @Log(title = "商家申请", businessType = BusinessType.UPDATE)
    @PutMapping("/pass")
    public AjaxResult pass(@RequestBody MerchantApply merchantApply){
        int pass = merchantApplyService.passMerchantApply(merchantApply);
        if (pass == 0){
            return error("商家申请审核失败");
        }
        return toAjax(userService.pass(merchantApply));
    }
    /**
     * 拒绝商家申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:edit')")
    @Log(title = "商家申请", businessType = BusinessType.UPDATE)
    @PutMapping("/reject")
    public AjaxResult reject(@RequestBody MerchantApply merchantApply){
        return toAjax(merchantApplyService.reject(merchantApply));
    }
}
