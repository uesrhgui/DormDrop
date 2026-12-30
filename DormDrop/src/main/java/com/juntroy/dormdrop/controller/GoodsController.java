package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Goodsclass;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.GoodsSearchRequest;
import com.juntroy.dormdrop.request.UpdateGoodsRequest;
import com.juntroy.dormdrop.request.UpdateGoodsTimeRequest;
import com.juntroy.dormdrop.request.vo.GetGoodsVo;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.service.GoodsclassService;
import com.juntroy.dormdrop.service.RecommendService;
import com.juntroy.dormdrop.service.SearchRecordService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {
    @Resource
    private GoodsService goodsService;
    @Resource
    private UserService userService;
    @Resource
    private GoodsclassService goodsclassService;
    @Resource
    private SearchRecordService searchRecordService;
    @Resource
    private RecommendService recommendService;

    /**
     * 浏览商品
     * @author 刘民
     */
    @RequestMapping("/search")
    public BaseResponse<Page<Goods>> search(@RequestBody GoodsSearchRequest goodsSearchRequest, HttpServletRequest  request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (goodsSearchRequest == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        if (goodsSearchRequest.getGoodsClass() == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品类型不能为空");
        }
        Page<Goods> goodsPage = goodsService.search(goodsSearchRequest);
        searchRecordService.addSearchRecord(loginUser.getId(), goodsSearchRequest.getGoodsName(),
                goodsSearchRequest.getGoodsClass());
        return ResultUtils.success(goodsPage);
    }

    /**
     * 商品详情
     * @author 刘民
     */
    @GetMapping("/detail")
    public BaseResponse<GetGoodsVo> detail(Integer id, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(goodsService.getGoodsById(id));
    }

    /**
     * 查看自己的商品
     * @author 刘民
     */
    @GetMapping("/myGoods")
    public BaseResponse<List<Goods>> myGoods(String goodsName ,HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        User user = userService.getById(loginUser.getId());
        if (user.getUserRole() != UserConstant.SHOP_ROLE){
            throw new BusinessException(ErrorCode.NO_AUTH, "用户不是商家");
        }
        return ResultUtils.success(goodsService.myGoods(loginUser.getId(), goodsName));
    }

    /**
     * 修改自己的商品
     * @author 刘民
     */
    @RequestMapping("/update")
    public BaseResponse<Boolean> update(@RequestBody UpdateGoodsRequest updateRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Goods byId = goodsService.getById(updateRequest.getId());
        if (!byId.getMerchantId().equals(loginUser.getId())){
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限修改");
        }
        return ResultUtils.success(goodsService.updateGoods(updateRequest));
    }

    /**
     * 上新日期
     * @author 刘民
     */
    @RequestMapping("/updateTime")
    public BaseResponse<Boolean> updateTime(@RequestBody UpdateGoodsTimeRequest updateRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (updateRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        if (updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品id不能为空");
        }
        Goods byId = goodsService.getById(updateRequest.getId());
        if (!byId.getMerchantId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "你只能修改自己的商品");
        }
        return ResultUtils.success(goodsService.updateTime(updateRequest));
    }

    /**
     * 查看所有分类
     * @author 孟杨博
     */
    @RequestMapping("/allClass")
    public BaseResponse<List<Goodsclass>> allClass(HttpServletRequest  request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(goodsclassService.list());
    }

    /**
     * 首页个性化商品推荐
     */
    @GetMapping("/recommend")
    public BaseResponse<List<Goods>> recommend(Integer size, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(recommendService.recommend(loginUser.getId(), size));
    }
}
