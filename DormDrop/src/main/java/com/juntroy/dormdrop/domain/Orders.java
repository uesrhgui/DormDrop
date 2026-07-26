package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName orders
 */
@TableName(value ="orders")
@Data
public class Orders {
    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Integer goodsId;

    /**
     * 订单数量
     */
    private Integer orderNum;

    /**
     * 订单总价
     */
    private BigDecimal totalPrice;

    /**
     * 地址ID
     */
    private String address;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 订单时间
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