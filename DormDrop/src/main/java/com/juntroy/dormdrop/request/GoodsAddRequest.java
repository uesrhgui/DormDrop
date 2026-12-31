package com.juntroy.dormdrop.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class GoodsAddRequest {
    /**
     * 商品名称
     */
    private String goodsName;
    /**
     * 商品图片
     */
    private String goodsImg;

    /**
     * 商品价格
     */
    private BigDecimal goodsPrice;

    /**
     * 数量
     */
    private Integer goodsNum;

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
     * 商品类型
     */
    private Integer goodsClass;
}
