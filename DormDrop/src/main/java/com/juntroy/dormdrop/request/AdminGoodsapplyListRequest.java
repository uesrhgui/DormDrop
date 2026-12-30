package com.juntroy.dormdrop.request;

import com.juntroy.dormdrop.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台商品申请查询请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminGoodsapplyListRequest extends PageRequest {
    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 处理状态
     */
    private String status;

    /**
     * 商品名称
     */
    private String goodsName;
}
