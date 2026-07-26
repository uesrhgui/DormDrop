package com.juntroy.dormdrop.request;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class AddOrdersRequest {

    /**
     * 商品ID
     */
    private Integer goodsId;

    /**
     * 订单数量
     */
    private Integer orderNum;

    /**
     * 地址ID
     */
    private String address;

    /**
     * 订单备注
     */
    private String remark;
}
