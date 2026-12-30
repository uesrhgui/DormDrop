package com.juntroy.dormdrop.request;

import com.juntroy.dormdrop.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 失物招领列表查询请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LostFoundListRequest extends PageRequest {
    /**
     * 帖子类型 found-失物招领 lost-寻物求助
     */
    private String postType;

    /**
     * 搜索关键词
     */
    private String keyword;
}
