package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Goodsclass;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AdminGoodsListRequest;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.service.GoodsclassService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台商品管理Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/admin/goods")
public class AdminGoodsController {

    @Resource
    private GoodsService goodsService;
    @Resource
    private GoodsclassService goodsclassService;
    @Resource
    private UserService userService;

    /**
     * 分页查询商品列表
     */
    @PostMapping("/list")
    public BaseResponse<Page<Goods>> list(@RequestBody AdminGoodsListRequest request, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(goodsService.adminList(request));
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/detail")
    public BaseResponse<Goods> detail(Integer id, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        Goods goods = goodsService.getById(id);
        if (goods == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        return ResultUtils.success(goods);
    }

    /**
     * 获取所有商品分类
     */
    @GetMapping("/classes")
    public BaseResponse<List<Goodsclass>> classes(HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(goodsclassService.list());
    }

    /**
     * 新增商品
     */
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody Goods goods, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(goodsService.adminAdd(goods));
    }

    /**
     * 修改商品
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> update(@RequestBody Goods goods, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(goodsService.adminUpdate(goods));
    }

    /**
     * 批量删除商品
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> delete(@RequestBody List<Integer> ids, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(goodsService.adminDelete(ids));
    }

    /**
     * 导出商品列表
     */
    @PostMapping("/export")
    public void export(@RequestBody AdminGoodsListRequest request, HttpServletRequest httpRequest,
                       HttpServletResponse response) {
        userService.getAdminUser(httpRequest);
        List<Goods> goodsList = goodsService.adminListAll(request);
        Map<Integer, String> classMap = new HashMap<>();
        for (Goodsclass goodsclass : goodsclassService.list()) {
            classMap.put(goodsclass.getId(), goodsclass.getName());
        }
        List<String> headers = Arrays.asList("商品ID", "商家ID", "商品名称", "商品图片", "商品价格",
                "已售数", "剩余数量", "生产时间", "保质期(天)", "商品说明", "换物备注", "状态", "商品类型");
        List<List<Object>> rows = new ArrayList<>();
        for (Goods goods : goodsList) {
            List<Object> row = new ArrayList<>();
            row.add(goods.getId());
            row.add(goods.getMerchantId());
            row.add(goods.getGoodsName());
            row.add(goods.getGoodsImg());
            row.add(goods.getGoodsPrice());
            row.add(goods.getSoldNum());
            row.add(goods.getRemainNum());
            row.add(goods.getGoodsTime());
            row.add(goods.getGoodsShelf());
            row.add(goods.getGoodsDesc());
            row.add(goods.getExchangeNote());
            row.add(goods.getStatus() != null && goods.getStatus() == 1 ? "已下架" : "正常");
            row.add(classMap.get(goods.getGoodsClass()));
            rows.add(row);
        }
        ExcelUtil.export(response, "商品数据", "商品", headers, rows);
    }
}
