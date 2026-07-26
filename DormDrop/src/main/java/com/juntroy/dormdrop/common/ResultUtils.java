package com.juntroy.dormdrop.common;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public class ResultUtils {
    /**
     * 创建一个表示操作成功的响应对象
     *
     * @param <T>  响应数据的类型
     * @param data 要返回的数据内容
     * @return 包含成功状态码0、数据和"ok"消息的BaseResponse对象
     */
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(0, data, "ok");
    }

    /**
     * 创建一个表示操作错误的响应对象
     *
     * @param errorCode 错误码枚举对象，包含错误码和错误信息
     * @return 基于指定错误码的BaseResponse对象
     */
    public static BaseResponse error(ErrorCode errorCode) {
        return new BaseResponse<>(errorCode);
    }

    /**
     * 创建一个自定义错误信息的响应对象
     *
     * @param code        错误状态码
     * @param message     错误消息
     * @param description 错误详细描述
     * @return 包含指定错误信息的BaseResponse对象
     */
    public static BaseResponse error(int code, String message, String description) {
        return new BaseResponse<>(code, null, message, description);
    }

    /**
     * 创建一个基于错误码枚举并可自定义消息的响应对象
     *
     * @param errorCode   错误码枚举对象
     * @param message     自定义错误消息
     * @param description 错误详细描述
     * @return 包含错误码、自定义消息和描述的BaseResponse对象
     */
    public static BaseResponse error(ErrorCode errorCode, String message, String description) {
        return new BaseResponse<>(errorCode.getCode(), null, message, description);
    }
}
