package com.shiguang.takeout.common;

/**
 * 业务异常
 *
 * 用法：service 层发现业务规则不满足时，直接 throw new BusinessException("验证码不正确")。
 * 不用写 try-catch —— 由 GlobalExceptionHandler 统一捕获并转成 Result。
 *
 * 关键：异常里带着「该返回哪个 HTTP 状态码」。
 *   默认 400 —— 请求本身有问题（参数缺失、格式不对）
 *   401     —— 凭证不对（账号或密码错误、验证码错误）
 *   403     —— 身份没问题但没权限（账号被禁用）
 * 这样 Controller / Service 只管抛，状态码由异常自己说清楚。
 */
public class BusinessException extends RuntimeException {

    /** 对应的 HTTP 状态码 */
    private final int status;

    /** 默认按 400 处理：绝大多数业务异常都是「请求参数不合规」 */
    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
