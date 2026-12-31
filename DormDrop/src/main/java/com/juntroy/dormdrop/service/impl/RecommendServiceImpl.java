package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.juntroy.dormdrop.domain.Favorite;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Orders;
import com.juntroy.dormdrop.domain.SearchRecord;
import com.juntroy.dormdrop.service.FavoriteService;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.service.OrdersService;
import com.juntroy.dormdrop.service.RecommendService;
import com.juntroy.dormdrop.service.SearchRecordService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 基于物品的协同过滤推荐（ItemCF）
 * 交互数据来源：下单记录、收藏记录、搜索记录
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Service
public class RecommendServiceImpl implements RecommendService {

    /**
     * 下单行为权重
     */
    private static final double PURCHASE_WEIGHT = 5.0;

    /**
     * 收藏行为权重
     */
    private static final double FAVORITE_WEIGHT = 3.0;

    /**
     * 搜索行为权重
     */
    private static final double SEARCH_WEIGHT = 1.0;

    private static final int DEFAULT_SIZE = 10;

    private static final int MAX_SIZE = 30;

    /**
     * 单条搜索记录最多关联的商品数量
     */
    private static final int MAX_SEARCH_MATCH_GOODS = 5;

    /**
     * 计入推荐的订单状态（已付款及之后，排除待付款和已取消）
     */
    private static final List<String> PAID_ORDER_STATES = Arrays.asList("待发货", "配送中", "已送达", "已完成");

    @Resource
    private OrdersService ordersService;
    @Resource
    private FavoriteService favoriteService;
    @Resource
    private SearchRecordService searchRecordService;
    @Resource
    private GoodsService goodsService;

    @Override
    public List<Goods> recommend(Long userId, Integer size) {
        int recommendSize = size == null || size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        List<Goods> allGoods = goodsService.list();
        Map<Integer, Goods> goodsMap = new HashMap<>();
        for (Goods goods : allGoods) {
            goodsMap.put(goods.getId(), goods);
        }

        Map<Long, Map<Integer, Double>> userItemScores = buildUserItemScores(allGoods);
        Map<Integer, Double> targetScores = userItemScores.getOrDefault(userId, Collections.emptyMap());
        Map<Integer, Double> candidateScores = new HashMap<>();

        if (!targetScores.isEmpty()) {
            Map<Integer, Map<Long, Double>> itemUserScores = buildItemUserScores(userItemScores);
            for (Map.Entry<Integer, Double> targetEntry : targetScores.entrySet()) {
                Integer targetGoodsId = targetEntry.getKey();
                Map<Long, Double> targetVector = itemUserScores.get(targetGoodsId);
                if (targetVector == null) {
                    continue;
                }
                for (Map.Entry<Integer, Map<Long, Double>> itemEntry : itemUserScores.entrySet()) {
                    Integer candidateGoodsId = itemEntry.getKey();
                    if (candidateGoodsId.equals(targetGoodsId) || targetScores.containsKey(candidateGoodsId)) {
                        continue;
                    }
                    double similarity = cosineSimilarity(targetVector, itemEntry.getValue());
                    if (similarity > 0) {
                        candidateScores.merge(candidateGoodsId, targetEntry.getValue() * similarity, Double::sum);
                    }
                }
            }
        }

        List<Map.Entry<Integer, Double>> sortedCandidates = new ArrayList<>(candidateScores.entrySet());
        sortedCandidates.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        List<Goods> result = new ArrayList<>();
        Set<Integer> resultIds = new HashSet<>();
        for (Map.Entry<Integer, Double> entry : sortedCandidates) {
            if (result.size() >= recommendSize) {
                break;
            }
            Goods goods = goodsMap.get(entry.getKey());
            if (!isRecommendable(goods, userId, targetScores)) {
                continue;
            }
            result.add(goods);
            resultIds.add(goods.getId());
        }

        // 协同过滤结果不足时，用热门商品补齐（冷启动）
        if (result.size() < recommendSize) {
            List<Goods> popularGoods = new ArrayList<>(allGoods);
            popularGoods.sort((a, b) -> {
                int soldA = a.getSoldNum() == null ? 0 : a.getSoldNum();
                int soldB = b.getSoldNum() == null ? 0 : b.getSoldNum();
                if (soldA != soldB) {
                    return Integer.compare(soldB, soldA);
                }
                return Integer.compare(b.getId(), a.getId());
            });
            for (Goods goods : popularGoods) {
                if (result.size() >= recommendSize) {
                    break;
                }
                if (!isRecommendable(goods, userId, targetScores)) {
                    continue;
                }
                if (resultIds.add(goods.getId())) {
                    result.add(goods);
                }
            }
        }
        return result;
    }

