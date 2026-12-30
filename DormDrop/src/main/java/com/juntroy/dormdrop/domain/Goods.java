package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 商品表
 * @TableName goods
 */
@TableName(value ="goods")
@Data
public class Goods {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 商家ID
     */
    private Long merchantId;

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

    /**
     * 状态 0 正常 1 已下架
     */
    private Integer status;

    /**
     * 商品类型
     */
    private Integer goodsClass;
}