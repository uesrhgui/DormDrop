package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.OrderReview;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.GoodsMapper;
import com.juntroy.dormdrop.mapper.OrderReviewMapper;
import com.juntroy.dormdrop.mapper.UserMapper;
import com.juntroy.dormdrop.request.vo.MerchantDetailVo;
import com.juntroy.dormdrop.service.MerchantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * 商家详情Service实现
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Service
public class MerchantServiceImpl implements MerchantService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private OrderReviewMapper orderReviewMapper;

    @Override
    public MerchantDetailVo detail(Long userId, Long merchantId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (merchantId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商家ID不能为空");
        }
        User merchant = userMapper.selectById(merchantId);
        if (merchant == null || !Objects.equals(merchant.getUserRole(), UserConstant.SHOP_ROLE)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商家不存在");
        }
        MerchantDetailVo vo = new MerchantDetailVo();
        vo.setId(merchant.getId());
        vo.setMerchantName(merchant.getUsername());
        vo.setMerchantAvatar(merchant.getAvatarUrl());

        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        goodsQueryWrapper.eq("merchantId", merchantId);
        goodsQueryWrapper.eq("status", 0);
        goodsQueryWrapper.orderByDesc("soldNum");
        goodsQueryWrapper.orderByDesc("id");
        List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);
        vo.setGoodsList(goodsList);
        vo.setGoodsCount(goodsList.size());

        QueryWrapper<OrderReview> reviewQueryWrapper = new QueryWrapper<>();
        reviewQueryWrapper.eq("merchantId", merchantId);
        List<OrderReview> reviews = orderReviewMapper.selectList(reviewQueryWrapper);
        vo.setReviewCount((long) reviews.size());
        if (reviews.isEmpty()) {
            vo.setScore(merchant.getScore() != null ? merchant.getScore() : 0.0);
        } else {
            int ratingSum = 0;
            for (OrderReview review : reviews) {
                if (review.getRating() != null) {
                    ratingSum += review.getRating();
                }
            }
            vo.setScore(BigDecimal.valueOf(ratingSum)
                    .divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP)
                    .doubleValue());
        }
        return vo;
    }
}
