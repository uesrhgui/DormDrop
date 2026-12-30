package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 失物招领帖子展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class LostFoundPostVo {
    /**
     * 帖子ID
     */
    private Integer id;

    /**
     * 发布人ID
     */
    private Long userId;

    /**
     * 发布人昵称
     */
    private String authorName;

    /**
     * 发布人头像
     */
    private String authorAvatar;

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
     * 图片列表
     */
    private List<String> imageList;

    /**
     * 地点
     */
    private String location;

    /**
     * 联系方式
     */
    private String contact;

    /**
     * 评论数
     */
    private Long commentCount;

    /**
     * 发布时间
     */
    private Date createTime;
}
