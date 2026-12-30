package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.domain.Goods;
import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.request.AdminGoodsListRequest;
import com.juntroy.dormdrop.request.GoodsSearchRequest;
import com.juntroy.dormdrop.request.UpdateGoodsRequest;
import com.juntroy.dormdrop.request.UpdateGoodsTimeRequest;
import com.juntroy.dormdrop.request.vo.GetGoodsVo;

import java.util.List;

/**
* @author juntroy
* @description 针对表【goods(商品表)】的数据库操作Service
* @createDate 2025-11-16 21:37:30
*/
public interface GoodsService extends IService<Goods> {

    Page<Goods> search(GoodsSearchRequest request);

    List<Goods> myGoods(Long id, String goodsName);

    Boolean updateGoods(UpdateGoodsRequest updateRequest);

    Boolean updateTime(UpdateGoodsTimeRequest updateRequest);

    GetGoodsVo getGoodsById(Integer id);

    Page<Goods> adminList(AdminGoodsListRequest request);

    List<Goods> adminListAll(AdminGoodsListRequest request);

    Boolean adminAdd(Goods goods);

    Boolean adminUpdate(Goods goods);

    Boolean adminDelete(List<Integer> ids);
}
