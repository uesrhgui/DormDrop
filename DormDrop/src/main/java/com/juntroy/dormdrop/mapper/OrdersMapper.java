package com.juntroy.dormdrop.mapper;

import com.juntroy.dormdrop.domain.Orders;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author juntroy
* @description 针对表【orders】的数据库操作Mapper
* @createDate 2025-11-19 15:45:43
* @Entity com.juntroy.dormdrop.domain.Orders
*/
public interface OrdersMapper extends BaseMapper<Orders> {

    Boolean cancel(Integer id);

    Boolean confirm(Integer id);

    Boolean pay(Integer id);
}