    private boolean isRecommendable(Goods goods, Long userId, Map<Integer, Double> targetScores) {
        if (goods == null || goods.getStatus() == null || goods.getStatus() == 1) {
            return false;
        }
        if (targetScores != null && targetScores.containsKey(goods.getId())) {
            return false;
        }
        return !Objects.equals(goods.getMerchantId(), userId);
    }

    @Override
    public String buildWelcomeMessage(Long userId) {
        if (userId == null) {
            return "您好，我是DormDrop AI助手，有什么可以帮您？";
        }
        List<Goods> recommended = recommend(userId, 3);
        String focus = findRecentFocus(userId);
        StringBuilder message = new StringBuilder();
        if (StringUtils.isNotBlank(focus)) {
            message.append("我注意到您最近关注「**").append(focus).append("**」，为您推荐以下商品：");
        } else {
            message.append("您好，我是DormDrop AI助手！为您推荐以下商品：");
        }
        if (recommended.isEmpty()) {
            message.append("\n\n暂时没有可推荐的商品，您可以先逛逛首页，或者直接问我订单相关问题～");
            return message.toString();
        }
        message.append("\n\n");
        for (int i = 0; i < recommended.size(); i++) {
            Goods goods = recommended.get(i);
            message.append(i + 1).append(". **").append(goods.getGoodsName()).append("**");
            if (goods.getGoodsPrice() != null) {
                message.append("（¥").append(goods.getGoodsPrice()).append("）");
            }
            message.append("\n");
        }
        message.append("\n可以继续向我询问订单或商品相关问题哦～");
        return message.toString();
    }

    /**
     * 获取用户最近关注的关键词或商品
     */
    private String findRecentFocus(Long userId) {
        List<SearchRecord> searchRecords = searchRecordService.listByUserId(userId);
        for (SearchRecord record : searchRecords) {
            if (StringUtils.isNotBlank(record.getKeyword())) {
                return record.getKeyword().trim();
            }
        }
        QueryWrapper<Favorite> favoriteWrapper = new QueryWrapper<>();
        favoriteWrapper.eq("userId", userId);
        favoriteWrapper.orderByDesc("createTime");
        favoriteWrapper.last("limit 1");
        List<Favorite> favorites = favoriteService.list(favoriteWrapper);
        if (!favorites.isEmpty()) {
            Goods goods = goodsService.getById(favorites.get(0).getGoodsId());
            if (goods != null) {
                return goods.getGoodsName();
            }
        }
        QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("userId", userId);
        orderWrapper.in("orderState", PAID_ORDER_STATES);
        orderWrapper.orderByDesc("orderTime");
        orderWrapper.last("limit 1");
        List<Orders> orders = ordersService.list(orderWrapper);
        if (!orders.isEmpty()) {
            Goods goods = goodsService.getById(orders.get(0).getGoodsId());
            if (goods != null) {
                return goods.getGoodsName();
            }
        }
        return null;
    }

