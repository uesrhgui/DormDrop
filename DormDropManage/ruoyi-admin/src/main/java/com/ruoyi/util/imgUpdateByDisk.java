package com.ruoyi.util;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public class imgUpdateByDisk {
    public static String url = System.getProperty("user.dir") + "/src/main/resources/upload";

    public static void deleteImg(String imgName) {
        String path = url + "/" + imgName;
        java.io.File file = new java.io.File(path);
        if (file.exists()) {
            file.delete();
        }
    }
}
