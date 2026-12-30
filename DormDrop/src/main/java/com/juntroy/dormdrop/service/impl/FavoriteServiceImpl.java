package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.Favorite;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.FavoriteMapper;
import com.juntroy.dormdrop.service.FavoriteService;
import com.juntroy.dormdrop.service.GoodsService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author juntroy
 * @description 针对表【favorite】的数据库操作Service实现
 */
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite>
        implements FavoriteService {

    @Resource
    private FavoriteMapper favoriteMapper;
    @Resource
    private GoodsService goodsService;

    @Override
    public Boolean addFavorite(Long userId, Integer goodsId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (goodsId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        if (goods.getStatus() != null && goods.getStatus() == 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "商品已下架");
        }
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.eq("goodsId", goodsId);
        if (this.count(queryWrapper) > 0) {
            return true;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setGoodsId(goodsId);
        favorite.setCreateTime(new Date());
        return this.save(favorite);
    }

    @Override
    public Boolean cancelFavorite(Long userId, Integer goodsId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (goodsId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.eq("goodsId", goodsId);
        this.remove(queryWrapper);
        return true;
    }

    @Override
    public Boolean isFavorite(Long userId, Integer goodsId) {
        if (userId == null || goodsId == null) {
            return false;
        }
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.eq("goodsId", goodsId);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public List<Goods> listFavoriteGoods(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.orderByDesc("createTime");
        List<Favorite> favorites = favoriteMapper.selectList(queryWrapper);
        if (favorites.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> goodsIds = new ArrayList<>();
        for (Favorite favorite : favorites) {
            goodsIds.add(favorite.getGoodsId());
        }
        List<Goods> goodsList = goodsService.listByIds(goodsIds);
        Map<Integer, Goods> goodsMap = new HashMap<>();
        for (Goods goods : goodsList) {
            goodsMap.put(goods.getId(), goods);
        }
        List<Goods> result = new ArrayList<>();
        for (Favorite favorite : favorites) {
            Goods goods = goodsMap.get(favorite.getGoodsId());
            if (goods != null) {
                result.add(goods);
            }
        }
        return result;
    }
}
