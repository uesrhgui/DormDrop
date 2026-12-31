package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 订单评价请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AddReviewRequest {
    /**
     * 订单ID
     */
    private Integer orderId;

    /**
     * 评分 1-5
     */
    private Integer rating;

    /**
     * 评价内容
     */
    private String content;
}
