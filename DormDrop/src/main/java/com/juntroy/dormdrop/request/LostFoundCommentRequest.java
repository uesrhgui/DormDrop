package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 失物招领评论请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class LostFoundCommentRequest {
    /**
     * 帖子ID
     */
    private Integer postId;

    /**
     * 评论内容
     */
    private String content;
}
