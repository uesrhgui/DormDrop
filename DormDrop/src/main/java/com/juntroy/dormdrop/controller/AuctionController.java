package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AuctionAddRequest;
import com.juntroy.dormdrop.request.AuctionBidRequest;
import com.juntroy.dormdrop.request.AuctionListRequest;
import com.juntroy.dormdrop.request.IdRequest;
import com.juntroy.dormdrop.request.vo.AuctionBidVo;
import com.juntroy.dormdrop.request.vo.AuctionItemVo;
import com.juntroy.dormdrop.service.AuctionService;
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
 * 拍卖Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/auction")
public class AuctionController {

    @Resource
    private AuctionService auctionService;
    @Resource
    private UserService userService;

    /**
     * 分页查询拍卖列表
     */
    @PostMapping("/list")
    public BaseResponse<Page<AuctionItemVo>> list(@RequestBody AuctionListRequest request,
                                                  HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(auctionService.list(loginUser.getId(), request));
    }

    /**
     * 获取拍卖详情
     */
    @GetMapping("/detail")
    public BaseResponse<AuctionItemVo> detail(Integer id, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(auctionService.detail(loginUser.getId(), id));
    }

    /**
     * 发布拍卖（仅商家）
     */
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody AuctionAddRequest request, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(auctionService.addAuction(loginUser.getId(), request));
    }

    /**
     * 查询出价记录
     */
    @GetMapping("/bids")
    public BaseResponse<List<AuctionBidVo>> bids(@RequestParam("auctionId") Integer auctionId,
                                                 HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(auctionService.listBids(loginUser.getId(), auctionId));
    }

    /**
     * 出价竞拍
     */
    @PostMapping("/bid")
    public BaseResponse<Boolean> bid(@RequestBody AuctionBidRequest request, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        auctionService.settleExpiredAuctions();
        return ResultUtils.success(auctionService.bid(loginUser.getId(), request));
    }

    /**
     * 商家提前截止拍卖
     */
    @PostMapping("/close")
    public BaseResponse<Boolean> close(@RequestBody IdRequest idRequest, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (idRequest == null || idRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "拍卖ID不能为空");
        }
        auctionService.settleExpiredAuctions();
        return ResultUtils.success(auctionService.closeEarly(loginUser.getId(), idRequest.getId()));
    }

    /**
     * 上传拍卖商品图片
     */
    @PostMapping("/uploadImage")
    public BaseResponse<String> uploadImage(@RequestParam("file") MultipartFile file,
                                            HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(auctionService.uploadImage(loginUser.getId(), file));
    }
}
