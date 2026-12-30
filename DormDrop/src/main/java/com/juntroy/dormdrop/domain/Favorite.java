package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 商品收藏表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "favorite")
@Data
public class Favorite {
    /**
     * 收藏ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Integer goodsId;

    /**
     * 收藏时间
     */
    private Date createTime;
}
