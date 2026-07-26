package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 
 * @TableName orders
 */
@Data
public class OrdersListVo {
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
     * 客户名称
     */
    private String userName;

    /**
     * 客户头像
     */
    private String userImg;

    /**
     * 订单状态 已下单 配送中 已送达 已完成 已取消
     */
    private String orderState;

    /**
     * 用户备注
     */
    private String remark;

    /**
     * 配送地址
     */
    private String address;

    /**
     * 下单时间
     */
    private Date orderTime;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 完成时间
     */
    private Date finishTime;
}