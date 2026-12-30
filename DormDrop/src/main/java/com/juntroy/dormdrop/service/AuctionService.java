package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.request.AuctionAddRequest;
import com.juntroy.dormdrop.request.AuctionBidRequest;
import com.juntroy.dormdrop.request.AuctionListRequest;
import com.juntroy.dormdrop.request.vo.AuctionBidVo;
import com.juntroy.dormdrop.request.vo.AuctionItemVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 拍卖Service
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public interface AuctionService {

    Page<AuctionItemVo> list(Long userId, AuctionListRequest request);

    AuctionItemVo detail(Long userId, Integer id);

    Integer addAuction(Long userId, AuctionAddRequest request);

    List<AuctionBidVo> listBids(Long userId, Integer auctionId);

    Boolean bid(Long userId, AuctionBidRequest request);

    Boolean closeEarly(Long userId, Integer auctionId);

    void settleExpiredAuctions();

    String uploadImage(Long userId, MultipartFile file);
}
