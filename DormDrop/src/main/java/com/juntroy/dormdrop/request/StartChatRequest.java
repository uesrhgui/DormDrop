package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 发起会话请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class StartChatRequest {
    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商品ID
     */
    private Integer goodsId;

    /**
     * 订单ID
     */
    private Integer orderId;
}
