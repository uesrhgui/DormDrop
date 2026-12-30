package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 发布失物招领/寻物求助请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class LostFoundPostRequest {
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
}
