package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 拍卖出价记录展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AuctionBidVo {
    /**
     * 出价ID
     */
    private Integer id;

    /**
     * 拍卖ID
     */
    private Integer auctionId;

    /**
     * 出价人ID
     */
    private Long bidderId;

    /**
     * 出价人昵称
     */
    private String bidderName;

    /**
     * 出价人头像
     */
    private String bidderAvatar;

    /**
     * 出价金额
     */
    private BigDecimal bidPrice;

    /**
     * 出价时间
     */
    private Date createTime;
}
