package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.Merchantapply;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AdminMerchantapplyListRequest;
import com.juntroy.dormdrop.request.IdRequest;
import com.juntroy.dormdrop.service.MerchantapplyService;
import com.juntroy.dormdrop.service.UserService;
import com.juntroy.dormdrop.util.ExcelUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 后台商家申请管理Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/admin/merchantapply")
public class AdminMerchantapplyController {

    @Resource
    private MerchantapplyService merchantapplyService;
    @Resource
    private UserService userService;

    /**
     * 分页查询商家申请列表
     */
    @PostMapping("/list")
    public BaseResponse<Page<Merchantapply>> list(@RequestBody AdminMerchantapplyListRequest request,
                                                  HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(merchantapplyService.adminList(request));
    }

    /**
     * 通过商家申请
     */
    @PostMapping("/pass")
    public BaseResponse<Boolean> pass(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        return ResultUtils.success(merchantapplyService.pass(idRequest.getId()));
    }

    /**
     * 拒绝商家申请
     */
    @PostMapping("/reject")
    public BaseResponse<Boolean> reject(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        return ResultUtils.success(merchantapplyService.reject(idRequest.getId()));
    }

    /**
     * 导出商家申请列表
     */
    @PostMapping("/export")
    public void export(@RequestBody AdminMerchantapplyListRequest request, HttpServletRequest httpRequest,
                       HttpServletResponse response) {
        userService.getAdminUser(httpRequest);
        List<Merchantapply> applyList = merchantapplyService.adminListAll(request);
        List<String> headers = Arrays.asList("申请ID", "申请人ID", "申请时间", "处理时间", "处理状态");
        List<List<Object>> rows = new ArrayList<>();
        for (Merchantapply apply : applyList) {
            List<Object> row = new ArrayList<>();
            row.add(apply.getId());
            row.add(apply.getApplicantId());
            row.add(apply.getApplyTime());
            row.add(apply.getHandleTime());
            row.add(apply.getStatus());
            rows.add(row);
        }
        ExcelUtil.export(response, "商家申请数据", "商家申请", headers, rows);
    }
}
