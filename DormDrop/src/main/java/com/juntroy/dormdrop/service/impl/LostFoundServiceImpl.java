package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.LostFoundComment;
import com.juntroy.dormdrop.domain.LostFoundPost;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.LostFoundCommentMapper;
import com.juntroy.dormdrop.mapper.LostFoundPostMapper;
import com.juntroy.dormdrop.mapper.UserMapper;
import com.juntroy.dormdrop.request.LostFoundCommentRequest;
import com.juntroy.dormdrop.request.LostFoundListRequest;
import com.juntroy.dormdrop.request.LostFoundPostRequest;
import com.juntroy.dormdrop.request.vo.LostFoundCommentVo;
import com.juntroy.dormdrop.request.vo.LostFoundPostVo;
import com.juntroy.dormdrop.service.LostFoundService;
import com.juntroy.dormdrop.util.imgUploadUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 失物招领Service实现
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Service
public class LostFoundServiceImpl implements LostFoundService {

    private static final String TYPE_FOUND = "found";

    private static final String TYPE_LOST = "lost";

    @Resource
    private LostFoundPostMapper lostFoundPostMapper;
    @Resource
    private LostFoundCommentMapper lostFoundCommentMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Page<LostFoundPostVo> list(Long userId, LostFoundListRequest request) {
        int pageNum = request == null ? 1 : request.getPageNum();
        int pageSize = request == null ? 10 : request.getPageSize();
        if (pageNum <= 0 || pageSize <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数长度错误");
        }
        if (pageSize > 50) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求页面长度过长");
        }
        QueryWrapper<LostFoundPost> queryWrapper = new QueryWrapper<>();
        if (request != null) {
            if (StringUtils.isNotBlank(request.getPostType())) {
                queryWrapper.eq("postType", request.getPostType());
            }
            if (StringUtils.isNotBlank(request.getKeyword())) {
                String keyword = request.getKeyword().trim();
                queryWrapper.and(wrapper -> wrapper.like("title", keyword).or().like("content", keyword));
            }
        }
        queryWrapper.orderByDesc("createTime");
        queryWrapper.orderByDesc("id");
        Page<LostFoundPost> postPage = new Page<>(pageNum, pageSize);
        lostFoundPostMapper.selectPage(postPage, queryWrapper);
        Page<LostFoundPostVo> voPage = new Page<>(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        voPage.setRecords(toPostVoList(postPage.getRecords()));
        return voPage;
    }

    @Override
    public LostFoundPostVo detail(Long userId, Integer id) {
        LostFoundPost post = getPostOrThrow(id);
        return toPostVo(post, new HashMap<>());
    }

