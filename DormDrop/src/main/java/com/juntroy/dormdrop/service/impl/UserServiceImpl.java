package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.Avatar;
import com.juntroy.dormdrop.domain.Students;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.AvatarMapper;
import com.juntroy.dormdrop.mapper.StudentsMapper;
import com.juntroy.dormdrop.request.AdminUserListRequest;
import com.juntroy.dormdrop.service.UserService;
import com.juntroy.dormdrop.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.juntroy.dormdrop.common.contant.UserConstant.USER_LOGIN_STATE;

/**
 * @author juntroy
 * @description 针对表【user】的数据库操作Service实现
 * @createDate 2025-11-04 19:51:42
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements UserService {

    private static final int SALT = 10086;

    @Resource
    private UserMapper userMapper;
    @Resource
    private StudentsMapper studentsMapper;
    @Resource
    private AvatarMapper avatarMapper;

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String academicNumber) {
        // 1. 校验
        if (StringUtils.isAllBlank(userAccount, userPassword, checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 2) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        if (academicNumber.length() > 12) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "唯一编号过长");
        }
        // 密码和校验密码相同
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        // 账户不能包含特殊字符<br/>
        String validPattern = "[`~!@#$%^&*()+=|{}':;',\\\\[\\\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户不能包含特殊字符");
        }
        // 账户不能重复
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("userAccount", userAccount);
        long count = userMapper.selectCount(userQueryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户已存在");
        }
        QueryWrapper<Students> studentsQueryWrapper = new QueryWrapper<>();
        studentsQueryWrapper.eq("academicNumber", academicNumber);
        Students stu = studentsMapper.selectOne(studentsQueryWrapper);
        if (stu == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "编号不存在");
        }
        // 唯一编号不能相同
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("academicNumber", academicNumber);
        count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "编号已被占用");
        }
        // 2. 加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        //随机头像
        Avatar avatar = getAvatar();
        // 3. 插入数据
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setAcademicNumber(academicNumber);
        user.setUsername(stu.getUsername());
        user.setGender(stu.getGender());
        user.setPhone(stu.getPhone());
        user.setAvatarUrl(avatar.getAvatarUrl());
        boolean saveResult = this.save(user);
        if (!saveResult) {
            return -1;
        }
        return user.getId();
    }

    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StringUtils.isAllBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 2) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        // 账户不能包含特殊字符
        String validPattern = "[`~!@#$%^&*()+=|{}':;',\\\\[\\\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账户不能包含特殊字符");
        }
        // 密码加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        // 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        queryWrapper.eq("userPassword", encryptPassword);
        User user = userMapper.selectOne(queryWrapper);
        // 用户不存在
        if (user == null) {
            log.info("user login failed, userAccount cannot match userPassword");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号或密码错误");
        }
        // 用户脱敏
        User safetyUser = getSafetyUser(user);
        // 记录用户登陆状态
        request.getSession().setAttribute(USER_LOGIN_STATE, safetyUser);
        return safetyUser;
    }

    @Override
    public User getSafetyUser(User user) {
        if (user == null) {
            return null;
        }
        User safetyUser = new User();
        safetyUser.setId(user.getId());
        safetyUser.setUsername(user.getUsername());
        safetyUser.setUserAccount(user.getUserAccount());
        safetyUser.setAvatarUrl(user.getAvatarUrl());
        safetyUser.setGender(user.getGender());
        safetyUser.setPhone(user.getPhone());
        safetyUser.setScore(user.getScore());
        safetyUser.setUserStatus(user.getUserStatus());
        safetyUser.setCreateTime(user.getCreateTime());
        safetyUser.setUpdateTime(user.getUpdateTime());
        safetyUser.setUserRole(user.getUserRole());
        safetyUser.setAcademicNumber(user.getAcademicNumber());

        return safetyUser;
    }

    @Override
    public boolean isAdmin(HttpServletRequest request) {
        // 仅管理员可查询
        User user = (User) request.getSession().getAttribute(USER_LOGIN_STATE);
        return user != null && user.getUserRole() == UserConstant.ADMIN_ROLE;
    }

    @Override
    public int userLogout(HttpServletRequest request) {
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return 1;
    }

    public User getLoginUser(HttpServletRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        if (userObj == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return (User) userObj;
    }

    @Override
    public Integer updateUser(User user) {
        if (user.getId() <= 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User oldUser = userMapper.selectById(user.getId());
        if (oldUser == null){
            throw new BusinessException(ErrorCode.NULL_ERROR);
        }
        return userMapper.updateById(user);

    }

    @Override
    public Integer updatePassword(User loginUser, String oldPassword, String newPassword) {
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("userPassword", DigestUtils.md5DigestAsHex((SALT + oldPassword).getBytes()));
        userQueryWrapper.eq("id", loginUser.getId());
        User user = userMapper.selectOne(userQueryWrapper);
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "原密码错误");
        }
        user.setUserPassword(DigestUtils.md5DigestAsHex((SALT + newPassword).getBytes()));
        return userMapper.updateById(user);
    }

    /**
     * 随机头像
     */
    public Avatar getAvatar() {
        List<Avatar> avatars = avatarMapper.selectList(null);
        int num = avatars.size();
        int index = (int) (Math.random() * num);
        return avatars.get(index);
    }

    @Override
    public User getAdminUser(HttpServletRequest request) {
        User loginUser = getLoginUser(request);
        if (!Objects.equals(loginUser.getUserRole(), UserConstant.ADMIN_ROLE)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "无管理员权限");
        }
        return loginUser;
    }

    @Override
    public Page<User> adminList(AdminUserListRequest request) {
        int pageNum = request.getPageNum();
        int pageSize = request.getPageSize();
        if (pageNum <= 0 || pageSize <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数长度错误");
        }
        if (pageSize > 50) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求页面长度过长");
        }
        Page<User> page = this.page(new Page<>(pageNum, pageSize), buildAdminQueryWrapper(request));
        page.getRecords().forEach(user -> user.setUserPassword(null));
        return page;
    }

    @Override
    public List<User> adminListAll(AdminUserListRequest request) {
        List<User> users = this.list(buildAdminQueryWrapper(request));
        users.forEach(user -> user.setUserPassword(null));
        return users;
    }

    @Override
    public User adminDetail(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.setUserPassword(null);
        return user;
    }

    @Override
    public Boolean adminAdd(User user) {
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        String userAccount = user.getUserAccount();
        String username = user.getUsername();
        String rawPassword = user.getUserPassword();
        if (StringUtils.isBlank(userAccount) || StringUtils.isBlank(username) || StringUtils.isBlank(rawPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号、昵称和密码不能为空");
        }
        if (userAccount.length() < 2) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (rawPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码长度不能小于8位");
        }
        validateRole(user.getUserRole());
        checkUserAccountUnique(userAccount, null);
        if (StringUtils.isNotBlank(user.getAcademicNumber())) {
            checkAcademicNumberUnique(user.getAcademicNumber(), null);
        }
        user.setId(null);
        user.setUserPassword(encryptPassword(rawPassword));
        if (user.getUserRole() == null) {
            user.setUserRole(UserConstant.DEFAULT_ROLE);
        }
        if (user.getUserStatus() == null) {
            user.setUserStatus(0);
        }
        if (user.getScore() == null) {
            user.setScore(0.0);
        }
        user.setIsDelete(0);
        if (StringUtils.isBlank(user.getAvatarUrl())) {
            List<Avatar> avatars = avatarMapper.selectList(null);
            if (!avatars.isEmpty()) {
                user.setAvatarUrl(avatars.get((int) (Math.random() * avatars.size())).getAvatarUrl());
            }
        }
        Date now = new Date();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        return this.save(user);
    }

    @Override
    public Boolean adminUpdate(User user) {
        if (user == null || user.getId() == null || user.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        User oldUser = this.getById(user.getId());
        if (oldUser == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        validateRole(user.getUserRole());
        if (StringUtils.isNotBlank(user.getUserAccount()) && !user.getUserAccount().equals(oldUser.getUserAccount())) {
            checkUserAccountUnique(user.getUserAccount(), user.getId());
        }
        if (StringUtils.isNotBlank(user.getAcademicNumber()) && !user.getAcademicNumber().equals(oldUser.getAcademicNumber())) {
            checkAcademicNumberUnique(user.getAcademicNumber(), user.getId());
        }
        if (StringUtils.isNotBlank(user.getUserPassword())) {
            if (user.getUserPassword().length() < 8) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码长度不能小于8位");
            }
            user.setUserPassword(encryptPassword(user.getUserPassword()));
        } else {
            user.setUserPassword(null);
        }
        user.setCreateTime(null);
        user.setIsDelete(null);
        user.setUpdateTime(new Date());
        return this.updateById(user);
    }

    @Override
    public Boolean adminDelete(List<Long> ids, Long currentAdminId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择要删除的用户");
        }
        if (currentAdminId != null && ids.contains(currentAdminId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "不能删除当前登录账号");
        }
        return this.removeByIds(ids);
    }

    private QueryWrapper<User> buildAdminQueryWrapper(AdminUserListRequest request) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (request == null) {
            return queryWrapper;
        }
        if (StringUtils.isNotBlank(request.getUsername())) {
            queryWrapper.like("username", request.getUsername());
        }
        if (StringUtils.isNotBlank(request.getUserAccount())) {
            queryWrapper.eq("userAccount", request.getUserAccount());
        }
        if (request.getUserRole() != null) {
            queryWrapper.eq("userRole", request.getUserRole());
        }
        if (StringUtils.isNotBlank(request.getAcademicNumber())) {
            queryWrapper.eq("academicNumber", request.getAcademicNumber());
        }
        if (StringUtils.isNotBlank(request.getPhone())) {
            queryWrapper.like("phone", request.getPhone());
        }
        queryWrapper.orderByDesc("id");
        return queryWrapper;
    }

    private void validateRole(Integer userRole) {
        if (userRole != null && userRole != UserConstant.ADMIN_ROLE
                && userRole != UserConstant.DEFAULT_ROLE && userRole != UserConstant.SHOP_ROLE) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户角色错误");
        }
    }

    private void checkUserAccountUnique(String userAccount, Long excludeId) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户已存在");
        }
    }

    private void checkAcademicNumberUnique(String academicNumber, Long excludeId) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("academicNumber", academicNumber);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学号已被占用");
        }
    }

    private String encryptPassword(String rawPassword) {
        return DigestUtils.md5DigestAsHex((SALT + rawPassword).getBytes());
    }
}




