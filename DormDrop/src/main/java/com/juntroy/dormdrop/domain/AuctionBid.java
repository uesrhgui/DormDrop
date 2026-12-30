package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 拍卖出价记录表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "auctionBid")
@Data
public class AuctionBid {
    /**
     * 出价ID
     */
    @TableId(type = IdType.AUTO)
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
     * 出价金额
     */
    private BigDecimal bidPrice;

    /**
     * 出价时间
     */
    private Date createTime;
}
