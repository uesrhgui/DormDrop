package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.request.LostFoundCommentRequest;
import com.juntroy.dormdrop.request.LostFoundListRequest;
import com.juntroy.dormdrop.request.LostFoundPostRequest;
import com.juntroy.dormdrop.request.vo.LostFoundCommentVo;
import com.juntroy.dormdrop.request.vo.LostFoundPostVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 失物招领Service
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public interface LostFoundService {

    Page<LostFoundPostVo> list(Long userId, LostFoundListRequest request);

    LostFoundPostVo detail(Long userId, Integer id);

    Integer addPost(Long userId, LostFoundPostRequest request);

    Boolean deletePost(Long userId, Integer id);

    List<LostFoundCommentVo> listComments(Long userId, Integer postId);

    Boolean addComment(Long userId, LostFoundCommentRequest request);

    Boolean deleteComment(Long userId, Integer id);

    String uploadImage(Long userId, MultipartFile file);
}
