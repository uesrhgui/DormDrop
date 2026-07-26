package com.ruoyi.users.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 客户对象 user
 * 
 * @author ruoyi
 * @date 2025-11-15
 */
public class User extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private Long id;

    /** 用户昵称 */
    @Excel(name = "用户昵称")
    private String username;

    /** 账号 */
    @Excel(name = "账号")
    private String userAccount;

    /** 用户头像 */
    @Excel(name = "用户头像")
    private String avatarUrl;

    /** 性别 */
    @Excel(name = "性别")
    private Long gender;

    /** 密码 */
    private String userPassword;

    /** 电话 */
    @Excel(name = "电话")
    private String phone;

    /** 评分 */
    @Excel(name = "评分")
    private Long score;

    /** 状态 0 - 正常 */
    private Long userStatus;

    /** 是否删除 */
    @Excel(name = "是否删除")
    private Long isDelete;

    /** 用户角色 */
    @Excel(name = "用户角色")
    private Long userRole;

    /** 学号 */
    @Excel(name = "学号")
    private String academicNumber;

    /** 标签列表 */
    @Excel(name = "标签列表")
    private String tags;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setUsername(String username) 
    {
        this.username = username;
    }

    public String getUsername() 
    {
        return username;
    }

    public void setUserAccount(String userAccount) 
    {
        this.userAccount = userAccount;
    }

    public String getUserAccount() 
    {
        return userAccount;
    }

    public void setAvatarUrl(String avatarUrl) 
    {
        this.avatarUrl = avatarUrl;
    }

    public String getAvatarUrl() 
    {
        return avatarUrl;
    }

    public void setGender(Long gender) 
    {
        this.gender = gender;
    }

    public Long getGender() 
    {
        return gender;
    }

    public void setUserPassword(String userPassword) 
    {
        this.userPassword = userPassword;
    }

    public String getUserPassword() 
    {
        return userPassword;
    }

    public void setPhone(String phone) 
    {
        this.phone = phone;
    }

    public String getPhone() 
    {
        return phone;
    }

    public void setScore(Long score) 
    {
        this.score = score;
    }

    public Long getScore() 
    {
        return score;
    }

    public void setUserStatus(Long userStatus) 
    {
        this.userStatus = userStatus;
    }

    public Long getUserStatus() 
    {
        return userStatus;
    }

    public void setIsDelete(Long isDelete) 
    {
        this.isDelete = isDelete;
    }

    public Long getIsDelete() 
    {
        return isDelete;
    }

    public void setUserRole(Long userRole) 
    {
        this.userRole = userRole;
    }

    public Long getUserRole() 
    {
        return userRole;
    }

    public void setAcademicNumber(String academicNumber) 
    {
        this.academicNumber = academicNumber;
    }

    public String getAcademicNumber() 
    {
        return academicNumber;
    }

    public void setTags(String tags) 
    {
        this.tags = tags;
    }

    public String getTags() 
    {
        return tags;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("username", getUsername())
            .append("userAccount", getUserAccount())
            .append("avatarUrl", getAvatarUrl())
            .append("gender", getGender())
            .append("userPassword", getUserPassword())
            .append("phone", getPhone())
            .append("score", getScore())
            .append("userStatus", getUserStatus())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("isDelete", getIsDelete())
            .append("userRole", getUserRole())
            .append("academicNumber", getAcademicNumber())
            .append("tags", getTags())
            .toString();
    }
}
