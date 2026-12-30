package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.Goodsapply;
import com.juntroy.dormdrop.domain.Merchantapply;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.service.GoodsapplyService;
import com.juntroy.dormdrop.service.MerchantapplyService;
import com.juntroy.dormdrop.service.OrdersService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 后台数据统计Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Resource
    private UserService userService;
    @Resource
    private GoodsService goodsService;
    @Resource
    private GoodsapplyService goodsapplyService;
    @Resource
    private MerchantapplyService merchantapplyService;
    @Resource
    private OrdersService ordersService;

    /**
     * 获取后台统计数据
     */
    @GetMapping("/stats")
    public BaseResponse<Map<String, Long>> stats(HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        Map<String, Long> stats = new HashMap<>();
        stats.put("userCount", userService.count());
        stats.put("goodsCount", goodsService.count());
        stats.put("pendingGoodsApplyCount",
                goodsapplyService.count(new QueryWrapper<Goodsapply>().eq("status", "待处理")));
        stats.put("pendingMerchantApplyCount",
                merchantapplyService.count(new QueryWrapper<Merchantapply>().eq("status", "待处理")));
        stats.put("orderCount", ordersService.count());
        return ResultUtils.success(stats);
    }
}
