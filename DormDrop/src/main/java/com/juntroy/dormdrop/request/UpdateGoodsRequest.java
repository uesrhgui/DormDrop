package com.juntroy.dormdrop.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class UpdateGoodsRequest {
    private Integer id;

    /**
     * 剩余数量
     */
    private Integer remainNum;

    /**
     * 生产时间
     */
    private Date goodsTime;

    /**
     * 保质期
     */
    private Integer goodsShelf;

    /**
     * 商品说明
     */
    private String goodsDesc;

    /**
     * 换物备注（如：可用XXX交换）
     */
    private String exchangeNote;

    /**
     * 是否有生产日期和保质期
     */
    private Boolean hasExpiry;

    /**
     * 状态 0 正常 1 已下架
     */
    private Integer status;
}
