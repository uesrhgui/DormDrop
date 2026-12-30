package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 失物招领/寻物求助帖子表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "lostFoundPost")
@Data
public class LostFoundPost {
    /**
     * 帖子ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 发布人ID
     */
    private Long userId;

    /**
     * 帖子类型 found-失物招领 lost-寻物求助
     */
    private String postType;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容描述
     */
    private String content;

    /**
     * 图片地址，多个用逗号分隔
     */
    private String images;

    /**
     * 地点
     */
    private String location;

    /**
     * 联系方式
     */
    private String contact;

    /**
     * 发布时间
     */
    private Date createTime;
}
