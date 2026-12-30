package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.domain.Goods;

import java.util.List;

/**
 * 首页商品推荐Service
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public interface RecommendService {

    /**
     * 基于协同过滤为用户推荐商品
     *
     * @param userId 用户ID
     * @param size   推荐数量
     * @return 推荐商品列表
     */
    List<Goods> recommend(Long userId, Integer size);
}
