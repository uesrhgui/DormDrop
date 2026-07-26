package com.ruoyi.goodsapply.controller;

import java.util.List;

import com.ruoyi.goods.service.IGoodsService;
import com.ruoyi.merchant.domain.MerchantApply;
import com.ruoyi.util.imgUpdateByDisk;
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
import com.ruoyi.goodsapply.domain.GoodsApply;
import com.ruoyi.goodsapply.service.IGoodsApplyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商品申请Controller
 * 
 * @author ruoyi
 * @date 2025-11-16
 */
@RestController
@RequestMapping("/goodsapply/goodsapply")
public class GoodsApplyController extends BaseController
{
    @Autowired
    private IGoodsApplyService goodsApplyService;
    @Autowired
    private IGoodsService goodsService;

    /**
     * 查询商品申请列表
     */
    @PreAuthorize("@ss.hasPermi('goodsapply:goodsapply:list')")
    @GetMapping("/list")
    public TableDataInfo list(GoodsApply goodsApply)
    {
        startPage();
        List<GoodsApply> list = goodsApplyService.selectGoodsApplyList(goodsApply);
        return getDataTable(list);
    }

    /**
     * 导出商品申请列表
     */
    @PreAuthorize("@ss.hasPermi('goodsapply:goodsapply:export')")
    @Log(title = "商品申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GoodsApply goodsApply)
    {
        List<GoodsApply> list = goodsApplyService.selectGoodsApplyList(goodsApply);
        ExcelUtil<GoodsApply> util = new ExcelUtil<GoodsApply>(GoodsApply.class);
        util.exportExcel(response, list, "商品申请数据");
    }

    /**
     * 获取商品申请详细信息
     */
    @PreAuthorize("@ss.hasPermi('goodsapply:goodsapply:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(goodsApplyService.selectGoodsApplyById(id));
    }

    /**
     * 新增商品申请
     */
    @PreAuthorize("@ss.hasPermi('goodsapply:goodsapply:add')")
    @Log(title = "商品申请", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody GoodsApply goodsApply)
    {
        return toAjax(goodsApplyService.insertGoodsApply(goodsApply));
    }

    /**
     * 修改商品申请
     */
    @PreAuthorize("@ss.hasPermi('goodsapply:goodsapply:edit')")
    @Log(title = "商品申请", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody GoodsApply goodsApply)
    {
        return toAjax(goodsApplyService.updateGoodsApply(goodsApply));
    }

    /**
     * 删除商品申请
     */
    @PreAuthorize("@ss.hasPermi('goodsapply:goodsapply:remove')")
    @Log(title = "商品申请", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(goodsApplyService.deleteGoodsApplyByIds(ids));
    }

    /**
     * 通过商品申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:edit')")
    @Log(title = "商家申请", businessType = BusinessType.UPDATE)
    @PutMapping("/pass")
    public AjaxResult pass(@RequestBody GoodsApply goodsApply){
        int pass = goodsApplyService.passMerchantApply(goodsApply);
        if (pass == 0){
            return error("商家申请审核失败");
        }
        return toAjax(goodsService.pass(goodsApply));
    }
    /**
     * 拒绝商品申请
     */
    @PreAuthorize("@ss.hasPermi('merchant:merchant:edit')")
    @Log(title = "商家申请", businessType = BusinessType.UPDATE)
    @PutMapping("/reject")
    public AjaxResult reject(@RequestBody GoodsApply goodsApply){
        return toAjax(goodsApplyService.reject(goodsApply));
    }
}
