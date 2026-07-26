package com.juntroy.dormdrop.controller;

import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.Goodsapply;
import com.juntroy.dormdrop.domain.Merchantapply;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.GetGoodsApplationRequest;
import com.juntroy.dormdrop.request.GoodsAddRequest;
import com.juntroy.dormdrop.service.GoodsapplyService;
import com.juntroy.dormdrop.service.MerchantapplyService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author JunTroy
 * &#064;email  1437743263@qq.com
 */
@RestController
@RequestMapping("/application")
public class ApplicationController {

    @Resource
    private MerchantapplyService merchantapplyService;
    @Resource
    private GoodsapplyService goodsapplyService;
    @Resource
    private UserService userService;

    /**
     * 商家申请
     * @author 赵英新
     */
    @RequestMapping("/merchantsAdd")
    public BaseResponse<Boolean> add(HttpServletRequest  request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Long id = loginUser.getId();
        return ResultUtils.success(merchantapplyService.add(id));
    }

    /**
     * 查看商家申请
     * @author 赵英新
     */
    @RequestMapping("/merchantsSearch")
    public BaseResponse<List<Merchantapply>> merchantsSearch(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Long userId = loginUser.getId();
        return ResultUtils.success(merchantapplyService.searchMerchantsByUserId(userId));
    }

    /**
     * 取消商家申请
     * @author 赵英新
     */
    @RequestMapping("/merchantsCancel")
    public BaseResponse<Boolean> merchantsCancel(Integer id, HttpServletRequest request) {
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Long userId = loginUser.getId();
        return ResultUtils.success(merchantapplyService.cancel(id, userId));
    }

    /**
     * 商品申请
     * @author 刘民
     */
    @RequestMapping("goodsAdd")
    public BaseResponse<Boolean> addGoods(@RequestBody GoodsAddRequest goodsAddRequest, HttpServletRequest request) {
        Long userId = getUserByDb(request);
        if (goodsAddRequest== null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(goodsapplyService.addGoods(userId, goodsAddRequest));
    }

    /**
     * 商品申请图片上传
     * @author 刘民
     */
    @RequestMapping("goodsAddImg")
    public BaseResponse<Boolean> addGoodsImg(MultipartFile file, HttpServletRequest request) {
        Long userId = getUserByDb(request);
        return ResultUtils.success(goodsapplyService.addGoodsImg(userId, file));
    }


    /**
     * 取消商品申请
     * @author 刘民
     */
    @RequestMapping("/goodsCancel")
    public BaseResponse<Boolean> goodsCancel(Integer id, HttpServletRequest request) {
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        Long userId = getUserByDb(request);
        return ResultUtils.success(goodsapplyService.cancel(id, userId));
    }

    /**
     * 查看商品申请
     * @author 刘民
     */
    @RequestMapping("/goodsSearch")
    public BaseResponse<List<Goodsapply>> goodsSearch(@RequestBody GetGoodsApplationRequest getGoodsApplationRequest, HttpServletRequest request) {
        Long userId = getUserByDb(request);
        String status = getGoodsApplationRequest.getStatus();
        return ResultUtils.success(goodsapplyService.searchGoodsByUserId(userId, status));
    }

    /**
     * 获取当前登录用户的id
     * @author 刘民
     */
    private Long getUserByDb(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Long userId = loginUser.getId();
        User user = userService.getById(userId);
        if (user.getUserRole() == UserConstant.DEFAULT_ROLE){
            throw new BusinessException(ErrorCode.NO_AUTH, "用户不是商家");
        }
        return userId;
    }
}
