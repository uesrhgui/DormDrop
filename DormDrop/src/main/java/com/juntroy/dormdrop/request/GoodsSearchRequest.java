package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class GoodsSearchRequest {
    private Integer PageNum;
    private Integer PageSize;
    private Integer goodsClass;
    private String goodsName;
}
