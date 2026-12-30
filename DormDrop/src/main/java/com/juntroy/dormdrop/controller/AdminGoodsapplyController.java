package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AdminGoodsapplyListRequest;
import com.juntroy.dormdrop.request.IdRequest;
import com.juntroy.dormdrop.request.vo.AdminGoodsapplyVo;
import com.juntroy.dormdrop.service.GoodsapplyService;
import com.juntroy.dormdrop.service.UserService;
import com.juntroy.dormdrop.util.ExcelUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 后台商品申请管理Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/admin/goodsapply")
public class AdminGoodsapplyController {

    @Resource
    private GoodsapplyService goodsapplyService;
    @Resource
    private UserService userService;

    /**
     * 分页查询商品申请列表
     */
    @PostMapping("/list")
    public BaseResponse<Page<AdminGoodsapplyVo>> list(@RequestBody AdminGoodsapplyListRequest request,
                                                     HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(goodsapplyService.adminList(request));
    }

    /**
     * 获取商品申请详情
     */
    @GetMapping("/detail")
    public BaseResponse<AdminGoodsapplyVo> detail(Integer id, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(goodsapplyService.adminDetail(id));
    }

    /**
     * 通过商品申请
     */
    @PostMapping("/pass")
    public BaseResponse<Boolean> pass(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        return ResultUtils.success(goodsapplyService.pass(idRequest.getId()));
    }

    /**
     * 拒绝商品申请
     */
    @PostMapping("/reject")
    public BaseResponse<Boolean> reject(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        return ResultUtils.success(goodsapplyService.reject(idRequest.getId()));
    }

    /**
     * 导出商品申请列表
     */
    @PostMapping("/export")
    public void export(@RequestBody AdminGoodsapplyListRequest request, HttpServletRequest httpRequest,
                       HttpServletResponse response) {
        userService.getAdminUser(httpRequest);
        List<AdminGoodsapplyVo> applyList = goodsapplyService.adminListAll(request);
        List<String> headers = Arrays.asList("申请ID", "申请人ID", "商品名称", "商品图片", "商品价格",
                "数量", "商品类型", "生产时间", "保质期(天)", "商品说明", "换物备注", "申请时间", "处理时间", "处理状态");
        List<List<Object>> rows = new ArrayList<>();
        for (AdminGoodsapplyVo apply : applyList) {
            List<Object> row = new ArrayList<>();
            row.add(apply.getId());
            row.add(apply.getApplicantId());
            row.add(apply.getGoodsName());
            row.add(apply.getGoodsImg());
            row.add(apply.getGoodsPrice());
            row.add(apply.getGoodsNum());
            row.add(apply.getGoodsType());
            row.add(apply.getGoodsTime());
            row.add(apply.getGoodsShelf());
            row.add(apply.getGoodsDesc());
            row.add(apply.getExchangeNote());
            row.add(apply.getApplyTime());
            row.add(apply.getHandleTime());
            row.add(apply.getStatus());
            rows.add(row);
        }
        ExcelUtil.export(response, "商品申请数据", "商品申请", headers, rows);
    }
}
