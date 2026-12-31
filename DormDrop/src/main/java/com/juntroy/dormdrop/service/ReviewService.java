package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.request.AddReviewRequest;
import com.juntroy.dormdrop.request.vo.GoodsReviewVo;
import com.juntroy.dormdrop.request.vo.OrderReviewVo;

/**
 * 订单评价Service
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public interface ReviewService {

    Boolean addReview(Long userId, AddReviewRequest request);

    OrderReviewVo getByOrderId(Long userId, Integer orderId);

    GoodsReviewVo getGoodsReviews(Long userId, Integer goodsId);
}
