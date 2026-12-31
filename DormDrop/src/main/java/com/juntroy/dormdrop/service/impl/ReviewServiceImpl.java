package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.OrderReview;
import com.juntroy.dormdrop.domain.Orders;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.OrderReviewMapper;
import com.juntroy.dormdrop.mapper.OrdersMapper;
import com.juntroy.dormdrop.mapper.UserMapper;
import com.juntroy.dormdrop.request.AddReviewRequest;
import com.juntroy.dormdrop.request.vo.GoodsReviewVo;
import com.juntroy.dormdrop.request.vo.OrderReviewVo;
import com.juntroy.dormdrop.service.ReviewService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 订单评价Service实现
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private static final int MAX_CONTENT_LENGTH = 1000;

    @Resource
    private OrderReviewMapper orderReviewMapper;
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addReview(Long userId, AddReviewRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null || request.getOrderId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单ID不能为空");
        }
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "评分必须为1-5星");
        }
        if (StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写评价内容");
        }
        String content = request.getContent().trim();
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "评价内容不能超过1000个字符");
        }
        Orders order = ordersMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "只能评价自己的订单");
        }
        if (!"已完成".equals(order.getOrderState())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单完成后才能评价");
        }
        QueryWrapper<OrderReview> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("orderId", order.getId());
        if (orderReviewMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该订单已评价");
        }
        OrderReview review = new OrderReview();
        review.setOrderId(order.getId());
        review.setUserId(userId);
        review.setGoodsId(order.getGoodsId());
        review.setMerchantId(order.getMerchantId());
        review.setRating(request.getRating());
        review.setContent(content);
        review.setCreateTime(new Date());
        orderReviewMapper.insert(review);
        updateMerchantScore(order.getMerchantId());
        return true;
    }

    @Override
    public OrderReviewVo getByOrderId(Long userId, Integer orderId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (orderId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单ID不能为空");
        }
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        QueryWrapper<OrderReview> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("orderId", orderId);
        OrderReview review = orderReviewMapper.selectOne(queryWrapper);
        if (review == null) {
            return null;
        }
        return toVo(review, new HashMap<>());
    }

    @Override
    public GoodsReviewVo getGoodsReviews(Long userId, Integer goodsId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (goodsId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        QueryWrapper<OrderReview> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("goodsId", goodsId);
        queryWrapper.orderByDesc("createTime");
        queryWrapper.orderByDesc("id");
        List<OrderReview> reviews = orderReviewMapper.selectList(queryWrapper);
        Map<Long, User> userCache = new HashMap<>();
        List<OrderReviewVo> reviewVos = new ArrayList<>();
        int ratingSum = 0;
        for (OrderReview review : reviews) {
            reviewVos.add(toVo(review, userCache));
            if (review.getRating() != null) {
                ratingSum += review.getRating();
            }
        }
        GoodsReviewVo vo = new GoodsReviewVo();
        vo.setReviewCount((long) reviews.size());
        if (reviews.isEmpty()) {
            vo.setAvgScore(0.0);
        } else {
            vo.setAvgScore(BigDecimal.valueOf(ratingSum)
                    .divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP)
                    .doubleValue());
        }
        vo.setReviews(reviewVos);
        return vo;
    }

    private OrderReviewVo toVo(OrderReview review, Map<Long, User> userCache) {
        OrderReviewVo vo = new OrderReviewVo();
        BeanUtils.copyProperties(review, vo);
        User user = getCachedUser(userCache, review.getUserId());
        if (user != null) {
            vo.setReviewerName(user.getUsername());
            vo.setReviewerAvatar(user.getAvatarUrl());
        }
        return vo;
    }

    private void updateMerchantScore(Long merchantId) {
        if (merchantId == null) {
            return;
        }
        QueryWrapper<OrderReview> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchantId", merchantId);
        List<OrderReview> reviews = orderReviewMapper.selectList(queryWrapper);
        if (reviews.isEmpty()) {
            return;
        }
        int ratingSum = 0;
        for (OrderReview review : reviews) {
            if (review.getRating() != null) {
                ratingSum += review.getRating();
            }
        }
        double avgScore = BigDecimal.valueOf(ratingSum)
                .divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP)
                .doubleValue();
        User update = new User();
        update.setId(merchantId);
        update.setScore(avgScore);
        userMapper.updateById(update);
    }

    private User getCachedUser(Map<Long, User> userCache, Long userId) {
        if (userId == null) {
            return null;
        }
        if (userCache.containsKey(userId)) {
            return userCache.get(userId);
        }
        User user = userMapper.selectById(userId);
        userCache.put(userId, user);
        return user;
    }
}
