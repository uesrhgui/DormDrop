package com.juntroy.dormdrop.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 拍卖出价请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AuctionBidRequest {
    /**
     * 拍卖ID
     */
    private Integer auctionId;

    /**
     * 出价金额
     */
    private BigDecimal bidPrice;
}
