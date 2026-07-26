package com.juntroy.dormdrop.request.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 
 * @TableName orders
 */
@Data
public class GetOrdersVo {
    /**
     * 订单ID
     */
    private Integer id;

    /**
     * 商品ID
     */
    private Integer goodsId;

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
     * 地址
     */
    private String address;

    /**
     * 商家ID
     */
    private String merchantName;

    /**
     * 商家头像
     */
    private String merchantImg;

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

    /**
     * 订单状态 已下单 配送中 已送达 已完成 已取消
     */
    private String orderState;

    /**
     * 订单备注
     */
    private String remark;
}