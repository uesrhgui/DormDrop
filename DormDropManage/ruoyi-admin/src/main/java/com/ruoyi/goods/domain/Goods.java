package com.ruoyi.goods.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品对象 goods
 *
 * @author ruoyi
 * @date 2025-11-16
 */
public class Goods extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 商家ID */
    @Excel(name = "商家ID")
    private Long merchantId;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String goodsName;

    /** 商品图片 */
    @Excel(name = "商品图片")
    private String goodsImg;

    /** 商品价格 */
    @Excel(name = "商品价格")
    private BigDecimal goodsPrice;

    /** 已售数 */
    @Excel(name = "已售数")
    private Long soldNum;

    /** 剩余数量 */
    @Excel(name = "剩余数量")
    private Long remainNum;

    /** 生产时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生产时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date goodsTime;

    /** 保质期 */
    @Excel(name = "保质期")
    private Long goodsShelf;

    /** 商品说明 */
    @Excel(name = "商品说明")
    private String goodsDesc;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 商品类型 */
    @Excel(name = "商品类型")
    private Integer goodsClass;


    public void setGoodsClass(Integer goodsClass) {
        this.goodsClass = goodsClass;
    }

    public Integer getGoodsClass() {
        return goodsClass;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setMerchantId(Long merchantId)
    {
        this.merchantId = merchantId;
    }

    public Long getMerchantId()
    {
        return merchantId;
    }

    public void setGoodsName(String goodsName)
    {
        this.goodsName = goodsName;
    }

    public String getGoodsName()
    {
        return goodsName;
    }

    public void setGoodsImg(String goodsImg)
    {
        this.goodsImg = goodsImg;
    }

    public String getGoodsImg()
    {
        return goodsImg;
    }

    public void setGoodsPrice(BigDecimal goodsPrice)
    {
        this.goodsPrice = goodsPrice;
    }

    public BigDecimal getGoodsPrice()
    {
        return goodsPrice;
    }

    public void setSoldNum(Long soldNum)
    {
        this.soldNum = soldNum;
    }

    public Long getSoldNum()
    {
        return soldNum;
    }

    public void setRemainNum(Long remainNum)
    {
        this.remainNum = remainNum;
    }

    public Long getRemainNum()
    {
        return remainNum;
    }

    public void setGoodsTime(Date goodsTime)
    {
        this.goodsTime = goodsTime;
    }

    public Date getGoodsTime()
    {
        return goodsTime;
    }

    public void setGoodsShelf(Long goodsShelf)
    {
        this.goodsShelf = goodsShelf;
    }

    public Long getGoodsShelf()
    {
        return goodsShelf;
    }

    public void setGoodsDesc(String goodsDesc)
    {
        this.goodsDesc = goodsDesc;
    }

    public String getGoodsDesc()
    {
        return goodsDesc;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("merchantId", getMerchantId())
            .append("goodsName", getGoodsName())
            .append("goodsImg", getGoodsImg())
            .append("goodsPrice", getGoodsPrice())
            .append("soldNum", getSoldNum())
            .append("remainNum", getRemainNum())
            .append("goodsTime", getGoodsTime())
            .append("goodsShelf", getGoodsShelf())
            .append("goodsDesc", getGoodsDesc())
            .append("status", getStatus())
            .append("goodsClass", getGoodsClass())
            .toString();
    }
}
