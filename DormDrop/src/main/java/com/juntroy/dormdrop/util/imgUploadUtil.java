package com.juntroy.dormdrop.util;

import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.exception.BusinessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * @author JunTroy
 * &#064;email  1437743263@qq.com
 */
public class imgUploadUtil {
    public static String url = System.getProperty("user.dir") + "/src/main/resources/upload";
    public static String handleFileUpload(Long userId, MultipartFile file) {
        String id = userId.toString();
        //获取上传图片全名
        String filename = file.getOriginalFilename();
        //截取图片后缀名
        String s = filename.substring(filename.lastIndexOf("."));
        //使用UUID拼接文件后缀名 防止文件名重复 导致被覆盖
        String replace = UUID.randomUUID().toString().replace("-", "") + s;
        //创建文件 此处文件路径为项目resource目录下upload文件中
        File file1 = new File(url + "/" + id + "/" + replace);
        //判断文件的父文件夹是否存在 如果不存在 则创建
        if (!file1.getParentFile().exists()) {
            file1.getParentFile().mkdirs();
        }
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "上传图片失败");
        }
        System.out.println(file1.getAbsolutePath());
        //返回文件访问路径
        return "http://localhost:80/upload/" + id + "/" + replace;
    }

    public static String handleChatFileUpload(Long userId, MultipartFile file) {
        String id = userId.toString();
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传文件");
        }
        String suffix = "";
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex >= 0) {
            suffix = filename.substring(dotIndex);
        }
        String replace = UUID.randomUUID().toString().replace("-", "") + suffix;
        File file1 = new File(url + "/chat/" + id + "/" + replace);
        if (!file1.getParentFile().exists()) {
            file1.getParentFile().mkdirs();
        }
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "上传图片失败");
        }
        return "http://localhost:80/upload/chat/" + id + "/" + replace;
    }

    public static String handleLostFoundFileUpload(Long userId, MultipartFile file) {
        String id = userId.toString();
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传文件");
        }
        String suffix = "";
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex >= 0) {
            suffix = filename.substring(dotIndex);
        }
        String replace = UUID.randomUUID().toString().replace("-", "") + suffix;
        File file1 = new File(url + "/lostfound/" + id + "/" + replace);
        if (!file1.getParentFile().exists()) {
            file1.getParentFile().mkdirs();
        }
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "上传图片失败");
        }
        return "http://localhost:80/upload/lostfound/" + id + "/" + replace;
    }

    public static String handleAuctionFileUpload(Long userId, MultipartFile file) {
        String id = userId.toString();
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传文件");
        }
        String suffix = "";
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex >= 0) {
            suffix = filename.substring(dotIndex);
        }
        String replace = UUID.randomUUID().toString().replace("-", "") + suffix;
        File file1 = new File(url + "/auction/" + id + "/" + replace);
        if (!file1.getParentFile().exists()) {
            file1.getParentFile().mkdirs();
        }
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "上传图片失败");
        }
        return "http://localhost:80/upload/auction/" + id + "/" + replace;
    }

    public static void deleteImg(String imgName) {
        String path = url + "/" + imgName;
        java.io.File file = new java.io.File(path);
        if (file.exists()) {
            file.delete();
        }
    }
}