    @Override
    public Integer addPost(Long userId, LostFoundPostRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        String postType = request.getPostType();
        if (!TYPE_FOUND.equals(postType) && !TYPE_LOST.equals(postType)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "帖子类型错误");
        }
        if (StringUtils.isBlank(request.getTitle())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写标题");
        }
        if (request.getTitle().trim().length() > 100) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题不能超过100个字符");
        }
        if (StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写内容描述");
        }
        if (request.getContent().trim().length() > 2000) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容描述不能超过2000个字符");
        }
        if (StringUtils.isBlank(request.getContact())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写联系方式");
        }
        if (request.getContact().trim().length() > 100) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "联系方式不能超过100个字符");
        }
        if (StringUtils.isNotBlank(request.getLocation()) && request.getLocation().trim().length() > 200) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "地点不能超过200个字符");
        }
        if (StringUtils.isNotBlank(request.getImages()) && request.getImages().length() > 3000) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片数量过多");
        }
        LostFoundPost post = new LostFoundPost();
        post.setUserId(userId);
        post.setPostType(postType);
        post.setTitle(request.getTitle().trim());
        post.setContent(request.getContent().trim());
        post.setImages(StringUtils.trimToNull(request.getImages()));
        post.setLocation(StringUtils.trimToNull(request.getLocation()));
        post.setContact(request.getContact().trim());
        post.setCreateTime(new Date());
        lostFoundPostMapper.insert(post);
        return post.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deletePost(Long userId, Integer id) {
        LostFoundPost post = getPostOrThrow(id);
        if (!Objects.equals(post.getUserId(), userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "只能删除自己发布的帖子");
        }
        QueryWrapper<LostFoundComment> commentWrapper = new QueryWrapper<>();
        commentWrapper.eq("postId", id);
        lostFoundCommentMapper.delete(commentWrapper);
        lostFoundPostMapper.deleteById(id);
        return true;
    }

    @Override
    public List<LostFoundCommentVo> listComments(Long userId, Integer postId) {
        if (postId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "帖子ID不能为空");
        }
        getPostOrThrow(postId);
        QueryWrapper<LostFoundComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("postId", postId);
        queryWrapper.orderByAsc("createTime");
        queryWrapper.orderByAsc("id");
        List<LostFoundComment> comments = lostFoundCommentMapper.selectList(queryWrapper);
        Map<Long, User> userCache = new HashMap<>();
        List<LostFoundCommentVo> result = new ArrayList<>();
        for (LostFoundComment comment : comments) {
            LostFoundCommentVo vo = new LostFoundCommentVo();
            BeanUtils.copyProperties(comment, vo);
            User author = getCachedUser(userCache, comment.getUserId());
            if (author != null) {
                vo.setAuthorName(author.getUsername());
                vo.setAuthorAvatar(author.getAvatarUrl());
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    public Boolean addComment(Long userId, LostFoundCommentRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null || request.getPostId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "帖子ID不能为空");
        }
        if (StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请输入评论内容");
        }
        String content = request.getContent().trim();
        if (content.length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "评论内容不能超过500个字符");
        }
        getPostOrThrow(request.getPostId());
        LostFoundComment comment = new LostFoundComment();
        comment.setPostId(request.getPostId());
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setCreateTime(new Date());
        lostFoundCommentMapper.insert(comment);
        return true;
    }

    @Override
    public Boolean deleteComment(Long userId, Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "评论ID不能为空");
        }
        LostFoundComment comment = lostFoundCommentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        if (!Objects.equals(comment.getUserId(), userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "只能删除自己的评论");
        }
        lostFoundCommentMapper.deleteById(id);
        return true;
    }

    @Override
    public String uploadImage(Long userId, MultipartFile file) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择图片");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传图片文件");
        }
        return imgUploadUtil.handleLostFoundFileUpload(userId, file);
    }

    private LostFoundPost getPostOrThrow(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "帖子ID不能为空");
        }
        LostFoundPost post = lostFoundPostMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在");
        }
        return post;
    }

    private List<LostFoundPostVo> toPostVoList(List<LostFoundPost> posts) {
        Map<Long, User> userCache = new HashMap<>();
        List<LostFoundPostVo> result = new ArrayList<>();
        for (LostFoundPost post : posts) {
            result.add(toPostVo(post, userCache));
        }
        return result;
    }

    private LostFoundPostVo toPostVo(LostFoundPost post, Map<Long, User> userCache) {
        LostFoundPostVo vo = new LostFoundPostVo();
        BeanUtils.copyProperties(post, vo);
        User author = getCachedUser(userCache, post.getUserId());
        if (author != null) {
            vo.setAuthorName(author.getUsername());
            vo.setAuthorAvatar(author.getAvatarUrl());
        }
        vo.setImageList(splitImages(post.getImages()));
        QueryWrapper<LostFoundComment> commentWrapper = new QueryWrapper<>();
        commentWrapper.eq("postId", post.getId());
        vo.setCommentCount(lostFoundCommentMapper.selectCount(commentWrapper));
        return vo;
    }

    private List<String> splitImages(String images) {
        List<String> imageList = new ArrayList<>();
        if (StringUtils.isBlank(images)) {
            return imageList;
        }
        for (String image : images.split(",")) {
            if (StringUtils.isNotBlank(image)) {
                imageList.add(image.trim());
            }
        }
        return imageList;
    }

    private User getCachedUser(Map<Long, User> userCache, Long userId) {
        if (userId == null) {
            return null;
        }
        if (userCache.containsKey(userId)) {
            return userCache.get(userId);
        }
        User user = userMapper.selectById(userId);
        userCache.put(userId, user);
        return user;
    }
}
