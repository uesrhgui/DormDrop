package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 商品搜索记录表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "searchRecord")
@Data
public class SearchRecord {
    /**
     * 搜索记录ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索时的商品分类
     */
    private Integer goodsClass;

    /**
     * 搜索时间
     */
    private Date createTime;
}
