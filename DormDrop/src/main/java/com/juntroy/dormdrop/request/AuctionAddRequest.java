package com.juntroy.dormdrop.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 发布拍卖请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AuctionAddRequest {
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
    private BigDecimal expectedPrice;

    /**
     * 截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
}
