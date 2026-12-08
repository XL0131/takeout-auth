package com.shiguang.takeout.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 *
 * 约定：code 与 HTTP 状态码保持一致，前端只需要判断 code，不用为每个接口写一套错误处理。
 *   code = 1    成功（HTTP 200）
 *   code = 400  请求参数不合法（密码为空、手机号格式不对……）
 *   code = 401  凭证不对或未登录（账号或密码错误、验证码错误、令牌失效）
 *   code = 403  身份合法但被拒绝（账号已被禁用）
 *   code = 409  唯一约束冲突（手机号已注册）
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.code = 1;
        r.msg = "操作成功";
        return r;
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = 1;
        r.msg = "操作成功";
        r.data = data;
        return r;
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> r = new Result<>();
        r.code = 1;
        r.msg = msg;
        r.data = data;
        return r;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> r = new Result<>();
        r.code = 0;
        r.msg = msg;
        return r;
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}
