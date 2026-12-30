package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.util.Date;

/**
 * 失物招领评论展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class LostFoundCommentVo {
    /**
     * 评论ID
     */
    private Integer id;

    /**
     * 帖子ID
     */
    private Integer postId;

    /**
     * 评论人ID
     */
    private Long userId;

    /**
     * 评论人昵称
     */
    private String authorName;

    /**
     * 评论人头像
     */
    private String authorAvatar;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论时间
     */
    private Date createTime;
}
