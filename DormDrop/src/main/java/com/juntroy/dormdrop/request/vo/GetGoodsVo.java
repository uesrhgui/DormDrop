package com.juntroy.dormdrop.request.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品表
 * @TableName goods
 */
@Data
public class GetGoodsVo {
    /**
     * 
     */
    private Integer id;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商家评分
     */
    private Double merchantScore;

    /**
     * 商家
     */
    private String merchantName;

    /**
     * 商家头像
     */
    private String merchantImg;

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
     * 已售数
     */
    private Integer soldNum;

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
}