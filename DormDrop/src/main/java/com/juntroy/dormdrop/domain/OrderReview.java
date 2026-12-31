package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 订单商品评价表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "orderReview")
@Data
public class OrderReview {
    /**
     * 评价ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 订单ID
     */
    private Integer orderId;

    /**
     * 评价人ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Integer goodsId;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 评分 1-5
     */
    private Integer rating;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价时间
     */
    private Date createTime;
}
