package com.juntroy.dormdrop.mapper;

import com.juntroy.dormdrop.domain.Goods;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author juntroy
* @description 针对表【goods(商品表)】的数据库操作Mapper
* @createDate 2025-11-16 21:37:30
* @Entity com.juntroy.dormdrop.domain.Goods
*/
public interface GoodsMapper extends BaseMapper<Goods> {

    boolean clineGoods(Integer id);
}