    /**
     * 构建用户-商品评分矩阵
     */
    private Map<Long, Map<Integer, Double>> buildUserItemScores(List<Goods> allGoods) {
        Map<Long, Map<Integer, Double>> userItemScores = new HashMap<>();

        // 1. 下单记录
        List<Orders> ordersList = ordersService.list(
                new QueryWrapper<Orders>().in("orderState", PAID_ORDER_STATES));
        for (Orders order : ordersList) {
            if (order.getUserId() == null || order.getGoodsId() == null) {
                continue;
            }
            addScore(userItemScores, order.getUserId(), order.getGoodsId(), PURCHASE_WEIGHT);
        }

        // 2. 收藏记录
        List<Favorite> favorites = favoriteService.list();
        for (Favorite favorite : favorites) {
            if (favorite.getUserId() == null || favorite.getGoodsId() == null) {
                continue;
            }
            addScore(userItemScores, favorite.getUserId(), favorite.getGoodsId(), FAVORITE_WEIGHT);
        }

        // 3. 搜索记录：关键词匹配商品名称，或退化为匹配搜索分类
        List<SearchRecord> searchRecords = searchRecordService.list(
                new QueryWrapper<SearchRecord>().orderByDesc("createTime"));
        for (SearchRecord record : searchRecords) {
            if (record.getUserId() == null || StringUtils.isBlank(record.getKeyword())) {
                continue;
            }
            String keyword = record.getKeyword().trim().toLowerCase();
            List<Goods> matchedGoods = new ArrayList<>();
            for (Goods goods : allGoods) {
                if (goods.getStatus() != null && goods.getStatus() == 1) {
                    continue;
                }
                if (record.getGoodsClass() != null && !record.getGoodsClass().equals(goods.getGoodsClass())) {
                    continue;
                }
                String goodsName = goods.getGoodsName() == null ? "" : goods.getGoodsName().toLowerCase();
                if (goodsName.contains(keyword)) {
                    matchedGoods.add(goods);
                }
            }
            if (matchedGoods.isEmpty() && record.getGoodsClass() != null) {
                for (Goods goods : allGoods) {
                    if (goods.getStatus() != null && goods.getStatus() == 1) {
                        continue;
                    }
                    if (record.getGoodsClass().equals(goods.getGoodsClass())) {
                        matchedGoods.add(goods);
                    }
                }
            }
            matchedGoods.sort((a, b) -> Integer.compare(getSoldNum(b), getSoldNum(a)));
            int limit = Math.min(matchedGoods.size(), MAX_SEARCH_MATCH_GOODS);
            for (int i = 0; i < limit; i++) {
                addScore(userItemScores, record.getUserId(), matchedGoods.get(i).getId(), SEARCH_WEIGHT);
            }
        }
        return userItemScores;
    }

    private Map<Integer, Map<Long, Double>> buildItemUserScores(Map<Long, Map<Integer, Double>> userItemScores) {
        Map<Integer, Map<Long, Double>> itemUserScores = new HashMap<>();
        for (Map.Entry<Long, Map<Integer, Double>> userEntry : userItemScores.entrySet()) {
            Long userId = userEntry.getKey();
            for (Map.Entry<Integer, Double> itemEntry : userEntry.getValue().entrySet()) {
                itemUserScores.computeIfAbsent(itemEntry.getKey(), key -> new HashMap<>())
                        .put(userId, itemEntry.getValue());
            }
        }
        return itemUserScores;
    }

    private void addScore(Map<Long, Map<Integer, Double>> userItemScores,
                          Long userId, Integer goodsId, double weight) {
        userItemScores.computeIfAbsent(userId, key -> new HashMap<>())
                .merge(goodsId, weight, Double::sum);
    }

    private double cosineSimilarity(Map<Long, Double> vectorA, Map<Long, Double> vectorB) {
        if (vectorA == null || vectorB == null || vectorA.isEmpty() || vectorB.isEmpty()) {
            return 0;
        }
        Map<Long, Double> smaller = vectorA.size() <= vectorB.size() ? vectorA : vectorB;
        Map<Long, Double> larger = smaller == vectorA ? vectorB : vectorA;
        double dot = 0;
        for (Map.Entry<Long, Double> entry : smaller.entrySet()) {
            Double other = larger.get(entry.getKey());
            if (other != null) {
                dot += entry.getValue() * other;
            }
        }
        if (dot <= 0) {
            return 0;
        }
        double normA = 0;
        for (Double value : vectorA.values()) {
            normA += value * value;
        }
        double normB = 0;
        for (Double value : vectorB.values()) {
            normB += value * value;
        }
        if (normA <= 0 || normB <= 0) {
            return 0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private int getSoldNum(Goods goods) {
        return goods.getSoldNum() == null ? 0 : goods.getSoldNum();
    }
}
