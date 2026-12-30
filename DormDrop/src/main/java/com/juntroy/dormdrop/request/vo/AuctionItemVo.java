package com.juntroy.dormdrop.request.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 拍卖商品展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AuctionItemVo {
    /**
     * 拍卖ID
     */
    private Integer id;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商家昵称
     */
    private String merchantName;

    /**
     * 商家头像
     */
    private String merchantAvatar;

    /**
     * 成交后生成的商品ID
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
     * 商品描述
     */
    private String goodsDesc;

    /**
     * 起拍价
     */
    private BigDecimal startPrice;

    /**
     * 最低加价
     */
    private BigDecimal minIncrement;

    /**
     * 预估价（仅发布商家可见）
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private BigDecimal expectedPrice;

    /**
     * 当前最高价
     */
    private BigDecimal currentPrice;

    /**
     * 最高出价人ID
     */
    private Long highestBidderId;

    /**
     * 最高出价人昵称
     */
    private String highestBidderName;

    /**
     * 最高出价人头像
     */
    private String highestBidderAvatar;

    /**
     * 最高出价时间
     */
    private Date highestBidTime;

    /**
     * 截止时间
     */
    private Date endTime;

    /**
     * 状态：进行中/已成交/已流拍
     */
    private String status;

    /**
     * 成交生成的订单ID
     */
    private Integer orderId;

    /**
     * 结算时间
     */
    private Date settleTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 商家是否可以提前截止
     */
    private Boolean canCloseEarly;
}
