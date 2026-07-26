package com.juntroy.dormdrop.ai.vo;

import lombok.Data;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class UserOrdersByAi {
    @ToolParam(description = "商品名称")
    private String goodsName;
    @ToolParam(description = "购买数量")
    private Integer orderNum;
    @ToolParam(description = "订单总价")
    private BigDecimal totalPrice;
    @ToolParam(description = "配送地址")
    private String address;
    @ToolParam(description = "下单时间")
    private Date orderTime;
    @ToolParam(description = "支付时间")
    private Date payTime;
    @ToolParam(description = "商家名称")
    private String merchantName;
    @ToolParam(description = "订单状态")
    private String orderStatus;
}
