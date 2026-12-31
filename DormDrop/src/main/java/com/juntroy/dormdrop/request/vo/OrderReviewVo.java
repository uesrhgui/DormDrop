package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.util.Date;

/**
 * 订单评价展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class OrderReviewVo {
    /**
     * 评价ID
     */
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
     * 评价人昵称
     */
    private String reviewerName;

    /**
     * 评价人头像
     */
    private String reviewerAvatar;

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
