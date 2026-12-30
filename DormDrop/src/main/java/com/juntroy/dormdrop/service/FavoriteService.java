package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.domain.Favorite;
import com.juntroy.dormdrop.domain.Goods;

import java.util.List;

/**
 * @author juntroy
 * @description 针对表【favorite】的数据库操作Service
 */
public interface FavoriteService extends IService<Favorite> {

    Boolean addFavorite(Long userId, Integer goodsId);

    Boolean cancelFavorite(Long userId, Integer goodsId);

    Boolean isFavorite(Long userId, Integer goodsId);

    List<Goods> listFavoriteGoods(Long userId);
}
