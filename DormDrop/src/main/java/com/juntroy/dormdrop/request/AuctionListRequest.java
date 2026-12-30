package com.juntroy.dormdrop.request;

import com.juntroy.dormdrop.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 拍卖列表查询请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuctionListRequest extends PageRequest {
    /**
     * 状态：进行中/已成交/已流拍
     */
    private String status;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 是否只看我发布的拍卖
     */
    private Boolean onlyMine;
}
