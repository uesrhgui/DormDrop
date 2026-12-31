package com.juntroy.dormdrop.controller;

import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AddReviewRequest;
import com.juntroy.dormdrop.request.vo.GoodsReviewVo;
import com.juntroy.dormdrop.request.vo.OrderReviewVo;
import com.juntroy.dormdrop.service.ReviewService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单评价Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/review")
public class ReviewController {

    @Resource
    private ReviewService reviewService;
    @Resource
    private UserService userService;

    /**
     * 提交订单评价
     */
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody AddReviewRequest request, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(reviewService.addReview(loginUser.getId(), request));
    }

    /**
     * 查询订单是否已评价
     */
    @GetMapping("/order")
    public BaseResponse<OrderReviewVo> orderReview(@RequestParam("orderId") Integer orderId,
                                                   HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(reviewService.getByOrderId(loginUser.getId(), orderId));
    }

    /**
     * 查询商品评价列表及平均分
     */
    @GetMapping("/goods")
    public BaseResponse<GoodsReviewVo> goodsReviews(@RequestParam("goodsId") Integer goodsId,
                                                    HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(reviewService.getGoodsReviews(loginUser.getId(), goodsId));
    }
}
