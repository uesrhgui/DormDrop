package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.util.List;

/**
 * 商品评价汇总展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class GoodsReviewVo {
    /**
     * 平均评分
     */
    private Double avgScore;

    /**
     * 评价数量
     */
    private Long reviewCount;

    /**
     * 评价列表
     */
    private List<OrderReviewVo> reviews;
}
