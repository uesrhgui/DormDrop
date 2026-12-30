package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.IdRequest;
import com.juntroy.dormdrop.request.LostFoundCommentRequest;
import com.juntroy.dormdrop.request.LostFoundListRequest;
import com.juntroy.dormdrop.request.LostFoundPostRequest;
import com.juntroy.dormdrop.request.vo.LostFoundCommentVo;
import com.juntroy.dormdrop.request.vo.LostFoundPostVo;
import com.juntroy.dormdrop.service.LostFoundService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 失物招领Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/lostfound")
public class LostFoundController {

    @Resource
    private LostFoundService lostFoundService;
    @Resource
    private UserService userService;

    /**
     * 分页查询帖子列表
     */
    @PostMapping("/list")
    public BaseResponse<Page<LostFoundPostVo>> list(@RequestBody LostFoundListRequest request,
                                                    HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(lostFoundService.list(loginUser.getId(), request));
    }

    /**
     * 获取帖子详情
     */
    @GetMapping("/detail")
    public BaseResponse<LostFoundPostVo> detail(Integer id, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(lostFoundService.detail(loginUser.getId(), id));
    }

    /**
     * 发布帖子
     */
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody LostFoundPostRequest request, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(lostFoundService.addPost(loginUser.getId(), request));
    }

    /**
     * 删除帖子
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> delete(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "帖子ID不能为空");
        }
        return ResultUtils.success(lostFoundService.deletePost(loginUser.getId(), idRequest.getId()));
    }

    /**
     * 查询帖子评论列表
     */
    @GetMapping("/comments")
    public BaseResponse<List<LostFoundCommentVo>> comments(@RequestParam("postId") Integer postId,
                                                           HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(lostFoundService.listComments(loginUser.getId(), postId));
    }

    /**
     * 发表评论
     */
    @PostMapping("/comment")
    public BaseResponse<Boolean> comment(@RequestBody LostFoundCommentRequest request,
                                         HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(lostFoundService.addComment(loginUser.getId(), request));
    }

    /**
     * 删除评论
     */
    @PostMapping("/deleteComment")
    public BaseResponse<Boolean> deleteComment(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "评论ID不能为空");
        }
        return ResultUtils.success(lostFoundService.deleteComment(loginUser.getId(), idRequest.getId()));
    }

    /**
     * 上传帖子图片
     */
    @PostMapping("/uploadImage")
    public BaseResponse<String> uploadImage(@RequestParam("file") MultipartFile file,
                                            HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(lostFoundService.uploadImage(loginUser.getId(), file));
    }
}
