package com.juntroy.dormdrop.request.vo;

import com.juntroy.dormdrop.domain.Goods;
import lombok.Data;

import java.util.List;

/**
 * 商家详情展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class MerchantDetailVo {
    /**
     * 商家ID
     */
    private Long id;

    /**
     * 商家昵称
     */
    private String merchantName;

    /**
     * 商家头像
     */
    private String merchantAvatar;

    /**
     * 商家评分
     */
    private Double score;

    /**
     * 商家评价数量
     */
    private Long reviewCount;

    /**
     * 在售商品数量
     */
    private Integer goodsCount;

    /**
     * 在售商品列表
     */
    private List<Goods> goodsList;
}
