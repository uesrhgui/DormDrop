package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 
 * @TableName orders
 */
@Data
public class GetOrdersListVo {
    /**
     * 订单ID
     */
    private Integer id;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品图片
     */
    private String goodsImg;

    /**
     * 订单数量
     */
    private Integer orderNum;

    /**
     * 订单总价
     */
    private BigDecimal totalPrice;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家头像
     */
    private String merchantImg;

    /**
     * 订单状态 已下单 配送中 已送达 已完成 已取消
     */
    private String orderState;

    /**
     * 商品说明
     */
    private String goodsDesc;
}