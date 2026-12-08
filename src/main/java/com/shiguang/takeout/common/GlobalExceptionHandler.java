package com.shiguang.takeout.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理
 *
 * 把各类异常翻译成「统一的 Result + 正确的 HTTP 状态码」：
 *
 *   200  登录成功（正常返回，不走这里）
 *   400  请求参数不合法：密码为空、账号为空、手机号格式不对、JSON 格式错
 *   401  凭证不对：账号或密码错误、验证码不正确、令牌失效
 *   403  身份合法但被拒绝：账号已被禁用
 *   404  接口或静态资源不存在
 *   405  请求方法不对（比如用 GET 调登录接口）
 *   409  唯一约束冲突：并发注册同一手机号
 *   500  没预料到的异常
 *
 * 状态码既写在 HTTP 响应行里，也写在响应体的 code 字段里，两边保持一致，
 * 这样无论是看 Postman 的状态码，还是前端读 body，都能拿到同一个结论。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：状态码由异常自己携带 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        int status = e.getStatus();
        HttpStatus httpStatus = HttpStatus.resolve(status);
        if (httpStatus == null) {
            status = HttpStatus.BAD_REQUEST.value();
            httpStatus = HttpStatus.BAD_REQUEST;
        }
        log.warn("业务异常 [{}]: {}", status, e.getMessage());
        return ResponseEntity.status(httpStatus).body(Result.error(status, e.getMessage()));
    }

    /**
     * 参数校验失败：@Valid 不通过，比如「请输入密码」「请输入账号」「手机号格式不正确」
     * 对应你要求的「密码为空返回 400」
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Result<Void>> handleValid(Exception e) {
        String msg = "参数校验失败";
        if (e instanceof MethodArgumentNotValidException ex && ex.getBindingResult().getFieldError() != null) {
            msg = ex.getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof BindException ex && ex.getFieldError() != null) {
            msg = ex.getFieldError().getDefaultMessage();
        }
        log.warn("参数校验失败: {}", msg);
        return ResponseEntity.badRequest().body(Result.error(400, msg));
    }

    /** 请求体不是合法 JSON、缺少必填的 query 参数、参数类型对不上 —— 都算 400 */
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Result<Void>> handleBadRequest(Exception e) {
        log.warn("请求格式错误: {}", e.getMessage());
        return ResponseEntity.badRequest().body(Result.error(400, "请求参数格式不正确"));
    }

    /** 唯一索引冲突：并发注册同一手机号时，第二条 insert 会走到这里 */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Result.error(409, "该手机号已注册，请直接登录"));
    }

    /** 请求方法不支持，比如用 GET 调 /admin/login */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Result.error(405, "请求方法不支持，请检查 GET/POST"));
    }

    /**
     * 访问了不存在的接口或静态资源。
     * 单独处理这一条，是为了别让下面的兜底把 404 变成 500。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNotFound(NoResourceFoundException e) {
        log.warn("资源不存在: {}", e.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.error(404, "请求的资源不存在"));
    }

    /** 兜底：任何没预料到的异常 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleOther(Exception e) {
        log.error("系统异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "服务器开小差了：" + e.getMessage()));
    }
}
