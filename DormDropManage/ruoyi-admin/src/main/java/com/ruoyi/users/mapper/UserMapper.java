package com.ruoyi.users.mapper;

import java.util.List;
import com.ruoyi.users.domain.User;

/**
 * 客户Mapper接口
 * 
 * @author ruoyi
 * @date 2025-11-15
 */
public interface UserMapper 
{
    /**
     * 查询客户
     * 
     * @param id 客户主键
     * @return 客户
     */
    public User selectUserById(Long id);

    /**
     * 查询客户列表
     * 
     * @param user 客户
     * @return 客户集合
     */
    public List<User> selectUserList(User user);

    /**
     * 新增客户
     * 
     * @param user 客户
     * @return 结果
     */
    public int insertUser(User user);

    /**
     * 修改客户
     * 
     * @param user 客户
     * @return 结果
     */
    public int updateUser(User user);

    /**
     * 删除客户
     * 
     * @param id 客户主键
     * @return 结果
     */
    public int deleteUserById(Long id);

    /**
     * 批量删除客户
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUserByIds(Long[] ids);

    int pass(long userId);
}
