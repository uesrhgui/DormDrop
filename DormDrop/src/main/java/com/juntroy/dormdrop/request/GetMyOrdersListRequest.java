package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class GetMyOrdersListRequest {
    private String orderState;//订单状态
    private String goodsName;//商品名称
}
