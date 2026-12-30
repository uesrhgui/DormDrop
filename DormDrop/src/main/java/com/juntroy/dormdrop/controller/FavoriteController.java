package com.juntroy.dormdrop.controller;

import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.FavoriteRequest;
import com.juntroy.dormdrop.service.FavoriteService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品收藏Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;
    @Resource
    private UserService userService;

    /**
     * 收藏商品
     */
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody FavoriteRequest favoriteRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (favoriteRequest == null || favoriteRequest.getGoodsId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        return ResultUtils.success(favoriteService.addFavorite(loginUser.getId(), favoriteRequest.getGoodsId()));
    }

    /**
     * 取消收藏
     */
    @PostMapping("/cancel")
    public BaseResponse<Boolean> cancel(@RequestBody FavoriteRequest favoriteRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (favoriteRequest == null || favoriteRequest.getGoodsId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        return ResultUtils.success(favoriteService.cancelFavorite(loginUser.getId(), favoriteRequest.getGoodsId()));
    }

    /**
     * 查看我的收藏
     */
    @GetMapping("/list")
    public BaseResponse<List<Goods>> list(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(favoriteService.listFavoriteGoods(loginUser.getId()));
    }

    /**
     * 查询商品是否已收藏
     */
    @GetMapping("/status")
    public BaseResponse<Boolean> status(Integer goodsId, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (goodsId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        return ResultUtils.success(favoriteService.isFavorite(loginUser.getId(), goodsId));
    }
}
