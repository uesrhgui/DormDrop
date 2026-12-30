package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 收藏商品请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class FavoriteRequest {
    /**
     * 商品ID
     */
    private Integer goodsId;
}
