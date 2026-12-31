package com.juntroy.dormdrop.request;

import lombok.Data;

import java.sql.Date;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class UpdateGoodsTimeRequest {
    private Integer id;
    private Date goodsTime;
    private Integer goodsShelf;
    /**
     * 是否有生产日期和保质期
     */
    private Boolean hasExpiry;
}
