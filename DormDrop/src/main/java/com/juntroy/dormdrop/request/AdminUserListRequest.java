package com.juntroy.dormdrop.request;

import com.juntroy.dormdrop.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台客户查询请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminUserListRequest extends PageRequest {
    /**
     * 用户昵称
     */
    private String username;

    /**
     * 账号
     */
    private String userAccount;

    /**
     * 用户角色 0 - 管理员 1 - 普通用户 2 - 商家
     */
    private Integer userRole;

    /**
     * 学号
     */
    private String academicNumber;

    /**
     * 电话
     */
    private String phone;
}
