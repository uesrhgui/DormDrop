package com.juntroy.dormdrop.request;

import com.juntroy.dormdrop.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台商品查询请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminGoodsListRequest extends PageRequest {
    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品类型
     */
    private Integer goodsClass;

    /**
     * 状态 0 正常 1 已下架
     */
    private Integer status;
}
