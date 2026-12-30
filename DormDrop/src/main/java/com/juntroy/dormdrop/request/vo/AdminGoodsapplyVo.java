package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 后台商品申请展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AdminGoodsapplyVo {
    /**
     * 申请ID
     */
    private Integer id;

    /**
     * 申请人ID
     */
    private Long applicantId;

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
     * 申请时间
     */
    private Date applyTime;

    /**
     * 处理时间
     */
    private Date handleTime;

    /**
     * 处理状态
     */
    private String status;

    /**
     * 商品类型
     */
    private Integer goodsClass;

    /**
     * 商品类型名称
     */
    private String goodsType;
}
